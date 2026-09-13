package com.engenhariamaas.wartung.domain.reminder;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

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

}
