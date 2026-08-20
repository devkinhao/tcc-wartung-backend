package com.engenhariamaas.wartung.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findAllByIsActiveTrueOrderByUsernameAsc();

    Optional<User> findByIdAndIsActiveTrue(Long id);

    Optional<User> findByUsername(String username);

    List<User> findAllByIsActiveTrue();

    List<User> findAllByEmailIgnoreCaseAndIsActiveTrue(String email);
}

