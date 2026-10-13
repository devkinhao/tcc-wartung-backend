package com.engenhariamaas.wartung.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findAllByIsActiveTrueOrderByUsernameAsc();

    Optional<User> findByIdAndIsActiveTrue(Long id);

    Optional<User> findByUsername(String username);

    List<User> findAllByIsActiveTrue();

    List<User> findAllByEmailIgnoreCaseAndIsActiveTrue(String email);

    // Quem tem e-mail, está há mais tempo que o limite sem acessar e ainda não foi avisado desde o último acesso.
    @Query("""
            SELECT u FROM User u
            WHERE u.isActive = true
              AND u.email IS NOT NULL AND u.email <> ''
              AND COALESCE(u.lastAccessAt, u.createdAt) < :limit
              AND (u.inactivityNoticeAt IS NULL OR u.inactivityNoticeAt < u.lastAccessAt)
            """)
    List<User> findInactiveNotYetNotified(@Param("limit") LocalDateTime limit);
}

