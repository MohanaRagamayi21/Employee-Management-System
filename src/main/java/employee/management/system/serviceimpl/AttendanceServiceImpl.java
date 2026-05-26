package employee.management.system.serviceimpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import employee.management.system.dao.AttendanceRepository;
import employee.management.system.dao.OvertimeRepository;
import employee.management.system.dao.SiteRepository;
import employee.management.system.dao.WorkerRepository;
import employee.management.system.entity.AttendanceLog;
import employee.management.system.entity.OvertimeEntry;
import employee.management.system.entity.Site;
import employee.management.system.entity.Worker;
import employee.management.system.enums.SettlementStatus;
import employee.management.system.exception.HrmsException;
import employee.management.system.model.ActiveWorkerDto;
import employee.management.system.model.AttendanceResponse;
import employee.management.system.model.PagedResponse;
import employee.management.system.service.AttendanceService;
import employee.management.system.service.RedisActiveWorkerService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceServiceImpl implements AttendanceService {

    private static final BigDecimal STANDARD_HOURS = new BigDecimal("8");
    private static final BigDecimal OT_RATE_TIER1 = new BigDecimal("1.5"); // first 2 OT hours
    private static final BigDecimal OT_RATE_TIER2 = new BigDecimal("2.0"); // beyond 2 OT hours
    private static final BigDecimal MAX_OT_TIER1 = new BigDecimal("2");
    private static final BigDecimal MONTHLY_OT_CAP = new BigDecimal("60");
    private static final int FLAG_HOURS = 16;

    private final WorkerRepository workerRepository;
    private final SiteRepository siteRepository;
    private final AttendanceRepository attendanceRepository;
    private final OvertimeRepository overtimeRepository;
    private final RedisActiveWorkerService redisService;
    
    

    public AttendanceServiceImpl(WorkerRepository workerRepository, SiteRepository siteRepository,
			AttendanceRepository attendanceRepository, OvertimeRepository overtimeRepository,
			RedisActiveWorkerService redisService) {
		super();
		this.workerRepository = workerRepository;
		this.siteRepository = siteRepository;
		this.attendanceRepository = attendanceRepository;
		this.overtimeRepository = overtimeRepository;
		this.redisService = redisService;
	}

	@Override
    @Transactional
    public AttendanceResponse clockIn(Long workerId, Long siteId) {
        Worker worker = workerRepository.findByIdAndActiveTrue(workerId)
            .orElseThrow(() -> HrmsException.notFound("Worker not found or inactive: " + workerId));

        // Validate site
        Site site = siteRepository.findByIdAndActiveTrue(siteId)
            .orElseThrow(() -> HrmsException.notFound("Site not found or inactive: " + siteId));

        // Check for duplicate clock-in
        attendanceRepository.findActiveByWorkerId(workerId).ifPresent(existing -> {
            throw HrmsException.conflict("DUPLICATE_CLOCK_IN",
                "Worker is already clocked in at Site: " + existing.getSite().getSiteName());
        });

        // Clock-in time cannot be in the future
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        AttendanceLog log = new AttendanceLog();
        log.setWorker(worker);
        log.setSite(site);
        log.setClockIn(now);
        log.setFlagged(false);

        AttendanceLog saved = attendanceRepository.save(log);

        // Add to Redis active cache
        redisService.addActiveWorker(saved);

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public AttendanceResponse clockOut(Long workerId) {
        // Worker must be currently clocked in
        AttendanceLog active = attendanceRepository.findActiveByWorkerId(workerId)
            .orElseThrow(() -> HrmsException.badRequest("NOT_CLOCKED_IN",
                "Worker is not currently clocked in"));

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        active.setClockOut(now);

        // Calculate total hours
        Duration duration = Duration.between(active.getClockIn(), now);
        BigDecimal totalHours = BigDecimal.valueOf(duration.toMinutes())
            .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        active.setTotalHours(totalHours);

        // Flag if shift > 16 hours
        if (totalHours.compareTo(BigDecimal.valueOf(FLAG_HOURS)) > 0) {
            active.setFlagged(true);
        }

        // Calculate overtime
        BigDecimal overtimeHours = BigDecimal.ZERO;
        if (totalHours.compareTo(STANDARD_HOURS) > 0) {
            overtimeHours = totalHours.subtract(STANDARD_HOURS);
        }
        active.setOvertimeHours(overtimeHours);

        AttendanceLog saved = attendanceRepository.save(active);

        // Create overtime entry if applicable
        if (overtimeHours.compareTo(BigDecimal.ZERO) > 0) {
            createOvertimeEntry(saved, overtimeHours);
        }

        // Remove from Redis
        redisService.removeActiveWorker(workerId);

        return mapToResponse(saved);
    }

    private void createOvertimeEntry(AttendanceLog log, BigDecimal rawOvertimeHours) {
        Worker worker = log.getWorker();
        LocalDate today = log.getClockIn().toLocalDate();

        // Check monthly cap
        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());
        BigDecimal alreadyThisMonth = overtimeRepository.sumOvertimeHours(
            worker.getId(), monthStart, monthEnd);

        BigDecimal remainingCap = MONTHLY_OT_CAP.subtract(alreadyThisMonth);
        if (remainingCap.compareTo(BigDecimal.ZERO) <= 0) {
            // Cap already reached — record attendance but skip OT entry
            return;
        }

        BigDecimal cappedOtHours = rawOvertimeHours.min(remainingCap);

        // Calculate OT amount: 1.5x for first 2 hours, 2x beyond
        BigDecimal hourlyRate = worker.getDailyWageRate()
            .divide(BigDecimal.valueOf(8), 4, RoundingMode.HALF_UP);

        BigDecimal amount;
        BigDecimal tier1Hours = cappedOtHours.min(MAX_OT_TIER1);
        BigDecimal tier2Hours = cappedOtHours.subtract(tier1Hours).max(BigDecimal.ZERO);

        BigDecimal tier1Amount = hourlyRate.multiply(OT_RATE_TIER1).multiply(tier1Hours);
        BigDecimal tier2Amount = hourlyRate.multiply(OT_RATE_TIER2).multiply(tier2Hours);
        amount = tier1Amount.add(tier2Amount).setScale(2, RoundingMode.HALF_UP);

        // Blended rate for display
        BigDecimal effectiveRate = cappedOtHours.compareTo(BigDecimal.ZERO) > 0
            ? amount.divide(cappedOtHours, 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        OvertimeEntry entry = new OvertimeEntry();
        entry.setWorker(worker);
        entry.setAttendance(log);
        entry.setDate(today);
        entry.setOvertimeHours(cappedOtHours);
        entry.setOvertimeRate(effectiveRate);
        entry.setAmount(amount);
        entry.setSettlementStatus(SettlementStatus.PENDING);

        overtimeRepository.save(entry);
    }

    @Override
    public List<ActiveWorkerDto> getActiveWorkers() {
        // Served exclusively from Redis
        return redisService.getAllActiveWorkers();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<AttendanceResponse> getAttendanceLog(
            Long workerId, LocalDate from, LocalDate to, Pageable pageable) {

        LocalDateTime fromDt = from.atStartOfDay();
        LocalDateTime toDt = to.atTime(23, 59, 59);

        Page<AttendanceLog> page = attendanceRepository
            .findByWorkerAndDateRange(workerId, fromDt, toDt, pageable);

        return PagedResponse.of(page.map(this::mapToResponse));
    }

    private AttendanceResponse mapToResponse(AttendanceLog a) {
        AttendanceResponse r = new AttendanceResponse();
        r.setId(a.getId());
        r.setWorkerId(a.getWorker().getId());
        r.setWorkerName(a.getWorker().getName());
        r.setSiteId(a.getSite().getId());
        r.setSiteName(a.getSite().getSiteName());
        r.setClockIn(a.getClockIn());
        r.setClockOut(a.getClockOut());
        r.setTotalHours(a.getTotalHours());
        r.setOvertimeHours(a.getOvertimeHours());
        r.setFlagged(a.getFlagged());
        return r;
    }
}
