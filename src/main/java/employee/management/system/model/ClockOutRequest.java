package employee.management.system.model;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ClockOutRequest {
    @NotNull(message = "workerId is required")
    private Long workerId;

	public Long getWorkerId() {
		return workerId;
	}

	public void setWorkerId(Long workerId) {
		this.workerId = workerId;
	}
    
    
}
