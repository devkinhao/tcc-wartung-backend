package com.engenhariamaas.wartung.domain.user.passwordreset;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    Optional<PasswordResetToken> findByToken(String token);

    /** Um novo pedido invalida os tokens anteriores do usuário, e aproveita para apagar os já expirados de qualquer um. */
    @Transactional
    @Modifying
    @Query("DELETE FROM PasswordResetToken t WHERE t.user.id = :userId OR t.expiresAt < :now")
    void deleteSupersededAndExpired(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}
