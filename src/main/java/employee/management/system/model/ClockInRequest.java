package employee.management.system.model;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ClockInRequest {
    @NotNull(message = "workerId is required")
    private Long workerId;
    @NotNull(message = "siteId is required")
    private Long siteId;
	public Long getWorkerId() {
		return workerId;
	}
	public void setWorkerId(Long workerId) {
		this.workerId = workerId;
	}
	public Long getSiteId() {
		return siteId;
	}
	public void setSiteId(Long siteId) {
		this.siteId = siteId;
	}
    
    
}
