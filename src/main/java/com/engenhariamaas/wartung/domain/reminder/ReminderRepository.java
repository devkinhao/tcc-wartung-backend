package com.engenhariamaas.wartung.domain.reminder;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    @EntityGraph(attributePaths = {"customer", "inspection", "inspection.customer", "inspection.serviceType"})
    List<Reminder> findByCustomerIdOrderByDueDateAscDueTimeAscIdAsc(Long customerId);

    @EntityGraph(attributePaths = {"customer", "inspection", "inspection.customer", "inspection.serviceType"})
    List<Reminder> findByInspectionIdOrderByDueDateAscDueTimeAscIdAsc(Long inspectionId);

    // Todos os pendentes, inclusive de data futura: a home é o único lugar onde lembretes avulsos aparecem.
    @EntityGraph(attributePaths = {"customer", "inspection", "inspection.customer", "inspection.serviceType"})
    @Query("SELECT r FROM Reminder r WHERE r.done = false ORDER BY r.dueDate ASC, r.dueTime ASC, r.id ASC")
    List<Reminder> findDue();

    // Dentro da janela de alerta, incluindo os vencidos não concluídos (até o ReminderCleanupScheduler removê-los).
    @EntityGraph(attributePaths = {"customer", "inspection", "inspection.customer"})
    @Query("SELECT r FROM Reminder r WHERE r.done = false AND r.dueDate <= :alertThreshold")
    List<Reminder> findDueForAlert(@Param("alertThreshold") LocalDate alertThreshold);

    // cutoffDate já vem calculado pelo scheduler para manter a regra fora do repositório.
    @Modifying
    @Query("DELETE FROM Reminder r WHERE r.done = false AND r.dueDate <= :cutoffDate")
    int deleteOverdueNotDoneBefore(@Param("cutoffDate") LocalDate cutoffDate);

}
