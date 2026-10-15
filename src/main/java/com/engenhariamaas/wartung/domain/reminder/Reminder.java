package com.engenhariamaas.wartung.domain.reminder;

import com.engenhariamaas.wartung.domain.customer.Customer;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "LEMBRETE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
@EntityListeners(AuditingEntityListener.class)
public class Reminder {

    @Id
    @Column(name = "COD_LEMBRETE")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "DES_LEMBRETE", length = 500, nullable = false)
    private String text;

    @Column(name = "DAT_LEMBRETE", nullable = false)
    private LocalDate dueDate;

    @Column(name = "HOR_LEMBRETE")
    private LocalTime dueTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIP_LEMBRETE", length = 20, nullable = false)
    private ReminderKind kind = ReminderKind.GENERAL;

    @Column(name = "LOG_CONCLUIDO", nullable = false)
    private Boolean done = false;

    @Column(name = "DAT_CONCLUSAO")
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "COD_INSPECAO")
    private Inspection inspection;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "COD_CLIENTE")
    private Customer customer;

    @CreationTimestamp
    @Column(name = "DAT_INSERCAO")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "DAT_ALTERACAO")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "COD_USUARIO_INSERIU", updatable = false)
    private Long createdBy;

    @LastModifiedBy
    @Column(name = "COD_USUARIO_ALTEROU")
    private Long updatedBy;

}
