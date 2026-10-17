package com.engenhariamaas.wartung.domain.inspectionDocument;

import com.engenhariamaas.wartung.domain.document.Document;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "INSPECAO_DOCUMENTO")
@Getter
@Setter
@NoArgsConstructor
public class InspectionDocument extends Document {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "COD_INSPECAO", nullable = false)
    private Inspection inspection;
}
