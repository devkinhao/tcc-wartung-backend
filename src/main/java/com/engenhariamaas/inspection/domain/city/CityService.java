package com.engenhariamaas.inspection.domain.city;

import com.engenhariamaas.inspection.domain.city.dto.response.CityResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CityService {

    @Autowired
    private CityRepository cityRepository;

    public List<CityResponseDTO> findAll() {
        return cityRepository.findAllByOrderByNameAsc()
                .stream()
                .map(CityResponseDTO::new)
                .toList();
    }
}
