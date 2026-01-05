package com.engenhariamaas.inspection.domain.config;

import com.engenhariamaas.inspection.domain.user.permission.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConfigurationRepository extends JpaRepository<Configuration, Long> {

    Optional<Configuration> findByName(String name);

    List<Configuration> findAllByOrderByNameAsc();

    List<Configuration> findAllByNameIn(Collection<String> names);

}

