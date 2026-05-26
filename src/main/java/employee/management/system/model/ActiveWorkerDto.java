package employee.management.system.model;

import com.fasterxml.jackson.annotation.JsonFormat;


import java.time.LocalDateTime;

public class ActiveWorkerDto {
    private Long workerId;
    private String workerName;
    private String designation;
    private Long siteId;
    private String siteName;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime clockIn;
	public ActiveWorkerDto(Long workerId, String workerName, String designation, Long siteId, String siteName,
			LocalDateTime clockIn) {
		super();
		this.workerId = workerId;
		this.workerName = workerName;
		this.designation = designation;
		this.siteId = siteId;
		this.siteName = siteName;
		this.clockIn = clockIn;
	}
	public Long getWorkerId() {
		return workerId;
	}
	public void setWorkerId(Long workerId) {
		this.workerId = workerId;
	}
	public String getWorkerName() {
		return workerName;
	}
	public void setWorkerName(String workerName) {
		this.workerName = workerName;
	}
	public String getDesignation() {
		return designation;
	}
	public void setDesignation(String designation) {
		this.designation = designation;
	}
	public Long getSiteId() {
		return siteId;
	}
	public void setSiteId(Long siteId) {
		this.siteId = siteId;
	}
	public String getSiteName() {
		return siteName;
	}
	public void setSiteName(String siteName) {
		this.siteName = siteName;
	}
	public LocalDateTime getClockIn() {
		return clockIn;
	}
	public void setClockIn(LocalDateTime clockIn) {
		this.clockIn = clockIn;
	}
    
    
    
    
}
