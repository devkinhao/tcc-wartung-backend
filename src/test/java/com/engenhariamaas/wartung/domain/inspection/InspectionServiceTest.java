package com.engenhariamaas.wartung.domain.inspection;

import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.customer.CustomerRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionCreateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.serviceType.ServiceTypeRepository;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;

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
        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(date, date, "obs");

        assertThatThrownBy(() -> inspectionService.update(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Expiration date must be after inspection date");

        verifyNoInteractions(inspectionRepository);
    }
}
