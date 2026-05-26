package employee.management.system.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import employee.management.system.entity.Worker;
import employee.management.system.model.WorkerRequest;
import employee.management.system.model.WorkerUpdateRequest;
import employee.management.system.service.WorkerService;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/workers")
@RequiredArgsConstructor
public class WorkerController {

    private final WorkerService workerService;
   
    public WorkerController(WorkerService workerService) {
		this.workerService = workerService;
	}

	@GetMapping
    public ResponseEntity<List<Worker>> getAll() {
        return ResponseEntity.ok(workerService.getAllWorkers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Worker> getOne(@PathVariable Long id) {
        return ResponseEntity.ok(workerService.getWorker(id));
    }

    @PostMapping
    public ResponseEntity<Worker> create(@Valid @RequestBody WorkerRequest req) {
        Worker w = workerService.createWorker(req.getName(), req.getPhone(),
            req.getDesignation(), req.getDailyWageRate());
        return ResponseEntity.status(HttpStatus.CREATED).body(w);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Worker> update(@PathVariable Long id,
                                          @Valid @RequestBody WorkerUpdateRequest req) {
        return ResponseEntity.ok(workerService.updateWorker(id, req.getName(),
            req.getDesignation(), req.getDailyWageRate()));
    }

}
