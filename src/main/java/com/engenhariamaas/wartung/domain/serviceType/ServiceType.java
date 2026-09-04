package com.engenhariamaas.wartung.domain.serviceType;

import com.engenhariamaas.wartung.domain.serviceType.enums.ServiceCategory;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "SERVICO")
@Getter
@Setter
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

    /** Null = serviço genérico/customizado, sem campos de equipamento exigidos. */
    @Enumerated(EnumType.STRING)
    @Column(name = "TIP_SERVICO", length = 30)
    private ServiceCategory category;

}
