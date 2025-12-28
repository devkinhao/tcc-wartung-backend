package com.engenhariamaas.inspection.domain.user;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "USUARIO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COD_USUARIO")
    private Long id;

    @Column(name = "NOM_USUARIO", nullable = false, unique = true)
    private String username;

    @Column(name = "DES_SENHA", nullable = false)
    private String password;

    @Column(name = "NOM_COMPLETO")
    private String fullName;

    @Column(name = "NUM_CPF")
    private String cpf;

    @Column(name = "DES_EMAIL")
    private String email;

    @Column(name = "LOG_ATIVO")
    private Boolean isActive;

    @Column(name = "NUM_REGISTRO_CREA")
    private String creaNumber;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "USUARIO_PERMISSAO",
            joinColumns = @JoinColumn(name = "COD_USUARIO"),
            inverseJoinColumns = @JoinColumn(name = "COD_PERMISSAO")
    )
    private Set<Permission> permissions = new HashSet<>();
}

