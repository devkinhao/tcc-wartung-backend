package com.engenhariamaas.wartung.domain.user.permission;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    Set<Permission> findByNameIn(Set<String> names);

    List<Permission> findAllByOrderByDescriptionAsc();
}

