package com.engenhariamaas.wartung.domain.customer;

import com.engenhariamaas.wartung.domain.address.Address;
import com.engenhariamaas.wartung.domain.address.dto.request.AddressRequestDTO;
import com.engenhariamaas.wartung.domain.city.City;
import com.engenhariamaas.wartung.domain.city.CityRepository;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerCreateRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerUpdateAddressRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerUpdateGeneralRequestDTO;
import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.inspection.InspectionService;
import com.engenhariamaas.wartung.domain.inspection.enums.InspectionDeactivationReason;
import com.engenhariamaas.wartung.domain.reminder.ReminderService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private CityRepository cityRepository;
    @Mock
    private InspectionRepository inspectionRepository;
    @Mock
    private InspectionService inspectionService;
    @Mock
    private ReminderService reminderService;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void findByIdShouldThrowWhenCustomerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    void createShouldThrowWhenCityNotFound() {
        AddressRequestDTO addressDto = new AddressRequestDTO("Street", null, "Neighborhood", "10", "12345-000", 99L);
        CustomerCreateRequestDTO dto = new CustomerCreateRequestDTO(
                "Fantasy", "Legal", "12.345.678/0001-90", "111", "222", "a@b.com", AbvtexSealType.NAO_POSSUI, addressDto
        );

        when(customerRepository.existsByCnpj(dto.cnpj())).thenReturn(false);
        when(cityRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.create(dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("City not found");

        verify(customerRepository, never()).save(any());
    }

    @Test
    void createShouldThrowWhenCnpjAlreadyExists() {
        AddressRequestDTO addressDto = new AddressRequestDTO("Street", null, "Neighborhood", "10", "12345-000", 99L);
        CustomerCreateRequestDTO dto = new CustomerCreateRequestDTO(
                "Fantasy", "Legal", "12.345.678/0001-90", "111", "222", "a@b.com", AbvtexSealType.NAO_POSSUI, addressDto
        );

        when(customerRepository.existsByCnpj(dto.cnpj())).thenReturn(true);

        assertThatThrownBy(() -> customerService.create(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("CNPJ already exists");

        verifyNoInteractions(cityRepository);
        verify(customerRepository, never()).save(any());
    }

    @Test
    void updateAddressShouldThrowWhenCustomerNotFound() {
        CustomerUpdateAddressRequestDTO dto = new CustomerUpdateAddressRequestDTO(
                "Street", null, "Neighborhood", "10", "12345-000", 1L
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.updateAddress(1L, dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Customer not found");

        verifyNoInteractions(cityRepository);
    }

    @Test
    void updateAddressShouldThrowWhenCityNotFound() {
        Customer customer = new Customer();
        customer.setId(1L);

        CustomerUpdateAddressRequestDTO dto = new CustomerUpdateAddressRequestDTO(
                "Street", null, "Neighborhood", "10", "12345-000", 99L
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(cityRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.updateAddress(1L, dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("City not found");
    }

    private Customer customerWithAddress(Long id, boolean isCustomer) {
        City city = new City(1L, "City", 0, "SP");

        Address address = new Address();
        address.setStreet("Street");
        address.setNeighborhood("Neighborhood");
        address.setNumber("10");
        address.setZipCode("12345-000");
        address.setCity(city);

        Customer customer = new Customer();
        customer.setId(id);
        customer.setIsCustomer(isCustomer);
        customer.setCnpj(CURRENT_CNPJ);
        customer.setAddress(address);
        return customer;
    }

    private static final String CURRENT_CNPJ = "11.111.111/0001-11";

    @Test
    void updateGeneralShouldDeactivateInspectionsWhenCustomerStopsBeingCustomer() {
        Customer customer = customerWithAddress(1L, true);

        CustomerUpdateGeneralRequestDTO dto = new CustomerUpdateGeneralRequestDTO(
                "Fantasy", "Legal", CURRENT_CNPJ, false, AbvtexSealType.NAO_POSSUI
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.updateGeneral(1L, dto);

        verify(inspectionService).deactivateAllByCustomerId(1L, InspectionDeactivationReason.CUSTOMER_INACTIVATED);
    }

    @Test
    void updateGeneralShouldNotDeactivateInspectionsWhenCustomerRemainsCustomer() {
        Customer customer = customerWithAddress(1L, true);

        CustomerUpdateGeneralRequestDTO dto = new CustomerUpdateGeneralRequestDTO(
                "Fantasy", "Legal", CURRENT_CNPJ, true, AbvtexSealType.NAO_POSSUI
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.updateGeneral(1L, dto);

        verifyNoInteractions(inspectionService);
    }

    @Test
    void updateGeneralShouldNotDeactivateInspectionsWhenCustomerWasAlreadyNotCustomer() {
        Customer customer = customerWithAddress(1L, false);

        CustomerUpdateGeneralRequestDTO dto = new CustomerUpdateGeneralRequestDTO(
                "Fantasy", "Legal", CURRENT_CNPJ, false, AbvtexSealType.NAO_POSSUI
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.updateGeneral(1L, dto);

        verifyNoInteractions(inspectionService);
    }

    @Test
    void updateGeneralShouldUpdateCnpjWhenNotUsedByAnotherCompany() {
        Customer customer = customerWithAddress(1L, true);
        String newCnpj = "22.222.222/0001-22";

        CustomerUpdateGeneralRequestDTO dto = new CustomerUpdateGeneralRequestDTO(
                "Fantasy", "Legal", newCnpj, true, AbvtexSealType.NAO_POSSUI
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByCnpj(newCnpj)).thenReturn(false);

        customerService.updateGeneral(1L, dto);

        assertThat(customer.getCnpj()).isEqualTo(newCnpj);
    }

    @Test
    void updateGeneralShouldRejectCnpjAlreadyUsedByAnotherCompany() {
        Customer customer = customerWithAddress(1L, true);
        String takenCnpj = "22.222.222/0001-22";

        CustomerUpdateGeneralRequestDTO dto = new CustomerUpdateGeneralRequestDTO(
                "Fantasy", "Legal", takenCnpj, true, AbvtexSealType.NAO_POSSUI
        );

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByCnpj(takenCnpj)).thenReturn(true);

        assertThatThrownBy(() -> customerService.updateGeneral(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("CNPJ already exists");

        assertThat(customer.getCnpj()).isEqualTo(CURRENT_CNPJ);
        verify(customerRepository, never()).saveAndFlush(any());
    }

    @Test
    void deactivateShouldThrowWhenCustomerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.deactivate(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    void deactivateShouldMarkCompanyInactiveAndNonCustomerAndDeactivateInspections() {
        Customer customer = customerWithAddress(1L, true);
        customer.setIsActive(true);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.deactivate(1L);

        assertThat(customer.getIsActive()).isFalse();
        assertThat(customer.getIsCustomer()).isFalse();
        verify(inspectionService).deactivateAllByCustomerId(1L, InspectionDeactivationReason.COMPANY_CLOSED);
    }

    @Test
    void reactivateShouldThrowWhenCustomerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.reactivate(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    void reactivateShouldMarkCompanyActiveAndCustomerWithoutTouchingInspections() {
        Customer customer = customerWithAddress(1L, false);
        customer.setIsActive(false);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.reactivate(1L);

        assertThat(customer.getIsActive()).isTrue();
        assertThat(customer.getIsCustomer()).isTrue();
        verifyNoInteractions(inspectionService);
    }

    @Test
    void deleteShouldThrowWhenCustomerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.delete(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Customer not found");
    }

    @Test
    void deleteShouldRemoveCustomerWhenNoInspectionsLinked() {
        Customer customer = new Customer();
        customer.setId(1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(inspectionRepository.existsByCustomerId(1L)).thenReturn(false);

        customerService.delete(1L);

        verify(customerRepository).delete(customer);
    }

    @Test
    void deleteShouldRemoveTheCompletedRemindersTogetherWithTheCustomer() {
        Customer customer = new Customer();
        customer.setId(1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reminderService.hasPendingByCustomerId(1L)).thenReturn(false);

        customerService.delete(1L);

        verify(reminderService).deleteByCustomerId(1L);
        verify(customerRepository).delete(customer);
    }

    @Test
    void deleteShouldThrowWhenCustomerHasPendingReminders() {
        Customer customer = new Customer();
        customer.setId(1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(reminderService.hasPendingByCustomerId(1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.delete(1L))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("CUSTOMER_HAS_ACTIVE_REMINDERS");

        verify(reminderService, never()).deleteByCustomerId(anyLong());
        verify(customerRepository, never()).delete(customer);
    }

    @Test
    void deleteShouldThrowWhenCustomerHasLinkedInspections() {
        Customer customer = new Customer();
        customer.setId(1L);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(inspectionRepository.existsByCustomerId(1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.delete(1L))
                .isInstanceOf(BusinessException.class);

        verify(customerRepository, never()).delete(customer);
    }
}
