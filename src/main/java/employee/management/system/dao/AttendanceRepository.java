package employee.management.system.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import employee.management.system.entity.AttendanceLog;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<AttendanceLog, Long> {

    // Checks if worker is currently clocked in (no clock-out yet)
    @Query("SELECT a FROM AttendanceLog a WHERE a.worker.id = :workerId AND a.clockOut IS NULL")
    Optional<AttendanceLog> findActiveByWorkerId(@Param("workerId") Long workerId);

    // Paginated history with JOIN FETCH to avoid N+1
    @EntityGraph(attributePaths = {"worker", "site"})
    @Query("SELECT a FROM AttendanceLog a WHERE a.worker.id = :workerId " +
           "AND a.clockIn >= :from AND a.clockIn <= :to")
    Page<AttendanceLog> findByWorkerAndDateRange(
        @Param("workerId") Long workerId,
        @Param("from") LocalDateTime from,
        @Param("to") LocalDateTime to,
        Pageable pageable
    );
}
