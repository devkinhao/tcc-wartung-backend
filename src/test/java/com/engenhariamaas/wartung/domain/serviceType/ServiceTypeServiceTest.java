package com.engenhariamaas.wartung.domain.serviceType;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.serviceType.dto.request.ServiceTypeCreateRequestDTO;
import com.engenhariamaas.wartung.domain.serviceType.dto.request.ServiceTypeUpdateRequestDTO;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceTypeServiceTest {

    @Mock
    private ServiceTypeRepository serviceTypeRepository;
    @Mock
    private InspectionRepository inspectionRepository;

    @InjectMocks
    private ServiceTypeService serviceTypeService;

    @Test
    void findByIdShouldThrowWhenServiceTypeNotFound() {
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceTypeService.findById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Service type not found");
    }

    @Test
    void createShouldRejectWhenNameAlreadyExists() {
        ServiceTypeCreateRequestDTO dto = new ServiceTypeCreateRequestDTO("Manutenção");

        when(serviceTypeRepository.existsByNameIgnoreCase("Manutenção")).thenReturn(true);

        assertThatThrownBy(() -> serviceTypeService.create(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Service type already exists");

        verify(serviceTypeRepository, never()).save(any());
    }

    @Test
    void createShouldSaveWhenNameIsNew() {
        ServiceTypeCreateRequestDTO dto = new ServiceTypeCreateRequestDTO("Manutenção");

        when(serviceTypeRepository.existsByNameIgnoreCase("Manutenção")).thenReturn(false);

        serviceTypeService.create(dto);

        verify(serviceTypeRepository).save(any(ServiceType.class));
    }

    @Test
    void updateShouldThrowWhenServiceTypeNotFound() {
        ServiceTypeUpdateRequestDTO dto = new ServiceTypeUpdateRequestDTO("Manutenção");

        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceTypeService.update(1L, dto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Service type not found");
    }

    @Test
    void updateShouldRejectWhenNameAlreadyExistsForAnotherServiceType() {
        ServiceType serviceType = new ServiceType(1L, "Manutenção", null);
        ServiceTypeUpdateRequestDTO dto = new ServiceTypeUpdateRequestDTO("Calibração");

        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(serviceType));
        when(serviceTypeRepository.existsByNameIgnoreCase("Calibração")).thenReturn(true);

        assertThatThrownBy(() -> serviceTypeService.update(1L, dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Service type already exists");

        verify(serviceTypeRepository, never()).saveAndFlush(any());
    }

    @Test
    void updateShouldAllowKeepingSameName() {
        ServiceType serviceType = new ServiceType(1L, "Manutenção", null);
        ServiceTypeUpdateRequestDTO dto = new ServiceTypeUpdateRequestDTO("Manutenção");

        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(serviceType));

        serviceTypeService.update(1L, dto);

        verify(serviceTypeRepository).saveAndFlush(serviceType);
    }

    @Test
    void deleteShouldThrowWhenServiceTypeNotFound() {
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceTypeService.delete(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Service type not found");
    }

    @Test
    void deleteShouldRemoveWhenNoInspectionsLinked() {
        ServiceType serviceType = new ServiceType(1L, "Manutenção", null);

        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(serviceType));
        when(inspectionRepository.existsByServiceTypeId(1L)).thenReturn(false);

        serviceTypeService.delete(1L);

        verify(serviceTypeRepository).delete(serviceType);
    }

    @Test
    void deleteShouldThrowWhenServiceTypeHasLinkedInspections() {
        ServiceType serviceType = new ServiceType(1L, "Manutenção", null);

        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(serviceType));
        when(inspectionRepository.existsByServiceTypeId(1L)).thenReturn(true);

        assertThatThrownBy(() -> serviceTypeService.delete(1L))
                .isInstanceOf(BusinessException.class);

        verify(serviceTypeRepository, never()).delete(serviceType);
    }
}
