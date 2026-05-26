package employee.management.system.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import employee.management.system.dao.WorkerRepository;
import employee.management.system.entity.Worker;
import employee.management.system.enums.Designation;
import employee.management.system.exception.HrmsException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkerService {

    private final WorkerRepository workerRepository;
    private final RedisActiveWorkerService redisService;
    

    public WorkerService(WorkerRepository workerRepository, RedisActiveWorkerService redisService) {
		super();
		this.workerRepository = workerRepository;
		this.redisService = redisService;
	}

	@Transactional
    public Worker createWorker(String name, String phone, Designation designation, BigDecimal dailyWageRate) {
        if (workerRepository.existsByPhone(phone)) {
            throw HrmsException.conflict("DUPLICATE_PHONE", "Worker with phone " + phone + " already exists");
        }
        Worker w = new Worker();
        w.setName(name); w.setPhone(phone);
        w.setDesignation(designation); w.setDailyWageRate(dailyWageRate);
        w.setActive(true);
        return workerRepository.save(w);
    }

    @Transactional
    public Worker updateWorker(Long id, String name, Designation designation, BigDecimal dailyWageRate) {
        Worker w = workerRepository.findByIdAndActiveTrue(id)
            .orElseThrow(() -> HrmsException.notFound("Worker not found: " + id));
        w.setName(name); w.setDesignation(designation); w.setDailyWageRate(dailyWageRate);
        Worker saved = workerRepository.save(w);
        // Invalidate Redis cache if this worker is currently active
        redisService.invalidateWorkerCache(id);
        return saved;
    }

    public List<Worker> getAllWorkers() { return workerRepository.findAll(); }

    public Worker getWorker(Long id) {
        return workerRepository.findByIdAndActiveTrue(id)
            .orElseThrow(() -> HrmsException.notFound("Worker not found: " + id));
    }
}
