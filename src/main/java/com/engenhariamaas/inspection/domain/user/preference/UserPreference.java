package com.engenhariamaas.inspection.domain.user.preference;

import com.engenhariamaas.inspection.domain.user.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "USUARIO_PREFERENCIA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@IdClass(UserPreferenceId.class)
public class UserPreference {

    @Id
    @Column(name = "COD_USUARIO")
    private Long userId;

    @Id
    @Column(name = "NOM_PREFERENCIA")
    private String name;

    @Column(name = "VAL_PREFERENCIA", nullable = false)
    private String value;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "COD_USUARIO", insertable = false, updatable = false)
    private User user;
}

