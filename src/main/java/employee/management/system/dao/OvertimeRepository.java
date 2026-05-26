package employee.management.system.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import employee.management.system.entity.OvertimeEntry;
import employee.management.system.enums.SettlementStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface OvertimeRepository extends JpaRepository<OvertimeEntry, Long> {

    List<OvertimeEntry> findByWorkerIdAndDateBetweenOrderByDateAsc(
        Long workerId, LocalDate from, LocalDate to);

    @Query("SELECT COALESCE(SUM(o.overtimeHours), 0) FROM OvertimeEntry o " +
           "WHERE o.worker.id = :workerId AND o.date >= :from AND o.date <= :to")
    BigDecimal sumOvertimeHours(
        @Param("workerId") Long workerId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to
    );

    @Query("SELECT o FROM OvertimeEntry o WHERE o.worker.id = :workerId " +
           "AND o.date >= :from AND o.date <= :to AND o.settlementStatus = :status")
    List<OvertimeEntry> findByWorkerMonthAndStatus(
        @Param("workerId") Long workerId,
        @Param("from") LocalDate from,
        @Param("to") LocalDate to,
        @Param("status") SettlementStatus status
    );

    boolean existsByWorkerIdAndDateBetweenAndSettlementStatus(
        Long workerId, LocalDate from, LocalDate to, SettlementStatus status);
}
