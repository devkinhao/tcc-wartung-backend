package com.engenhariamaas.inspection.domain.serviceType;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "SERVICO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class ServiceType {

    @Id
    @Column(name = "COD_SERVICO")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "DES_SERVICO", length = 30)
    private String name;

}
