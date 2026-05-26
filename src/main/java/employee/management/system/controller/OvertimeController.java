package employee.management.system.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import employee.management.system.model.OvertimeSummaryResponse;
import employee.management.system.model.SettlementResponse;
import employee.management.system.service.OvertimeService;

@RestController
@RequestMapping("/api/overtime")
@RequiredArgsConstructor
public class OvertimeController {

    private final OvertimeService overtimeService;
    

    public OvertimeController(OvertimeService overtimeService) {
		super();
		this.overtimeService = overtimeService;
	}

	@GetMapping("/summary/{workerId}")
    public ResponseEntity<OvertimeSummaryResponse> getSummary(
            @PathVariable Long workerId,
            @RequestParam String month) {
        return ResponseEntity.ok(overtimeService.getSummary(workerId, month));
    }

    @PostMapping("/settle/{workerId}")
    public ResponseEntity<SettlementResponse> settle(
            @PathVariable Long workerId,
            @RequestParam String month) {
        return ResponseEntity.ok(overtimeService.settle(workerId, month));
    }
}
