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

    // Todos os pendentes, não só vencidos/vence hoje — a home é o único lugar onde um
    // lembrete sem empresa/inspeção aparece, então também precisa mostrar os com data
    // futura (senão fica invisível até o dia chegar). Vencidos primeiro; dueTime é
    // opcional, mas o Postgres já ordena NULL por último em ASC por padrão.
    @EntityGraph(attributePaths = {"customer", "inspection", "inspection.customer", "inspection.serviceType"})
    @Query("SELECT r FROM Reminder r WHERE r.done = false ORDER BY r.dueDate ASC, r.dueTime ASC, r.id ASC")
    List<Reminder> findDue();

    // Lembretes dentro da janela de alerta (ConfigNames.REMINDER_ALERT_DAYS) — inclui os
    // já vencidos e ainda não concluídos, não só os que estão por vencer, pelo mesmo motivo
    // de InspectionRepository#findActiveForExpirationAlert: enquanto ninguém concluir, o
    // lembrete continua relevante (ReminderCleanupScheduler só o remove depois de
    // REMINDER_DELETE_AFTER_DAYS).
    @EntityGraph(attributePaths = {"customer", "inspection", "inspection.customer"})
    @Query("SELECT r FROM Reminder r WHERE r.done = false AND r.dueDate <= :alertThreshold")
    List<Reminder> findDueForAlert(@Param("alertThreshold") LocalDate alertThreshold);

    // Exclui lembretes vencidos há mais tempo do que o configurado
    // (ConfigNames.REMINDER_DELETE_AFTER_DAYS) e nunca concluídos. cutoffDate já vem
    // calculado (hoje - N dias) do scheduler para manter a regra de negócio fora do
    // repositório.
    @Modifying
    @Query("DELETE FROM Reminder r WHERE r.done = false AND r.dueDate <= :cutoffDate")
    int deleteOverdueNotDoneBefore(@Param("cutoffDate") LocalDate cutoffDate);

}
