package employee.management.system.serviceimpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import employee.management.system.dao.OvertimeRepository;
import employee.management.system.dao.WorkerRepository;
import employee.management.system.entity.OvertimeEntry;
import employee.management.system.entity.Worker;
import employee.management.system.enums.SettlementStatus;
import employee.management.system.exception.HrmsException;
import employee.management.system.model.OvertimeSettledEvent;
import employee.management.system.model.OvertimeSummaryResponse;
import employee.management.system.model.SettlementResponse;
import employee.management.system.service.OvertimeService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OvertimeServiceImpl implements OvertimeService {

    private final WorkerRepository workerRepository;
    private final OvertimeRepository overtimeRepository;
    private final ApplicationEventPublisher eventPublisher;
    
    

    public OvertimeServiceImpl(WorkerRepository workerRepository, OvertimeRepository overtimeRepository,
			ApplicationEventPublisher eventPublisher) {
		super();
		this.workerRepository = workerRepository;
		this.overtimeRepository = overtimeRepository;
		this.eventPublisher = eventPublisher;
	}

	@Override
    @Transactional(readOnly = true)
    public OvertimeSummaryResponse getSummary(Long workerId, String month) {
        Worker worker = workerRepository.findByIdAndActiveTrue(workerId)
            .orElseThrow(() -> HrmsException.notFound("Worker not found: " + workerId));

        YearMonth ym = parseYearMonth(month);
        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        List<OvertimeEntry> entries = overtimeRepository
            .findByWorkerIdAndDateBetweenOrderByDateAsc(workerId, from, to);

        BigDecimal totalHours = entries.stream()
            .map(OvertimeEntry::getOvertimeHours)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAmount = entries.stream()
            .map(OvertimeEntry::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean allSettled = !entries.isEmpty() &&
            entries.stream().allMatch(e -> e.getSettlementStatus() == SettlementStatus.SETTLED);
        boolean anyPending = entries.stream().anyMatch(e -> e.getSettlementStatus() == SettlementStatus.PENDING);

        OvertimeSummaryResponse resp = new OvertimeSummaryResponse();
        resp.setWorkerId(workerId);
        resp.setWorkerName(worker.getName());
        resp.setMonth(month);
        resp.setTotalOvertimeHours(totalHours);
        resp.setTotalPayoutAmount(totalAmount);
        resp.setSettlementStatus(allSettled ? "SETTLED" : anyPending ? "PARTIALLY_PENDING" : "NO_OVERTIME");

        List<OvertimeSummaryResponse.OvertimeDayBreakdown> breakdown = entries.stream().map(e -> {
            OvertimeSummaryResponse.OvertimeDayBreakdown day = new OvertimeSummaryResponse.OvertimeDayBreakdown();
            day.setDate(e.getDate());
            day.setOvertimeHours(e.getOvertimeHours());
            day.setAmount(e.getAmount());
            day.setStatus(e.getSettlementStatus().name());
            return day;
        }).collect(Collectors.toList());

        resp.setBreakdown(breakdown);
        return resp;
    }

    /**
     * TICKET LF-204 FIX:
     * - Entire settlement wrapped in ONE @Transactional — all or nothing
     * - SMS fires via @TransactionalEventListener(AFTER_COMMIT) — never before commit
     * - SMS failure does NOT affect settlement data
     */
    @Override
    @Transactional
    public SettlementResponse settle(Long workerId, String month) {
        Worker worker = workerRepository.findByIdAndActiveTrue(workerId)
            .orElseThrow(() -> HrmsException.notFound("Worker not found: " + workerId));

        YearMonth ym = parseYearMonth(month);

        // Cannot settle current month
        if (ym.equals(YearMonth.now())) {
            throw HrmsException.badRequest("CANNOT_SETTLE_CURRENT_MONTH",
                "Cannot settle the current month. Only completed months can be settled.");
        }

        LocalDate from = ym.atDay(1);
        LocalDate to = ym.atEndOfMonth();

        List<OvertimeEntry> pending = overtimeRepository
            .findByWorkerMonthAndStatus(workerId, from, to, SettlementStatus.PENDING);

        if (pending.isEmpty()) {
            throw HrmsException.badRequest("NOTHING_TO_SETTLE",
                "No pending overtime entries for worker " + workerId + " in " + month);
        }

        // Check for already-settled entries (cannot re-settle)
        boolean hasSettled = overtimeRepository.existsByWorkerIdAndDateBetweenAndSettlementStatus(
            workerId, from, to, SettlementStatus.SETTLED);
        if (hasSettled) {
            throw HrmsException.conflict("ALREADY_PARTIALLY_SETTLED",
                "Some entries for " + month + " are already settled. Cannot re-process.");
        }

        LocalDateTime now = LocalDateTime.now();
        BigDecimal totalAmount = BigDecimal.ZERO;

        // Settle ALL entries atomically in this transaction
        for (OvertimeEntry entry : pending) {
            entry.setSettlementStatus(SettlementStatus.SETTLED);
            entry.setSettledAt(now);
            totalAmount = totalAmount.add(entry.getAmount());
        }

        overtimeRepository.saveAll(pending);


        // Publish event — SMS listener fires only AFTER this transaction commits
        eventPublisher.publishEvent(new OvertimeSettledEvent(
            this, workerId, worker.getName(), worker.getPhone(), month, totalAmount));

        return new SettlementResponse(workerId, month, pending.size(), totalAmount,
            "Settlement successful. ₹" + totalAmount + " will be processed.");
    }

    private YearMonth parseYearMonth(String month) {
        try {
            return YearMonth.parse(month); // expects "YYYY-MM"
        } catch (Exception e) {
            throw HrmsException.badRequest("INVALID_MONTH_FORMAT",
                "Month must be in format YYYY-MM, got: " + month);
        }
    }
}
