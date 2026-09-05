package com.engenhariamaas.wartung.domain.inspection;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.customer.CustomerRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionCreateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionDeactivateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionRenewRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import com.engenhariamaas.wartung.domain.inspection.dto.response.InspectionDetailResponseDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.response.InspectionListResponseDTO;
import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocumentRepository;
import com.engenhariamaas.wartung.domain.serviceType.ServiceType;
import com.engenhariamaas.wartung.domain.serviceType.ServiceTypeRepository;
import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class InspectionService {

    private final InspectionRepository inspectionRepository;
    private final CustomerRepository customerRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final UserRepository userRepository;
    private final ConfigurationService configurationService;
    private final InspectionDocumentRepository documentRepository;

    @Transactional(readOnly = true)
    public InspectionDetailResponseDTO findById(Long id) {
        return toDetailDTO(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<InspectionListResponseDTO> findAll(String search, Long serviceTypeId, String manufacturer,
                                                  String model, String status, Pageable pageable) {
        String normalizedSearch = blankToNull(search);
        String normalizedManufacturer = blankToNull(manufacturer);
        String normalizedModel = blankToNull(model);
        String normalizedStatus = blankToNull(status);
        LocalDate today = LocalDate.now();
        int alertDays = configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS);
        LocalDate alertThreshold = today.plusDays(alertDays);

        // A listagem é primariamente a visão de ação (inspeções vivas). As
        // arquivadas — renovadas ou encerradas — continuam pesquisáveis, mas
        // sempre no fim: ordena por isActive desc antes do sort escolhido.
        Pageable archivedLast = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Order.desc("isActive")).and(pageable.getSort()));

        return inspectionRepository
                .search(normalizedSearch, serviceTypeId, normalizedManufacturer, normalizedModel,
                        normalizedStatus, today, alertThreshold, archivedLast)
                .map(InspectionListResponseDTO::new);
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    @Transactional
    public InspectionDetailResponseDTO create(Long customerId, InspectionCreateRequestDTO dto) {

        requireExpirationAfterInspection(dto.inspectionDate(), dto.expirationDate());

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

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

        return toDetailDTO(inspection);
    }

    @Transactional
    public InspectionDetailResponseDTO update(Long id, InspectionUpdateRequestDTO dto) {

        requireExpirationAfterInspection(dto.inspectionDate(), dto.expirationDate());

        Inspection inspection = findOrThrow(id);

        // Inspeção encerrada é somente-leitura: a única alteração permitida é
        // reativá-la (isActive = true). Qualquer outra edição é bloqueada.
        if (!Boolean.TRUE.equals(inspection.getIsActive()) && !Boolean.TRUE.equals(dto.isActive())) {
            throw new BusinessException(
                    "Cannot edit an inactive inspection. Reactivate it first.", "INSPECTION_INACTIVE");
        }

        requireServiceFields(inspection.getServiceType(), dto.manufacturer(), dto.model(), dto.capacity(),
                dto.cylinderCount(), dto.btu());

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
            // Reativar limpa o motivo de encerramento anterior.
            inspection.setDeactivationReason(null);
            markAsCustomer(inspection.getCustomer());
        }

        inspectionRepository.saveAndFlush(inspection);
        return toDetailDTO(inspection);
    }

    @Transactional
    public InspectionDetailResponseDTO renew(Long id, InspectionRenewRequestDTO dto) {

        requireExpirationAfterInspection(dto.inspectionDate(), dto.expirationDate());

        Inspection previous = findOrThrow(id);

        if (Boolean.TRUE.equals(previous.getIsRenewed())) {
            throw new BusinessException("This inspection has already been renewed", "INSPECTION_ALREADY_RENEWED");
        }

        // O serviço é herdado da inspeção anterior — a exigência de campos de
        // equipamento segue a categoria dele.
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

        previous.setIsRenewed(true);
        previous.setIsActive(false);

        inspectionRepository.saveAndFlush(renewed);

        return toDetailDTO(renewed);
    }

    @Transactional
    public InspectionDetailResponseDTO deactivate(Long id, InspectionDeactivateRequestDTO dto) {
        Inspection inspection = findOrThrow(id);
        InspectionDeactivationReason reason = dto.reason();

        inspection.setIsActive(false);
        inspection.setDeactivationReason(reason);
        inspectionRepository.saveAndFlush(inspection);

        if (isCompanyLevel(reason)) {
            applyCompanyLevelDeactivation(inspection.getCustomer(), reason);
        }

        return toDetailDTO(inspection);
    }

    @Transactional
    public void deactivateAllByCustomerId(Long customerId, InspectionDeactivationReason reason) {
        inspectionRepository.findByCustomerIdAndIsActiveTrue(customerId)
                .forEach(inspection -> {
                    inspection.setIsActive(false);
                    inspection.setDeactivationReason(reason);
                });
    }

    /**
     * Motivos de nível empresa: além de encerrar a inspeção, refletem na empresa
     * (deixa de ser cliente e, no caso de encerramento de atividades, é
     * desativada) e derrubam em cascata as demais inspeções vivas.
     */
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

        // A inspeção-gatilho já foi salva como inativa e não retorna aqui.
        deactivateAllByCustomerId(customer.getId(), reason);
    }

    @Transactional
    public void delete(Long id) {
        Inspection inspection = findOrThrow(id);

        if (documentRepository.existsByInspectionId(id)) {
            throw new BusinessException("Cannot delete an inspection with linked documents. Remove the documents first.", "INSPECTION_HAS_DOCUMENTS");
        }

        inspectionRepository.delete(inspection);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Inspection findOrThrow(Long id) {
        return inspectionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inspection not found"));
    }

    private void requireExpirationAfterInspection(LocalDate inspectionDate, LocalDate expirationDate) {
        if (!expirationDate.isAfter(inspectionDate)) {
            throw new BusinessException("Expiration date must be after inspection date", "INVALID_EXPIRATION_DATE");
        }
    }

    /**
     * Dados do equipamento exigidos conforme a categoria do serviço. Um serviço
     * sem categoria (customizado pelo admin) não exige nada — só os genéricos
     * catalogados (Mangueira de Incêndio, Troca de Óleo, Cesto Suspenso) também
     * caem nesse caso, via {@code default}.
     */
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

    private void markAsCustomer(Customer customer) {
        if (!Boolean.TRUE.equals(customer.getIsCustomer())) {
            customer.setIsCustomer(true);
        }
    }

    private InspectionDetailResponseDTO toDetailDTO(Inspection inspection) {
        return new InspectionDetailResponseDTO(
                inspection,
                usernameOf(inspection.getCreatedBy()),
                usernameOf(inspection.getUpdatedBy()));
    }

    private String usernameOf(Long userId) {
        if (userId == null) return null;
        return userRepository.findById(userId).map(User::getUsername).orElse(null);
    }

}
