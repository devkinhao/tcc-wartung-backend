package com.engenhariamaas.wartung.domain.city;

import com.engenhariamaas.wartung.domain.city.dto.response.CityResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityService {

    private final CityRepository cityRepository;

    public List<CityResponseDTO> findAll() {
        return cityRepository.findAllByOrderByNameAsc()
                .stream()
                .map(CityResponseDTO::new)
                .toList();
    }
}
