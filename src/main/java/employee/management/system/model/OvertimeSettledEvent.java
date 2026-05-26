package employee.management.system.model;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.math.BigDecimal;

@Getter
public class OvertimeSettledEvent extends ApplicationEvent {
    private final Long workerId;
    private final String workerName;
    private final String phone;
    private final String month;
    private final BigDecimal totalAmount;

    public OvertimeSettledEvent(Object source, Long workerId, String workerName,
                                 String phone, String month, BigDecimal totalAmount) {
        super(source);
        this.workerId = workerId;
        this.workerName = workerName;
        this.phone = phone;
        this.month = month;
        this.totalAmount = totalAmount;
    }
}
