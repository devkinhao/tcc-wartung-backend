package com.engenhariamaas.inspection.domain.city;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CIDADE")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class City {

    @Id
    @Column(name = "COD_CIDADE")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NOM_CIDADE", length = 50, nullable = false)
    private String name;

    @Column(name = "COD_IBGE")
    private int ibgeCode;

    @Column(name = "SIG_UF", length = 2, nullable = false)
    private String stateAbbreviation;
}
