package com.engenhariamaas.wartung.domain.inspection;

import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.customer.CustomerRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionCreateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocumentRepository;
import com.engenhariamaas.wartung.domain.serviceType.ServiceTypeRepository;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InspectionServiceTest {

    @Mock
    private InspectionRepository inspectionRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private ServiceTypeRepository serviceTypeRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ConfigurationService configurationService;
    @Mock
    private InspectionDocumentRepository documentRepository;

    @InjectMocks
    private InspectionService inspectionService;

    @Test
    void createShouldRejectExpirationDateNotAfterInspectionDate() {
        LocalDate date = LocalDate.of(2026, 1, 10);
        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(date, date, "obs", 1L);

        assertThatThrownBy(() -> inspectionService.create(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Expiration date must be after inspection date");

        // A validação deve falhar antes de qualquer consulta ao banco.
        verifyNoInteractions(customerRepository, serviceTypeRepository, inspectionRepository);
    }

    @Test
    void createShouldRejectExpirationDateBeforeInspectionDate() {
        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 10),
                LocalDate.of(2026, 1, 5),
                "obs",
                1L
        );

        assertThatThrownBy(() -> inspectionService.create(1L, dto))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void updateShouldRejectExpirationDateNotAfterInspectionDate() {
        LocalDate date = LocalDate.of(2026, 1, 10);
        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(date, date, "obs", true);

        assertThatThrownBy(() -> inspectionService.update(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Expiration date must be after inspection date");

        verifyNoInteractions(inspectionRepository);
    }

    @Test
    void deleteShouldRemoveInspectionWhenNoDocumentsLinked() {
        Inspection inspection = new Inspection();
        inspection.setId(1L);

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));
        when(documentRepository.existsByInspectionId(1L)).thenReturn(false);

        inspectionService.delete(1L);

        verify(inspectionRepository).delete(inspection);
    }

    @Test
    void deleteShouldThrowWhenInspectionHasLinkedDocuments() {
        Inspection inspection = new Inspection();
        inspection.setId(1L);

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));
        when(documentRepository.existsByInspectionId(1L)).thenReturn(true);

        assertThatThrownBy(() -> inspectionService.delete(1L))
                .isInstanceOf(BusinessException.class);

        verify(inspectionRepository, never()).delete(inspection);
    }

    @Test
    void deleteShouldThrowWhenInspectionNotFound() {
        when(inspectionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inspectionService.delete(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Inspection not found");
    }
}
