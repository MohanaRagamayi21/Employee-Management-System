package employee.management.system.service;

import org.springframework.data.domain.Pageable;

import employee.management.system.model.ActiveWorkerDto;
import employee.management.system.model.AttendanceResponse;
import employee.management.system.model.PagedResponse;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    AttendanceResponse clockIn(Long workerId, Long siteId);
    AttendanceResponse clockOut(Long workerId);
    List<ActiveWorkerDto> getActiveWorkers();
    PagedResponse<AttendanceResponse> getAttendanceLog(Long workerId, LocalDate from, LocalDate to, Pageable pageable);
}
