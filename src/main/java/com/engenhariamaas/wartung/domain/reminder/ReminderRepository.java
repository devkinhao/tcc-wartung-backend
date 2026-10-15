package com.engenhariamaas.wartung.domain.reminder;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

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

    // Há alguém combinado para retomar o assunto da inspeção: lembrete do tipo pendente de hoje em diante.
    boolean existsByInspectionIdAndKindAndDoneFalseAndDueDateGreaterThanEqual(
            Long inspectionId, ReminderKind kind, LocalDate date);

    boolean existsByInspectionIdAndDoneFalse(Long inspectionId);

    Optional<Reminder> findFirstByInspectionIdAndKindAndDoneFalseOrderByIdDesc(Long inspectionId, ReminderKind kind);

    List<Reminder> findByInspectionIdAndKindAndDoneFalseAndDueDateLessThanEqual(
            Long inspectionId, ReminderKind kind, LocalDate date);

    @Modifying
    @Query("DELETE FROM Reminder r WHERE r.inspection.id = :inspectionId AND r.done = false AND r.kind IN :kinds")
    void deletePendingByInspectionAndKinds(
            @Param("inspectionId") Long inspectionId, @Param("kinds") Collection<ReminderKind> kinds);

    boolean existsByCustomerIdAndDoneFalse(Long customerId);

    @Modifying
    @Query("DELETE FROM Reminder r WHERE r.customer.id = :customerId")
    void deleteAllByCustomer(@Param("customerId") Long customerId);

    @Modifying
    @Query("DELETE FROM Reminder r WHERE r.inspection.id = :inspectionId")
    void deleteAllByInspection(@Param("inspectionId") Long inspectionId);

    @Modifying
    @Query("DELETE FROM Reminder r WHERE r.inspection.id = :inspectionId AND r.done = false")
    void deletePendingByInspection(@Param("inspectionId") Long inspectionId);

    // cutoffDate já vem calculado pelo scheduler para manter a regra fora do repositório. Só os lembretes comuns
    // vencidos somem sozinhos: o de contato e o de serviço guardam o combinado da inspeção até ela ser resolvida.
    @Modifying
    @Query("DELETE FROM Reminder r WHERE r.done = false AND r.dueDate <= :cutoffDate "
            + "AND r.kind = com.engenhariamaas.wartung.domain.reminder.ReminderKind.GENERAL")
    int deleteOverdueNotDoneBefore(@Param("cutoffDate") LocalDate cutoffDate);

}
