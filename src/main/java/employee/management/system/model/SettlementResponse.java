package employee.management.system.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class SettlementResponse {
    private Long workerId;
    private String month;
    private int entriesSettled;
    private BigDecimal totalAmountSettled;
    private String message;
	public SettlementResponse(Long workerId, String month, int entriesSettled, BigDecimal totalAmountSettled,
			String message) {
		super();
		this.workerId = workerId;
		this.month = month;
		this.entriesSettled = entriesSettled;
		this.totalAmountSettled = totalAmountSettled;
		this.message = message;
	}
	public Long getWorkerId() {
		return workerId;
	}
	public void setWorkerId(Long workerId) {
		this.workerId = workerId;
	}
	public String getMonth() {
		return month;
	}
	public void setMonth(String month) {
		this.month = month;
	}
	public int getEntriesSettled() {
		return entriesSettled;
	}
	public void setEntriesSettled(int entriesSettled) {
		this.entriesSettled = entriesSettled;
	}
	public BigDecimal getTotalAmountSettled() {
		return totalAmountSettled;
	}
	public void setTotalAmountSettled(BigDecimal totalAmountSettled) {
		this.totalAmountSettled = totalAmountSettled;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
    
    
}
