package com.engenhariamaas.wartung.domain.user.passwordreset;

import com.engenhariamaas.wartung.domain.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "TOKEN_REDEFINICAO_SENHA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COD_TOKEN_REDEFINICAO_SENHA")
    private Long id;

    @Column(name = "DES_TOKEN", length = 255, nullable = false, unique = true)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_USUARIO", nullable = false)
    private User user;

    @Column(name = "DAT_EXPIRACAO", nullable = false)
    private LocalDateTime expiresAt;

    @CreationTimestamp
    @Column(name = "DAT_INSERCAO", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "DAT_UTILIZACAO")
    private LocalDateTime usedAt;
}
