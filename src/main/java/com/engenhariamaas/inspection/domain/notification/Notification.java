package com.engenhariamaas.inspection.domain.notification;

import com.engenhariamaas.inspection.domain.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "NOTIFICACAO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COD_NOTIFICACAO")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIP_NOTIFICACAO", length = 50, nullable = false)
    private NotificationType type;

    @Column(name = "DES_TITULO", length = 255, nullable = false)
    private String title;

    @Column(name = "DES_MENSAGEM", length = 500, nullable = false)
    private String message;

    @Column(name = "ID_REFERENCIA")
    private Long referenceId;

    @Column(name = "FOI_LIDA", nullable = false)
    private boolean read = false;

    @CreationTimestamp
    @Column(name = "DAT_INSERCAO", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_USUARIO", nullable = false)
    private User user;
}
