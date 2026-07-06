package com.engenhariamaas.wartung.domain.serviceType;

import com.engenhariamaas.wartung.domain.serviceType.dto.response.ServiceTypeResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceTypeService {

    private final ServiceTypeRepository serviceTypeRepository;

    public List<ServiceTypeResponseDTO> findAll() {
        return serviceTypeRepository.findAllByOrderByNameAsc()
                .stream()
                .map(ServiceTypeResponseDTO::new)
                .toList();
    }
}


