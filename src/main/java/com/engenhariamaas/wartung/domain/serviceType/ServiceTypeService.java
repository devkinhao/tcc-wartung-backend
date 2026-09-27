package com.engenhariamaas.wartung.domain.serviceType;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.serviceType.dto.request.ServiceTypeCreateRequestDTO;
import com.engenhariamaas.wartung.domain.serviceType.dto.request.ServiceTypeUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.serviceType.dto.response.ServiceTypeResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceTypeService {

    private final ServiceTypeRepository serviceTypeRepository;
    private final InspectionRepository inspectionRepository;

    @Transactional(readOnly = true)
    public List<ServiceTypeResponseDTO> findAll() {
        return serviceTypeRepository.findAllByOrderByNameAsc()
                .stream()
                .map(ServiceTypeResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public ServiceTypeResponseDTO findById(Long id) {
        return serviceTypeRepository.findById(id)
                .map(ServiceTypeResponseDTO::new)
                .orElseThrow(() -> new EntityNotFoundException("Service type not found"));
    }

    @Transactional
    public ServiceTypeResponseDTO create(ServiceTypeCreateRequestDTO dto) {
        if (serviceTypeRepository.existsByNameIgnoreCase(dto.name())) {
            throw new BusinessException("Service type already exists", "SERVICE_TYPE_ALREADY_EXISTS");
        }

        ServiceType serviceType = new ServiceType();
        serviceType.setName(dto.name());

        serviceTypeRepository.save(serviceType);

        log.info("Tipo de serviço criado: '{}' (id={})", serviceType.getName(), serviceType.getId());

        return new ServiceTypeResponseDTO(serviceType);
    }

    @Transactional
    public ServiceTypeResponseDTO update(Long id, ServiceTypeUpdateRequestDTO dto) {
        ServiceType serviceType = serviceTypeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Service type not found"));

        if (!serviceType.getName().equalsIgnoreCase(dto.name()) && serviceTypeRepository.existsByNameIgnoreCase(dto.name())) {
            throw new BusinessException("Service type already exists", "SERVICE_TYPE_ALREADY_EXISTS");
        }

        String previousName = serviceType.getName();
        serviceType.setName(dto.name());

        serviceTypeRepository.saveAndFlush(serviceType);

        if (!previousName.equals(dto.name())) {
            log.info("Tipo de serviço id={} renomeado: '{}' -> '{}'", id, previousName, dto.name());
        }

        return new ServiceTypeResponseDTO(serviceType);
    }

    @Transactional
    public void delete(Long id) {
        ServiceType serviceType = serviceTypeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Service type not found"));

        if (inspectionRepository.existsByServiceTypeId(id)) {
            throw new BusinessException("Cannot delete a service type with linked inspections. Remove the inspections first.", "SERVICE_TYPE_HAS_INSPECTIONS");
        }

        serviceTypeRepository.delete(serviceType);

        log.info("Tipo de serviço EXCLUÍDO: '{}' (id={})", serviceType.getName(), id);
    }
}
