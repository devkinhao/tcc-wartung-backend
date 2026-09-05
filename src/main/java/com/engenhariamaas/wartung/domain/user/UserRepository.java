package com.engenhariamaas.wartung.domain.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findAllByIsActiveTrueOrderByUsernameAsc();

    Optional<User> findByIdAndIsActiveTrue(Long id);

    Optional<User> findByUsername(String username);

    List<User> findAllByIsActiveTrue();

    List<User> findAllByEmailIgnoreCaseAndIsActiveTrue(String email);

    /** Quantos usuários ativos possuem a permissão informada, desconsiderando um usuário. */
    @Query("""
            SELECT COUNT(u) FROM User u
            JOIN u.permissions p
            WHERE p.name = :permissionName
              AND u.isActive = true
              AND u.id <> :excludedUserId
            """)
    long countActiveUsersWithPermissionExcluding(@Param("permissionName") String permissionName,
                                                 @Param("excludedUserId") Long excludedUserId);
}

