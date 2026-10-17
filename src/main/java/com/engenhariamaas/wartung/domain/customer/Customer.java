package com.engenhariamaas.wartung.domain.customer;

import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.legalentity.LegalEntity;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "CLIENTE")
@Getter
@Setter
@NoArgsConstructor
@AttributeOverride(name = "cnpj", column = @Column(name = "NUM_CNPJ_CLIENTE", length = 18, nullable = false))
@EqualsAndHashCode(of = "id", callSuper = false)
@EntityListeners(AuditingEntityListener.class)
public class Customer extends LegalEntity {

    @Id
    @Column(name = "COD_CLIENTE")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "LOG_CLIENTE")
    private Boolean isCustomer = true;

    @Column(name = "LOG_ATIVO")
    private Boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIP_SELO_ABVTEX")
    private AbvtexSealType abvtexSeal;

    @CreatedBy
    @Column(name = "COD_USUARIO_INSERIU", updatable = false)
    private Long createdBy;

    @LastModifiedBy
    @Column(name = "COD_USUARIO_ALTEROU")
    private Long updatedBy;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.PERSIST)
    private List<Inspection> inspections = new ArrayList<>();

    /** Empresa desativada não aceita alterações nem novos vínculos. */
    public void requireActive() {
        if (!Boolean.TRUE.equals(isActive)) {
            throw new BusinessException("Cannot change a deactivated company", "CUSTOMER_INACTIVE");
        }
    }

}
