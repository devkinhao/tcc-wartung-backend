package com.engenhariamaas.wartung.domain.inspection;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.customer.CustomerRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionCreateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionDeactivateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionRenewRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionScheduleRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionFollowUpStatus;
import com.engenhariamaas.wartung.domain.inspection.dto.response.InspectionDetailResponseDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.response.InspectionListResponseDTO;
import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocumentRepository;
import com.engenhariamaas.wartung.domain.reminder.ReminderKind;
import com.engenhariamaas.wartung.domain.reminder.ReminderService;
import com.engenhariamaas.wartung.domain.reminder.dto.request.ReminderCreateRequestDTO;
import com.engenhariamaas.wartung.domain.serviceType.ServiceType;
import com.engenhariamaas.wartung.domain.serviceType.ServiceTypeRepository;
import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;
import com.engenhariamaas.wartung.infra.util.StringUtils;
import jakarta.persistence.EntityNotFoundException;
import com.engenhariamaas.wartung.infra.logging.FieldChanges;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InspectionService {

    private final InspectionRepository inspectionRepository;
    private final CustomerRepository customerRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final ConfigurationService configurationService;
    private final InspectionDocumentRepository documentRepository;
    private final ReminderService reminderService;

    @Transactional(readOnly = true)
    public InspectionDetailResponseDTO findById(Long id) {
        return toDetailDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<InspectionListResponseDTO> findAll(String search, Long serviceTypeId, String status,
                                                   Integer month, Pageable pageable) {
        String normalizedSearch = StringUtils.blankToNull(search);
        String normalizedStatus = StringUtils.blankToNull(status);
        LocalDate today = LocalDate.now();
        int alertDays = configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS);
        LocalDate alertThreshold = today.plusDays(alertDays);

        Pageable archivedLast = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Order.desc("isActive")).and(pageable.getSort()));

        return inspectionRepository
                .search(normalizedSearch, serviceTypeId, normalizedStatus, month, today, alertThreshold, archivedLast)
                .map(InspectionListResponseDTO::new);
    }

    @Transactional
    public InspectionDetailResponseDTO create(Long customerId, InspectionCreateRequestDTO dto) {

        requireExpirationAfterInspection(dto.inspectionDate(), dto.expirationDate());

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        requireCustomerActive(customer);

        markAsCustomer(customer);

        ServiceType serviceType = serviceTypeRepository.findById(dto.serviceTypeId())
                .orElseThrow(() -> new EntityNotFoundException("Service type not found"));

        requireServiceFields(serviceType, dto.manufacturer(), dto.model(), dto.capacity(),
                dto.cylinderCount(), dto.btu());

        Inspection inspection = new Inspection();
        inspection.setCustomer(customer);
        inspection.setServiceType(serviceType);
        inspection.setInspectionDate(dto.inspectionDate());
        inspection.setExpirationDate(dto.expirationDate());
        inspection.setNotes(dto.notes());
        inspection.setArtNumber(dto.artNumber());
        inspection.setManufacturer(dto.manufacturer());
        inspection.setModel(dto.model());
        inspection.setCapacity(dto.capacity());
        inspection.setCylinderCount(dto.cylinderCount());
        inspection.setBtu(dto.btu());

        inspectionRepository.save(inspection);

        log.info("Inspection created: id={}, customer '{}' (id={}), service '{}', expiration {}",
                inspection.getId(), customer.getLegalName(), customer.getId(),
                serviceType.getName(), inspection.getExpirationDate());

        return toDetailDTO(inspection);
    }

    @Transactional
    public InspectionDetailResponseDTO update(Long id, InspectionUpdateRequestDTO dto) {

        requireExpirationAfterInspection(dto.inspectionDate(), dto.expirationDate());

        Inspection inspection = findOrThrow(id);

        requireCustomerActive(inspection.getCustomer());

        if (!Boolean.TRUE.equals(inspection.getIsActive()) && !Boolean.TRUE.equals(dto.isActive())) {
            throw new BusinessException(
                    "Cannot edit an inactive inspection. Reactivate it first.", "INSPECTION_INACTIVE");
        }

        requireServiceFields(inspection.getServiceType(), dto.manufacturer(), dto.model(), dto.capacity(),
                dto.cylinderCount(), dto.btu());

        FieldChanges changes = new FieldChanges()
                .compare("inspection date", inspection.getInspectionDate(), dto.inspectionDate())
                .compare("expiration date", inspection.getExpirationDate(), dto.expirationDate())
                .compare("ART", inspection.getArtNumber(), dto.artNumber())
                .compare("manufacturer", inspection.getManufacturer(), dto.manufacturer())
                .compare("model", inspection.getModel(), dto.model())
                .compare("capacity", inspection.getCapacity(), dto.capacity())
                .compare("cylinder count", inspection.getCylinderCount(), dto.cylinderCount())
                .compare("BTU", inspection.getBtu(), dto.btu())
                .compare("active", inspection.getIsActive(), dto.isActive())
                .compare("notes", inspection.getNotes(), dto.notes());

        inspection.setInspectionDate(dto.inspectionDate());
        inspection.setExpirationDate(dto.expirationDate());
        inspection.setNotes(dto.notes());
        inspection.setArtNumber(dto.artNumber());
        inspection.setManufacturer(dto.manufacturer());
        inspection.setModel(dto.model());
        inspection.setCapacity(dto.capacity());
        inspection.setCylinderCount(dto.cylinderCount());
        inspection.setBtu(dto.btu());
        inspection.setIsActive(dto.isActive());

        if (Boolean.TRUE.equals(dto.isActive())) {
            inspection.setDeactivationReason(null);
            markAsCustomer(inspection.getCustomer());
        }

        inspectionRepository.saveAndFlush(inspection);

        if (changes.hasChanges()) {
            log.info("Inspection id={} (customer '{}') changed: {}",
                    id, customerNameOf(inspection), changes);
        }

        return toDetailDTO(inspection);
    }

    @Transactional
    public InspectionDetailResponseDTO renew(Long id, InspectionRenewRequestDTO dto) {

        requireExpirationAfterInspection(dto.inspectionDate(), dto.expirationDate());

        Inspection previous = findOrThrow(id);

        requireCustomerActive(previous.getCustomer());

        if (Boolean.TRUE.equals(previous.getIsRenewed())) {
            throw new BusinessException("This inspection has already been renewed", "INSPECTION_ALREADY_RENEWED");
        }

        requireServiceFields(previous.getServiceType(), dto.manufacturer(), dto.model(), dto.capacity(),
                dto.cylinderCount(), dto.btu());

        Inspection renewed = new Inspection();
        renewed.setCustomer(previous.getCustomer());
        renewed.setServiceType(previous.getServiceType());
        renewed.setInspectionDate(dto.inspectionDate());
        renewed.setExpirationDate(dto.expirationDate());
        renewed.setNotes(dto.notes());
        renewed.setArtNumber(dto.artNumber());
        renewed.setManufacturer(dto.manufacturer());
        renewed.setModel(dto.model());
        renewed.setCapacity(dto.capacity());
        renewed.setCylinderCount(dto.cylinderCount());
        renewed.setBtu(dto.btu());

        markAsCustomer(previous.getCustomer());

        inspectionRepository.save(renewed);

        // A anterior não é excluída: fica marcada como renovada e inativa, saindo dos alertas
        // e do dashboard sem perder o histórico.
        previous.setIsRenewed(true);
        previous.setIsActive(false);
        reminderService.deletePendingByInspectionId(previous.getId());

        inspectionRepository.saveAndFlush(renewed);

        log.info("Inspection renewed: id={} replaces id={}, customer '{}', new expiration {} "
                        + "(previous {})",
                renewed.getId(), previous.getId(), customerNameOf(previous),
                renewed.getExpirationDate(), previous.getExpirationDate());

        return toDetailDTO(renewed);
    }

    @Transactional
    public InspectionDetailResponseDTO deactivate(Long id, InspectionDeactivateRequestDTO dto) {
        Inspection inspection = findOrThrow(id);
        InspectionDeactivationReason reason = dto.reason();

        inspection.setIsActive(false);
        inspection.setDeactivationReason(reason);
        inspectionRepository.saveAndFlush(inspection);
        reminderService.deletePendingByInspectionId(id);

        if (isCompanyLevel(reason)) {
            applyCompanyLevelDeactivation(inspection.getCustomer(), reason);
        }

        log.info("Inspection deactivated: id={}, customer '{}', reason {}",
                id, customerNameOf(inspection), reason);

        return toDetailDTO(inspection);
    }

    // Acompanhamento da renovação. Nenhuma etapa é obrigatória: de qualquer uma se pode ir para outra,
    // porque o contato com o cliente nem sempre passa pelo sistema.

    @Transactional
    public InspectionDetailResponseDTO notifyCustomer(Long id) {
        Inspection inspection = findFollowableOrThrow(id);

        reminderService.completeDueContactByInspectionId(id);
        inspection.setFollowUpStatus(InspectionFollowUpStatus.CUSTOMER_NOTIFIED);
        inspection.setCustomerNotifiedDate(LocalDate.now());
        inspectionRepository.saveAndFlush(inspection);

        log.info("Inspection id={} follow-up: customer notified", id);

        return toDetailDTO(inspection);
    }

    /** O agendamento é um lembrete ligado à inspeção e à empresa, na data e hora escolhidas. */
    @Transactional
    public InspectionDetailResponseDTO scheduleService(Long id, InspectionScheduleRequestDTO dto) {
        Inspection inspection = findFollowableOrThrow(id);

        // Com o serviço combinado, o lembrete de falar com o cliente mais tarde perde o sentido.
        reminderService.deletePendingByInspectionIdAndKinds(id, List.of(ReminderKind.CONTACT));
        reminderService.create(new ReminderCreateRequestDTO(
                dto.reminderText(), dto.date(), dto.time(), inspection.getCustomer().getId(), id, ReminderKind.SERVICE));

        inspection.setFollowUpStatus(InspectionFollowUpStatus.SERVICE_SCHEDULED);
        inspectionRepository.saveAndFlush(inspection);

        log.info("Inspection id={} follow-up: service scheduled for {}", id, dto.date());

        return toDetailDTO(inspection);
    }

    /**
     * Desfaz o agendamento: o lembrete do serviço é excluído e a inspeção volta para a etapa anterior,
     * que é cliente avisado quando houve aviso. Fora da etapa de agendado não há o que desfazer.
     */
    @Transactional
    public InspectionDetailResponseDTO cancelSchedule(Long id) {
        Inspection inspection = findFollowableOrThrow(id);

        if (inspection.getFollowUpStatus() == InspectionFollowUpStatus.SERVICE_SCHEDULED) {
            reminderService.deleteServiceReminderByInspectionId(id);
            inspection.setFollowUpStatus(stageBeforeService(inspection));
            inspectionRepository.saveAndFlush(inspection);

            log.info("Inspection id={} follow-up: schedule cancelled", id);
        }

        return toDetailDTO(inspection);
    }

    /**
     * Desfaz o serviço marcado como feito por engano: a inspeção volta para a etapa anterior ao serviço.
     * Os lembretes que o "feito" excluiu não voltam, então o agendamento se refaz se for preciso.
     */
    @Transactional
    public InspectionDetailResponseDTO undoServiceDone(Long id) {
        Inspection inspection = findFollowableOrThrow(id);

        if (inspection.getFollowUpStatus() == InspectionFollowUpStatus.SERVICE_DONE) {
            inspection.setFollowUpStatus(stageBeforeService(inspection));
            inspectionRepository.saveAndFlush(inspection);

            log.info("Inspection id={} follow-up: service done undone", id);
        }

        return toDetailDTO(inspection);
    }

    /** A etapa anterior ao serviço é cliente avisado quando houve aviso, e sem acompanhamento quando não houve. */
    private static InspectionFollowUpStatus stageBeforeService(Inspection inspection) {
        return inspection.getCustomerNotifiedDate() != null
                ? InspectionFollowUpStatus.CUSTOMER_NOTIFIED
                : InspectionFollowUpStatus.NO_FOLLOW_UP;
    }

    @Transactional
    public InspectionDetailResponseDTO markServiceDone(Long id) {
        Inspection inspection = findFollowableOrThrow(id);

        // Feito o serviço, o que ainda restava de combinado com o cliente deixa de valer.
        reminderService.deletePendingByInspectionIdAndKinds(id, List.of(ReminderKind.SERVICE, ReminderKind.CONTACT));
        inspection.setFollowUpStatus(InspectionFollowUpStatus.SERVICE_DONE);
        inspectionRepository.saveAndFlush(inspection);

        log.info("Inspection id={} follow-up: service done, renewal pending", id);

        return toDetailDTO(inspection);
    }

    @Transactional
    public void deactivateAllByCustomerId(Long customerId, InspectionDeactivationReason reason) {
        inspectionRepository.findByCustomerIdAndIsActiveTrue(customerId)
                .forEach(inspection -> {
                    inspection.setIsActive(false);
                    inspection.setDeactivationReason(reason);
                    reminderService.deletePendingByInspectionId(inspection.getId());
                });
    }

    private boolean isCompanyLevel(InspectionDeactivationReason reason) {
        return reason == InspectionDeactivationReason.CUSTOMER_INACTIVATED
                || reason == InspectionDeactivationReason.COMPANY_CLOSED;
    }

    private void applyCompanyLevelDeactivation(Customer customer, InspectionDeactivationReason reason) {
        customer.setIsCustomer(false);
        if (reason == InspectionDeactivationReason.COMPANY_CLOSED) {
            customer.setIsActive(false);
        }
        customerRepository.save(customer);

        deactivateAllByCustomerId(customer.getId(), reason);
    }

    @Transactional
    public void delete(Long id) {
        Inspection inspection = findOrThrow(id);

        if (documentRepository.existsByInspectionId(id)) {
            throw new BusinessException("Cannot delete an inspection with linked documents. Remove the documents first.", "INSPECTION_HAS_DOCUMENTS");
        }

        if (reminderService.hasPendingByInspectionId(id)) {
            throw new BusinessException("Cannot delete an inspection with pending reminders. Complete or delete them first.", "INSPECTION_HAS_ACTIVE_REMINDERS");
        }

        // Os lembretes concluídos são só histórico e saem com a inspeção.
        reminderService.deleteByInspectionId(id);

        // Exclusão definitiva: este log é o único rastro que sobra.
        inspectionRepository.delete(inspection);

        log.info("Inspection DELETED: id={}, customer '{}', service '{}', expiration {}",
                id, customerNameOf(inspection), serviceNameOf(inspection),
                inspection.getExpirationDate());
    }

    /* Os dois helpers abaixo evitam que o log derrube a operação: associação ausente vira marcador, não NPE. */

    private static String customerNameOf(Inspection inspection) {
        Customer customer = inspection.getCustomer();
        return customer != null ? customer.getLegalName() : "(no customer)";
    }

    private static String serviceNameOf(Inspection inspection) {
        ServiceType serviceType = inspection.getServiceType();
        return serviceType != null ? serviceType.getName() : "(no service)";
    }

    private Inspection findOrThrow(Long id) {
        return inspectionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inspection not found"));
    }

    private Inspection findFollowableOrThrow(Long id) {
        Inspection inspection = findOrThrow(id);

        requireCustomerActive(inspection.getCustomer());

        if (!Boolean.TRUE.equals(inspection.getIsActive())) {
            throw new BusinessException(
                    "Cannot follow up an inactive inspection. Reactivate it first.", "INSPECTION_INACTIVE");
        }
        return inspection;
    }

    private void requireExpirationAfterInspection(LocalDate inspectionDate, LocalDate expirationDate) {
        if (!expirationDate.isAfter(inspectionDate)) {
            throw new BusinessException("Expiration date must be after inspection date", "INVALID_EXPIRATION_DATE");
        }
    }

    private void requireServiceFields(ServiceType serviceType, String manufacturer, String model, String capacity,
                                      Integer cylinderCount, Integer btu) {
        ServiceCategory category = serviceType.getCategory();
        if (category == null) return;

        switch (category) {
            case CALDEIRA, COMPRESSOR -> {
                requireField(manufacturer, "manufacturer");
                requireField(model, "model");
                requireField(capacity, "capacity");
            }
            case GAS -> requireField(cylinderCount, "cylinderCount");
            case PMOC -> {
                requireField(manufacturer, "manufacturer");
                requireField(btu, "btu");
            }
            default -> { /* Elevador (opcional), Mangueira, Troca de Óleo, Cesto Suspenso: nada exigido. */ }
        }
    }

    private void requireField(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(
                    "Field '" + field + "' is required for this service type", "SERVICE_FIELDS_REQUIRED");
        }
    }

    private void requireField(Integer value, String field) {
        if (value == null) {
            throw new BusinessException(
                    "Field '" + field + "' is required for this service type", "SERVICE_FIELDS_REQUIRED");
        }
    }

    private void requireCustomerActive(Customer customer) {
        if (!Boolean.TRUE.equals(customer.getIsActive())) {
            throw new BusinessException("Cannot edit inspections of a deactivated company", "CUSTOMER_INACTIVE");
        }
    }

    // Registrar uma inspeção é o que converte um prospecto em cliente.
    private void markAsCustomer(Customer customer) {
        if (!Boolean.TRUE.equals(customer.getIsCustomer())) {
            customer.setIsCustomer(true);
        }
    }

    private InspectionDetailResponseDTO toDetailDTO(Inspection inspection) {
        return new InspectionDetailResponseDTO(inspection);
    }

}
