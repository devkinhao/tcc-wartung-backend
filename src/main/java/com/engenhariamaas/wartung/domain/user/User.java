package com.engenhariamaas.wartung.domain.user;

import com.engenhariamaas.wartung.domain.user.permission.Permission;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "USUARIO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COD_USUARIO")
    private Long id;

    @Column(name = "NOM_USUARIO", length = 50, nullable = false, unique = true)
    private String username;

    @Column(name = "DES_SENHA", length = 100, nullable = false)
    private String password;

    @Column(name = "NOM_COMPLETO", length = 50)
    private String fullName;

    @Column(name = "NUM_CPF", length = 14)
    private String cpf;

    @Column(name = "DES_EMAIL", length = 50)
    private String email;

    @Column(name = "NUM_CELULAR", length = 20)
    private String mobilePhone;

    @Column(name = "LOG_ATIVO")
    private Boolean isActive = true;

    @Column(name = "NUM_REGISTRO_CREA", length = 10)
    private String creaNumber;

    @Column(name = "DES_PROFISSAO", length = 60)
    private String profession;

    @Column(name = "IMG_AVATAR", columnDefinition = "bytea")
    private byte[] avatar;

    @Column(name = "TIP_CONTEUDO_AVATAR", length = 100)
    private String avatarContentType;

    @CreationTimestamp
    @Column(name = "DAT_INSERCAO", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "DAT_ALTERACAO", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "DAT_ULTIMO_ACESSO")
    private LocalDateTime lastAccessAt;

    @Column(name = "DAT_AVISO_INATIVIDADE")
    private LocalDateTime inactivityNoticeAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "USUARIO_PERMISSAO",
            joinColumns = @JoinColumn(name = "COD_USUARIO"),
            inverseJoinColumns = @JoinColumn(name = "COD_PERMISSAO")
    )
    private Set<Permission> permissions = new HashSet<>();

    /** Nome para tratar o usuário nos e-mails: o completo, ou o de login quando não há. */
    public String displayName() {
        return fullName != null ? fullName : username;
    }
}

