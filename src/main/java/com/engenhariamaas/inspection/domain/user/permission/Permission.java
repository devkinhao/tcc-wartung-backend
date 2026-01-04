package com.engenhariamaas.inspection.domain.user.permission;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "PERMISSAO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COD_PERMISSAO")
    private Long id;

    @Column(name = "NOM_PERMISSAO", nullable = false, unique = true)
    private String name;

    @Column(name = "DES_PERMISSAO", nullable = false)
    private String description;
}
