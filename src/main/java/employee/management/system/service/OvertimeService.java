package employee.management.system.service;

import employee.management.system.model.OvertimeSummaryResponse;
import employee.management.system.model.SettlementResponse;

public interface OvertimeService {
    OvertimeSummaryResponse getSummary(Long workerId, String month);
    SettlementResponse settle(Long workerId, String month);
}
