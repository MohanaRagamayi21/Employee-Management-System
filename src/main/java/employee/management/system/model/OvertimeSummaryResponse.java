package employee.management.system.model;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class OvertimeSummaryResponse {
    private Long workerId;
    private String workerName;
    private String month;
    private BigDecimal totalOvertimeHours;
    private BigDecimal totalPayoutAmount;
    private String settlementStatus;
    private List<OvertimeDayBreakdown> breakdown;

    @Data
    public static class OvertimeDayBreakdown {
     
		private LocalDate date;
        private BigDecimal overtimeHours;
        private BigDecimal amount;
        private String status;
        public LocalDate getDate() {
     			return date;
     		}
     		public void setDate(LocalDate date) {
     			this.date = date;
     		}
     		public BigDecimal getOvertimeHours() {
     			return overtimeHours;
     		}
     		public void setOvertimeHours(BigDecimal overtimeHours) {
     			this.overtimeHours = overtimeHours;
     		}
     		public BigDecimal getAmount() {
     			return amount;
     		}
     		public void setAmount(BigDecimal amount) {
     			this.amount = amount;
     		}
     		public String getStatus() {
     			return status;
     		}
     		public void setStatus(String status) {
     			this.status = status;
     		}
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

	public String getMonth() {
		return month;
	}

	public void setMonth(String month) {
		this.month = month;
	}

	public BigDecimal getTotalOvertimeHours() {
		return totalOvertimeHours;
	}

	public void setTotalOvertimeHours(BigDecimal totalOvertimeHours) {
		this.totalOvertimeHours = totalOvertimeHours;
	}

	public BigDecimal getTotalPayoutAmount() {
		return totalPayoutAmount;
	}

	public void setTotalPayoutAmount(BigDecimal totalPayoutAmount) {
		this.totalPayoutAmount = totalPayoutAmount;
	}

	public String getSettlementStatus() {
		return settlementStatus;
	}

	public void setSettlementStatus(String settlementStatus) {
		this.settlementStatus = settlementStatus;
	}

	public List<OvertimeDayBreakdown> getBreakdown() {
		return breakdown;
	}

	public void setBreakdown(List<OvertimeDayBreakdown> breakdown) {
		this.breakdown = breakdown;
	}
    
    
}
