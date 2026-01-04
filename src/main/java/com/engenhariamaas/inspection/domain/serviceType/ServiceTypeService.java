package com.engenhariamaas.inspection.domain.serviceType;

import com.engenhariamaas.inspection.domain.serviceType.dto.response.ServiceTypeResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceTypeService {

    @Autowired
    private ServiceTypeRepository serviceTypeRepository;

    public List<ServiceTypeResponseDTO> findAll() {
        return serviceTypeRepository.findAllByOrderByNameAsc()
                .stream()
                .map(ServiceTypeResponseDTO::new)
                .toList();
    }
}


