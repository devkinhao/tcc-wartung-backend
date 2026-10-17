package com.engenhariamaas.wartung.domain.inspection;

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
import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocumentRepository;
import com.engenhariamaas.wartung.domain.reminder.ReminderKind;
import com.engenhariamaas.wartung.domain.reminder.ReminderService;
import com.engenhariamaas.wartung.domain.reminder.dto.request.ReminderCreateRequestDTO;
import com.engenhariamaas.wartung.domain.serviceType.ServiceType;
import com.engenhariamaas.wartung.domain.serviceType.ServiceTypeRepository;
import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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
    private ConfigurationService configurationService;
    @Mock
    private InspectionDocumentRepository documentRepository;
    @Mock
    private ReminderService reminderService;

    @InjectMocks
    private InspectionService inspectionService;

    @Test
    void findAllShouldNormalizeBlankFiltersAndForwardTheRest() {
        when(configurationService.getIntValue(any())).thenReturn(15);
        when(inspectionRepository.search(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(Page.empty());

        inspectionService.findAll("  boiler ", 3L, "inactive", 10, PageRequest.of(0, 20));

        verify(inspectionRepository).search(
                eq("boiler"),      // search: trimmed
                eq(3L),            // serviceTypeId: forwarded as-is
                eq("inactive"),    // status: forwarded
                eq(10),            // month: forwarded as-is
                any(LocalDate.class), any(LocalDate.class), any());
    }

    @Test
    void findAllShouldTreatBlankSearchAndStatusAsNoFilter() {
        when(configurationService.getIntValue(any())).thenReturn(15);
        when(inspectionRepository.search(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(Page.empty());

        inspectionService.findAll("   ", null, " ", null, PageRequest.of(0, 20));

        verify(inspectionRepository).search(
                isNull(), isNull(), isNull(), isNull(), any(LocalDate.class), any(LocalDate.class), any());
    }

    @Test
    void createShouldRejectExpirationDateNotAfterInspectionDate() {
        LocalDate date = LocalDate.of(2026, 1, 10);
        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(date, date, "obs", null, 1L, null, null, null, null, null);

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
                1L,
                null, null, null, null, null
        );

        assertThatThrownBy(() -> inspectionService.create(1L, dto))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void updateShouldRejectExpirationDateNotAfterInspectionDate() {
        LocalDate date = LocalDate.of(2026, 1, 10);
        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(date, date, "obs", null, true, null, null, null, null, null);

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

        ServiceType serviceType = new ServiceType(1L, "Service", null);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", "10154894-9", 1L,
                null, null, null, null, null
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

        ServiceType serviceType = new ServiceType(1L, "Service", null);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", "10154894-9", 1L,
                null, null, null, null, null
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

        ServiceType serviceType = new ServiceType(1L, "Service", null);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, 1L,
                null, null, null, null, null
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

        ServiceType serviceType = new ServiceType(1L, "Service", null);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", "0154894-9", 1L,
                null, null, null, null, null
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(serviceType));

        inspectionService.create(1L, dto);

        ArgumentCaptor<Inspection> captor = ArgumentCaptor.forClass(Inspection.class);
        verify(inspectionRepository).save(captor.capture());
        assertThat(captor.getValue().getArtNumber()).isEqualTo("0154894-9");
    }

    @Test
    void createShouldRejectCaldeiraWithoutManufacturer() {
        Customer customer = new Customer();
        customer.setId(1L);

        ServiceType caldeira = new ServiceType(1L, "Caldeira", ServiceCategory.CALDEIRA);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, 1L,
                null, "Modelo X", "500L", null, null
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(caldeira));

        assertThatThrownBy(() -> inspectionService.create(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("manufacturer");

        verify(inspectionRepository, never()).save(any());
    }

    @Test
    void createShouldSucceedForCaldeiraWithAllEquipmentFields() {
        Customer customer = new Customer();
        customer.setId(1L);

        ServiceType caldeira = new ServiceType(1L, "Caldeira", ServiceCategory.CALDEIRA);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, 1L,
                "Bosch", "Modelo X", "500L", null, null
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(caldeira));

        inspectionService.create(1L, dto);

        ArgumentCaptor<Inspection> captor = ArgumentCaptor.forClass(Inspection.class);
        verify(inspectionRepository).save(captor.capture());
        // Fabricante, modelo e observações são normalizados para caixa alta pelo DTO.
        assertThat(captor.getValue().getManufacturer()).isEqualTo("BOSCH");
        assertThat(captor.getValue().getModel()).isEqualTo("MODELO X");
        assertThat(captor.getValue().getNotes()).isEqualTo("OBS");
        assertThat(captor.getValue().getCapacity()).isEqualTo("500L");
    }

    @Test
    void createShouldRejectGasWithoutCylinderCount() {
        Customer customer = new Customer();
        customer.setId(1L);

        ServiceType gas = new ServiceType(1L, "Gás", ServiceCategory.GAS);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, 1L,
                null, null, null, null, null
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(gas));

        assertThatThrownBy(() -> inspectionService.create(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("cylinderCount");

        verify(inspectionRepository, never()).save(any());
    }

    @Test
    void createShouldSucceedForGasWithCylinderCount() {
        Customer customer = new Customer();
        customer.setId(1L);

        ServiceType gas = new ServiceType(1L, "Gás", ServiceCategory.GAS);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, 1L,
                null, null, null, 3, null
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(gas));

        inspectionService.create(1L, dto);

        ArgumentCaptor<Inspection> captor = ArgumentCaptor.forClass(Inspection.class);
        verify(inspectionRepository).save(captor.capture());
        assertThat(captor.getValue().getCylinderCount()).isEqualTo(3);
    }

    @Test
    void createShouldRejectPmocWithoutBtu() {
        Customer customer = new Customer();
        customer.setId(1L);

        ServiceType pmoc = new ServiceType(1L, "PMOC", ServiceCategory.PMOC);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, 1L,
                "Fabricante", null, null, null, null
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(pmoc));

        assertThatThrownBy(() -> inspectionService.create(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("btu");

        verify(inspectionRepository, never()).save(any());
    }

    @Test
    void createShouldSucceedForElevadorWithoutAnyEquipmentField() {
        Customer customer = new Customer();
        customer.setId(1L);

        ServiceType elevador = new ServiceType(1L, "Elevador", ServiceCategory.ELEVADOR);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, 1L,
                null, null, null, null, null
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(elevador));

        inspectionService.create(1L, dto);

        verify(inspectionRepository).save(any());
    }

    @Test
    void createShouldSucceedForCustomServiceWithoutCategory() {
        Customer customer = new Customer();
        customer.setId(1L);

        ServiceType custom = new ServiceType(1L, "Serviço sob medida", null);

        InspectionCreateRequestDTO dto = new InspectionCreateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, 1L,
                null, null, null, null, null
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(custom));

        inspectionService.create(1L, dto);

        verify(inspectionRepository).save(any());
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
        inspection.setServiceType(new ServiceType(1L, "Service", null));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", "10154894-9", true,
                null, null, null, null, null
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.update(1L, dto);

        assertThat(inspection.getArtNumber()).isEqualTo("10154894-9");
    }

    @Test
    void updateShouldRejectCaldeiraMissingEquipmentFieldsEvenForUnrelatedEdit() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setIsCustomer(true);

        // Inspeção antiga: Caldeira cadastrada antes dos campos de equipamento existirem.
        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(true);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Caldeira", ServiceCategory.CALDEIRA));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "só mudando a observação", null, true,
                null, null, null, null, null
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        assertThatThrownBy(() -> inspectionService.update(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("manufacturer");

        verify(inspectionRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateShouldRejectEditingInactiveInspection() {
        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(false);
        inspection.setCustomer(new Customer());
        inspection.setServiceType(new ServiceType(1L, "Service", null));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "nova obs", null, false,
                null, null, null, null, null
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
        inspection.setServiceType(new ServiceType(1L, "Service", null));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, true,
                null, null, null, null, null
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
        inspection.setServiceType(new ServiceType(1L, "Service", null));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, true,
                null, null, null, null, null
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
        inspection.setServiceType(new ServiceType(1L, "Service", null));

        InspectionUpdateRequestDTO dto = new InspectionUpdateRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null, false,
                null, null, null, null, null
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
        verify(reminderService).deletePendingByInspectionId(1L);
        verify(reminderService).deletePendingByInspectionId(2L);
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
        inspection.setServiceType(new ServiceType(1L, "Service", null));

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.deactivate(1L, new InspectionDeactivateRequestDTO(InspectionDeactivationReason.CLIENT_DECLINED));

        assertThat(inspection.getIsActive()).isFalse();
        assertThat(inspection.getDeactivationReason()).isEqualTo(InspectionDeactivationReason.CLIENT_DECLINED);
        assertThat(customer.getIsCustomer()).isTrue();
        assertThat(customer.getIsActive()).isTrue();
        verify(reminderService).deletePendingByInspectionId(1L);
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
        trigger.setServiceType(new ServiceType(1L, "Service", null));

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
        trigger.setServiceType(new ServiceType(1L, "Service", null));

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
    void renewShouldRejectMissingEquipmentFieldRequiredByInheritedServiceCategory() {
        Customer customer = new Customer();
        customer.setId(1L);

        Inspection previous = new Inspection();
        previous.setId(1L);
        previous.setIsActive(true);
        previous.setIsRenewed(false);
        previous.setCustomer(customer);
        previous.setServiceType(new ServiceType(1L, "Compressor", ServiceCategory.COMPRESSOR));

        InspectionRenewRequestDTO dto = new InspectionRenewRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null,
                "Fabricante", null, "10cv", null, null
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(previous));

        assertThatThrownBy(() -> inspectionService.renew(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("model");

        verify(inspectionRepository, never()).save(any());
    }

    @Test
    void renewShouldPersistEquipmentFieldsOnNewInspection() {
        Customer customer = new Customer();
        customer.setId(1L);

        Inspection previous = new Inspection();
        previous.setId(1L);
        previous.setIsActive(true);
        previous.setIsRenewed(false);
        previous.setCustomer(customer);
        previous.setServiceType(new ServiceType(1L, "Compressor", ServiceCategory.COMPRESSOR));

        InspectionRenewRequestDTO dto = new InspectionRenewRequestDTO(
                LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 10), "obs", null,
                "Fabricante", "Modelo Y", "10cv", null, null
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(previous));

        inspectionService.renew(1L, dto);

        ArgumentCaptor<Inspection> captor = ArgumentCaptor.forClass(Inspection.class);
        verify(inspectionRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getManufacturer()).isEqualTo("FABRICANTE");
        assertThat(captor.getValue().getModel()).isEqualTo("MODELO Y");
        assertThat(captor.getValue().getNotes()).isEqualTo("OBS");
        assertThat(captor.getValue().getCapacity()).isEqualTo("10cv");
        verify(reminderService).deletePendingByInspectionId(1L);
    }

    private Inspection followableInspection() {
        Customer customer = new Customer();
        customer.setId(7L);
        customer.setIsActive(true);

        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(true);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Service", null));
        return inspection;
    }

    @Test
    void newInspectionShouldStartWithoutFollowUp() {
        assertThat(new Inspection().getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.NO_FOLLOW_UP);
        assertThat(new Inspection().getCustomerNotifiedDate()).isNull();
    }

    @Test
    void notifyCustomerShouldMoveToCustomerNotifiedAndRecordToday() {
        Inspection inspection = followableInspection();
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.notifyCustomer(1L);

        assertThat(inspection.getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.CUSTOMER_NOTIFIED);
        assertThat(inspection.getCustomerNotifiedDate()).isEqualTo(LocalDate.now());
        verify(reminderService).completeDueContactByInspectionId(1L);
    }

    @Test
    void notifyingAgainShouldRefreshTheNotificationDate() {
        Inspection inspection = followableInspection();
        inspection.setFollowUpStatus(InspectionFollowUpStatus.CUSTOMER_NOTIFIED);
        inspection.setCustomerNotifiedDate(LocalDate.now().minusDays(9));
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.notifyCustomer(1L);

        assertThat(inspection.getCustomerNotifiedDate()).isEqualTo(LocalDate.now());
    }

    @Test
    void scheduleServiceShouldCreateReminderLinkedToInspectionAndCustomerAndMoveToScheduled() {
        Inspection inspection = followableInspection();
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));
        LocalDate date = LocalDate.now().plusDays(5);

        inspectionService.scheduleService(1L, new InspectionScheduleRequestDTO(date, LocalTime.of(14, 0), "Fazer o serviço"));

        ArgumentCaptor<ReminderCreateRequestDTO> captor = ArgumentCaptor.forClass(ReminderCreateRequestDTO.class);
        verify(reminderService).create(captor.capture());
        assertThat(captor.getValue().text()).isEqualTo("Fazer o serviço");
        assertThat(captor.getValue().dueDate()).isEqualTo(date);
        assertThat(captor.getValue().dueTime()).isEqualTo(LocalTime.of(14, 0));
        assertThat(captor.getValue().customerId()).isEqualTo(7L);
        assertThat(captor.getValue().inspectionId()).isEqualTo(1L);
        assertThat(captor.getValue().kind()).isEqualTo(ReminderKind.SERVICE);
        verify(reminderService).deletePendingByInspectionIdAndKinds(1L, List.of(ReminderKind.CONTACT));
        assertThat(inspection.getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.SERVICE_SCHEDULED);
    }

    @Test
    void scheduleServiceShouldKeepTheNotificationDate() {
        Inspection inspection = followableInspection();
        inspection.setFollowUpStatus(InspectionFollowUpStatus.CUSTOMER_NOTIFIED);
        LocalDate notified = LocalDate.now().minusDays(3);
        inspection.setCustomerNotifiedDate(notified);
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.scheduleService(1L, new InspectionScheduleRequestDTO(LocalDate.now().plusDays(2), null, "x"));

        assertThat(inspection.getCustomerNotifiedDate()).isEqualTo(notified);
    }

    @Test
    void markServiceDoneShouldMoveToServiceDone() {
        Inspection inspection = followableInspection();
        inspection.setFollowUpStatus(InspectionFollowUpStatus.SERVICE_SCHEDULED);
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.markServiceDone(1L);

        assertThat(inspection.getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.SERVICE_DONE);
        verify(reminderService).deletePendingByInspectionIdAndKinds(
                1L, List.of(ReminderKind.SERVICE, ReminderKind.CONTACT));
    }

    @Test
    void followUpActionsShouldRejectInactiveInspection() {
        Inspection inspection = followableInspection();
        inspection.setIsActive(false);
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        assertThatThrownBy(() -> inspectionService.notifyCustomer(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inactive");
        assertThatThrownBy(() -> inspectionService.markServiceDone(1L))
                .isInstanceOf(BusinessException.class);

        assertThat(inspection.getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.NO_FOLLOW_UP);
        verifyNoInteractions(reminderService);
    }

    @Test
    void followUpActionsShouldRejectInactiveCustomer() {
        Inspection inspection = followableInspection();
        inspection.getCustomer().setIsActive(false);
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        assertThatThrownBy(() -> inspectionService.scheduleService(
                1L, new InspectionScheduleRequestDTO(LocalDate.now(), null, "x")))
                .isInstanceOf(BusinessException.class);

        verifyNoInteractions(reminderService);
    }

    private Inspection scheduledInspection(LocalDate notifiedDate) {
        Customer customer = new Customer();
        customer.setId(7L);
        customer.setIsActive(true);

        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(true);
        inspection.setCustomer(customer);
        inspection.setServiceType(new ServiceType(1L, "Service", null));
        inspection.setFollowUpStatus(InspectionFollowUpStatus.SERVICE_SCHEDULED);
        inspection.setCustomerNotifiedDate(notifiedDate);
        return inspection;
    }

    @Test
    void cancelScheduleShouldDeleteTheServiceReminderAndGoBackToCustomerNotified() {
        Inspection inspection = scheduledInspection(LocalDate.now().minusDays(2));
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.cancelSchedule(1L);

        assertThat(inspection.getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.CUSTOMER_NOTIFIED);
        verify(reminderService).deleteServiceReminderByInspectionId(1L);
    }

    @Test
    void cancelScheduleShouldGoBackToNoFollowUpWhenTheCustomerWasNeverNotified() {
        Inspection inspection = scheduledInspection(null);
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.cancelSchedule(1L);

        assertThat(inspection.getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.NO_FOLLOW_UP);
    }

    @Test
    void undoServiceDoneShouldGoBackToCustomerNotifiedWhenTheCustomerWasNotified() {
        Inspection inspection = scheduledInspection(LocalDate.now().minusDays(3));
        inspection.setFollowUpStatus(InspectionFollowUpStatus.SERVICE_DONE);
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.undoServiceDone(1L);

        assertThat(inspection.getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.CUSTOMER_NOTIFIED);
    }

    @Test
    void undoServiceDoneShouldGoBackToNoFollowUpWhenTheCustomerWasNeverNotified() {
        Inspection inspection = scheduledInspection(null);
        inspection.setFollowUpStatus(InspectionFollowUpStatus.SERVICE_DONE);
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.undoServiceDone(1L);

        assertThat(inspection.getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.NO_FOLLOW_UP);
    }

    @Test
    void undoServiceDoneShouldDoNothingWhenTheServiceIsNotDone() {
        Inspection inspection = scheduledInspection(null);
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.undoServiceDone(1L);

        assertThat(inspection.getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.SERVICE_SCHEDULED);
    }

    @Test
    void cancelScheduleShouldDoNothingWhenTheServiceIsNotScheduled() {
        Inspection inspection = scheduledInspection(null);
        inspection.setFollowUpStatus(InspectionFollowUpStatus.CUSTOMER_NOTIFIED);
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));

        inspectionService.cancelSchedule(1L);

        assertThat(inspection.getFollowUpStatus()).isEqualTo(InspectionFollowUpStatus.CUSTOMER_NOTIFIED);
        verifyNoInteractions(reminderService);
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
    void deleteShouldRemoveTheCompletedRemindersTogetherWithTheInspection() {
        Inspection inspection = new Inspection();
        inspection.setId(1L);

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));
        when(reminderService.hasPendingByInspectionId(1L)).thenReturn(false);

        inspectionService.delete(1L);

        verify(reminderService).deleteByInspectionId(1L);
        verify(inspectionRepository).delete(inspection);
    }

    @Test
    void deleteShouldThrowWhenInspectionHasPendingReminders() {
        Inspection inspection = new Inspection();
        inspection.setId(1L);

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inspection));
        when(reminderService.hasPendingByInspectionId(1L)).thenReturn(true);

        assertThatThrownBy(() -> inspectionService.delete(1L))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("INSPECTION_HAS_ACTIVE_REMINDERS");

        verify(reminderService, never()).deleteByInspectionId(anyLong());
        verify(inspectionRepository, never()).delete(inspection);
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
