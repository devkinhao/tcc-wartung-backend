package com.engenhariamaas.wartung.domain.inspection;

import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.customer.CustomerRepository;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionCreateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionDeactivateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.dto.request.InspectionUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocumentRepository;
import com.engenhariamaas.wartung.domain.serviceType.ServiceType;
import com.engenhariamaas.wartung.domain.serviceType.ServiceTypeRepository;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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
        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(date, date, "obs", null, 1L);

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
                null,
                1L
        );

        assertThatThrownBy(() -> inspectionService.create(1L, dto))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void updateShouldRejectExpirationDateNotAfterInspectionDate() {
        LocalDate date = LocalDate.of(2026, 1, 10);
        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(date, date, "obs", null, true);

        assertThatThrownBy(() -> inspectionService.update(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Expiration date must be after inspection date");

        verifyNoInteractions(inspectionRepository);
    }

    @Test
    void createShouldPromoteCustomerToCustomerWhenNotACustomer() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setIsCustomer(false);

        ServiceType serviceType = new ServiceType(1L, "Service");

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", "10154894-9", 1L
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(serviceType));

        inspectionService.create(1L, dto);

        assertThat(customer.getIsCustomer()).isTrue();
    }

    @Test
    void createShouldPersistArtNumberOnInspection() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setIsCustomer(true);

        ServiceType serviceType = new ServiceType(1L, "Service");

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", "10154894-9", 1L
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(serviceType));

        inspectionService.create(1L, dto);

        ArgumentCaptor<Inspection> captor = ArgumentCaptor.forClass(Inspection.class);
        verify(inspectionRepository).save(captor.capture());
        assertThat(captor.getValue().getArtNumber()).isEqualTo("10154894-9");
    }

    @Test
    void createShouldStoreNullArtNumberWhenNotProvided() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setIsCustomer(true);

        ServiceType serviceType = new ServiceType(1L, "Service");

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, 1L
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(serviceType));

        inspectionService.create(1L, dto);

        ArgumentCaptor<Inspection> captor = ArgumentCaptor.forClass(Inspection.class);
        verify(inspectionRepository).save(captor.capture());
        assertThat(captor.getValue().getArtNumber()).isNull();
    }

    @Test
    void createShouldPersistLegacySevenDigitArtNumber() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setIsCustomer(true);

        ServiceType serviceType = new ServiceType(1L, "Service");

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", "0154894-9", 1L
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(serviceType));

        inspectionService.create(1L, dto);

        ArgumentCaptor<Inspection> captor = ArgumentCaptor.forClass(Inspection.class);
        verify(inspectionRepository).save(captor.capture());
        assertThat(captor.getValue().getArtNumber()).isEqualTo("0154894-9");
    }

    @Test
    void updateShouldPersistArtNumberOnInspection() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setIsCustomer(true);

        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(true);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Service"));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", "10154894-9", true
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.update(1L, dto);

        assertThat(inspection.getArtNumber()).isEqualTo("10154894-9");
    }

    @Test
    void updateShouldRejectEditingInactiveInspection() {
        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(false);
        inspection.setCustomer(new Customer());
        inspection.setServiceType(new ServiceType(1L, "Service"));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "nova obs", null, false
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        assertThatThrownBy(() -> inspectionService.update(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inactive inspection");

        assertThat(inspection.getNotes()).isNull();
        verify(inspectionRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateShouldAllowReactivatingInactiveInspection() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setIsCustomer(true);

        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(false);
        inspection.setDeactivationReason(InspectionDeactivationReason.CLIENT_DECLINED);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Service"));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, true
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.update(1L, dto);

        assertThat(inspection.getIsActive()).isTrue();
        assertThat(inspection.getDeactivationReason()).isNull();
    }

    @Test
    void updateShouldPromoteCustomerWhenActivatingInspectionForNonCustomer() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setIsCustomer(false);

        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(false);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Service"));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, true
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.update(1L, dto);

        assertThat(customer.getIsCustomer()).isTrue();
        assertThat(inspection.getIsActive()).isTrue();
    }

    @Test
    void updateShouldNotPromoteCustomerWhenDeactivatingInspection() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setIsCustomer(false);

        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(true);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Service"));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, false
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.update(1L, dto);

        assertThat(customer.getIsCustomer()).isFalse();
        assertThat(inspection.getIsActive()).isFalse();
        verify(inspectionRepository).saveAndFlush(inspection);
    }

    @Test
    void deactivateAllByCustomerIdShouldDeactivateOnlyActiveInspections() {
        Inspection first = new Inspection();
        first.setId(1L);
        first.setIsActive(true);

        Inspection second = new Inspection();
        second.setId(2L);
        second.setIsActive(true);

        when(inspectionRepository.findByCustomerIdAndIsActiveTrue(10L))
                .thenReturn(List.of(first, second));

        inspectionService.deactivateAllByCustomerId(10L, InspectionDeactivationReason.CUSTOMER_INACTIVATED);

        assertThat(first.getIsActive()).isFalse();
        assertThat(first.getDeactivationReason()).isEqualTo(InspectionDeactivationReason.CUSTOMER_INACTIVATED);
        assertThat(second.getIsActive()).isFalse();
        assertThat(second.getDeactivationReason()).isEqualTo(InspectionDeactivationReason.CUSTOMER_INACTIVATED);
    }

    @Test
    void deactivateWithClientDeclinedShouldNotTouchCustomer() {
        Customer customer = new Customer();
        customer.setId(7L);
        customer.setIsCustomer(true);
        customer.setIsActive(true);

        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(true);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Service"));

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.deactivate(1L, new InspectionDeactivateRequestDTO(InspectionDeactivationReason.CLIENT_DECLINED));

        assertThat(inspection.getIsActive()).isFalse();
        assertThat(inspection.getDeactivationReason()).isEqualTo(InspectionDeactivationReason.CLIENT_DECLINED);
        assertThat(customer.getIsCustomer()).isTrue();
        assertThat(customer.getIsActive()).isTrue();
        verify(inspectionRepository, never()).findByCustomerIdAndIsActiveTrue(anyLong());
        verify(customerRepository, never()).save(any());
    }

    @Test
    void deactivateWithCustomerInactivatedShouldUnsetIsCustomerButKeepActive() {
        Customer customer = new Customer();
        customer.setId(7L);
        customer.setIsCustomer(true);
        customer.setIsActive(true);

        Inspection trigger = new Inspection();
        trigger.setId(1L);
        trigger.setIsActive(true);
        trigger.setCustomer(customer);
        trigger.setServiceType(new ServiceType(1L, "Service"));

        Inspection sibling = new Inspection();
        sibling.setId(2L);
        sibling.setIsActive(true);

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(trigger));
        when(inspectionRepository.findByCustomerIdAndIsActiveTrue(7L)).thenReturn(List.of(sibling));

        inspectionService.deactivate(1L, new InspectionDeactivateRequestDTO(InspectionDeactivationReason.CUSTOMER_INACTIVATED));

        assertThat(customer.getIsCustomer()).isFalse();
        assertThat(customer.getIsActive()).isTrue();
        assertThat(sibling.getIsActive()).isFalse();
        assertThat(sibling.getDeactivationReason()).isEqualTo(InspectionDeactivationReason.CUSTOMER_INACTIVATED);
        verify(customerRepository).save(customer);
    }

    @Test
    void deactivateWithCompanyClosedShouldSoftDeleteCustomerAndCascade() {
        Customer customer = new Customer();
        customer.setId(7L);
        customer.setIsCustomer(true);
        customer.setIsActive(true);

        Inspection trigger = new Inspection();
        trigger.setId(1L);
        trigger.setIsActive(true);
        trigger.setCustomer(customer);
        trigger.setServiceType(new ServiceType(1L, "Service"));

        Inspection sibling = new Inspection();
        sibling.setId(2L);
        sibling.setIsActive(true);

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(trigger));
        when(inspectionRepository.findByCustomerIdAndIsActiveTrue(7L)).thenReturn(List.of(sibling));

        inspectionService.deactivate(1L, new InspectionDeactivateRequestDTO(InspectionDeactivationReason.COMPANY_CLOSED));

        assertThat(trigger.getIsActive()).isFalse();
        assertThat(trigger.getDeactivationReason()).isEqualTo(InspectionDeactivationReason.COMPANY_CLOSED);
        assertThat(customer.getIsCustomer()).isFalse();
        assertThat(customer.getIsActive()).isFalse();
        assertThat(sibling.getIsActive()).isFalse();
        assertThat(sibling.getDeactivationReason()).isEqualTo(InspectionDeactivationReason.COMPANY_CLOSED);
        verify(customerRepository).save(customer);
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
