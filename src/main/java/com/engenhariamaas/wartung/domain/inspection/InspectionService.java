package com.engenhariamaas.wartung.domain.inspection;

import com.engenhariamaas.wartung.domain.config.ConfigNames;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.customer.CustomerRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionCreateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.response.InspectionDetailResponseDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.response.InspectionListResponseDTO;
import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocumentRepository;
import com.engenhariamaas.wartung.domain.serviceType.ServiceType;
import com.engenhariamaas.wartung.domain.serviceType.ServiceTypeRepository;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
        Inspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inspection not found"));

        User createdBy = userRepository.findById(inspection.getCreatedBy()).orElse(null);
        User updatedBy = userRepository.findById(inspection.getUpdatedBy()).orElse(null);

        return new InspectionDetailResponseDTO(inspection, createdBy != null ? createdBy.getUsername() : null,
                updatedBy != null ? updatedBy.getUsername() : null);
    }

    @Transactional(readOnly = true)
    public Page<InspectionListResponseDTO> findAll(String search, String status, Pageable pageable) {
        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();
        String normalizedStatus = (status == null || status.isBlank()) ? null : status;
        LocalDate today = LocalDate.now();
        int alertDays = configurationService.getIntValue(ConfigNames.EXPIRATION_ALERT_DAYS);
        LocalDate alertThreshold = today.plusDays(alertDays);

        return inspectionRepository
                .search(normalizedSearch, normalizedStatus, today, alertThreshold, pageable)
                .map(InspectionListResponseDTO::new);
    }

    @Transactional
    public InspectionDetailResponseDTO create(Long customerId, InspectionCreateRequestDTO dto) {

        if (!dto.expirationDate().isAfter(dto.inspectionDate())) {
            throw new BusinessException("Expiration date must be after inspection date", "INVALID_EXPIRATION_DATE");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new EntityNotFoundException("Customer not found"));

        if (!Boolean.TRUE.equals(customer.getIsCustomer())) {
            customer.setIsCustomer(true);
        }

        ServiceType serviceType = serviceTypeRepository.findById(dto.serviceTypeId())
                .orElseThrow(() -> new EntityNotFoundException("Service type not found"));

        Inspection inspection = createEntityFromDto(dto);
        inspection.setCustomer(customer);
        inspection.setServiceType(serviceType);

        inspectionRepository.save(inspection);

        User createdBy = userRepository.findById(inspection.getCreatedBy()).orElse(null);
        User updatedBy = userRepository.findById(inspection.getUpdatedBy()).orElse(null);

        return new InspectionDetailResponseDTO(inspection, createdBy != null ? createdBy.getUsername() : null,
                updatedBy != null ? updatedBy.getUsername() : null);
    }

    @Transactional
    public InspectionDetailResponseDTO update(Long id, InspectionUpdateRequestDTO dto) {

        if (!dto.expirationDate().isAfter(dto.inspectionDate())) {
            throw new BusinessException("Expiration date must be after inspection date", "INVALID_EXPIRATION_DATE");
        }

        Inspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inspection not found"));

        if (Boolean.TRUE.equals(dto.isActive()) && !Boolean.TRUE.equals(inspection.getCustomer().getIsCustomer())) {
            inspection.getCustomer().setIsCustomer(true);
        }

        inspection.setInspectionDate(dto.inspectionDate());
        inspection.setExpirationDate(dto.expirationDate());
        inspection.setNotes(dto.notes());
        inspection.setArtNumber(dto.artNumber());
        inspection.setIsActive(dto.isActive());

        User createdBy = userRepository.findById(inspection.getCreatedBy()).orElse(null);
        User updatedBy = userRepository.findById(inspection.getUpdatedBy()).orElse(null);

        inspectionRepository.saveAndFlush(inspection);
        return new InspectionDetailResponseDTO(inspection, createdBy != null ? createdBy.getUsername() : null,
                updatedBy != null ? updatedBy.getUsername() : null);
    }

    @Transactional
    public void deactivateAllByCustomerId(Long customerId) {
        inspectionRepository.findByCustomerIdAndIsActiveTrue(customerId)
                .forEach(inspection -> inspection.setIsActive(false));
    }

    @Transactional
    public void delete(Long id) {
        Inspection inspection = inspectionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inspection not found"));

        if (documentRepository.existsByInspectionId(id)) {
            throw new BusinessException("Cannot delete an inspection with linked documents. Remove the documents first.", "INSPECTION_HAS_DOCUMENTS");
        }

        inspectionRepository.delete(inspection);
    }

    /* DTO to Entity converter */

    private Inspection createEntityFromDto(InspectionCreateRequestDTO dto) {

        Inspection inspection = new Inspection();
        inspection.setInspectionDate(dto.inspectionDate());
        inspection.setExpirationDate(dto.expirationDate());
        inspection.setNotes(dto.notes());
        inspection.setArtNumber(dto.artNumber());

        return inspection;
    }

}



