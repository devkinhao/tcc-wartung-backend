package com.engenhariamaas.inspection.domain.config;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "CONFIGURACAO",
        uniqueConstraints = @UniqueConstraint(name = "UK_CONFIG_NOME", columnNames = "NOM_CONFIG")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Configuration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COD_CONFIG")
    private Long id;

    @Column(name = "NOM_CONFIG", nullable = false, length = 100)
    private String name;

    @Column(name = "VAL_CONFIG", nullable = false, length = 100)
    private String value;
}

