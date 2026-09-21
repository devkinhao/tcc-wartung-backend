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
import com.engenhariamaas.wartung.infra.util.StringUtils;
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
        String normalizedSearch = StringUtils.blankToNull(search);
        String normalizedManufacturer = StringUtils.blankToNull(manufacturer);
        String normalizedModel = StringUtils.blankToNull(model);
        String normalizedStatus = StringUtils.blankToNull(status);
        LocalDate today = LocalDate.now();
        int alertDays = configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS);
        LocalDate alertThreshold = today.plusDays(alertDays);

        Pageable archivedLast = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Order.desc("isActive")).and(pageable.getSort()));

        return inspectionRepository
                .search(normalizedSearch, serviceTypeId, normalizedManufacturer, normalizedModel,
                        normalizedStatus, today, alertThreshold, archivedLast)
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

    /** Empresa desativada (LOG_ATIVO = false) não pode receber novas inspeções nem alterações. */
    private void requireCustomerActive(Customer customer) {
        if (!Boolean.TRUE.equals(customer.getIsActive())) {
            throw new BusinessException("Cannot edit inspections of a deactivated company", "CUSTOMER_INACTIVE");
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
