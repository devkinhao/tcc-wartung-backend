package com.engenhariamaas.wartung.domain.serviceType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceTypeRepository extends JpaRepository<ServiceType, Long> {

    List<ServiceType> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);
}