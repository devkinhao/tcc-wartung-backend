package com.engenhariamaas.inspection.domain.inspectionDocument;

import java.util.Arrays;
import java.util.List;

import com.engenhariamaas.inspection.domain.inspection.Inspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InspectionDocumentRepository extends JpaRepository<InspectionDocument, Long> {

    List<InspectionDocument> findByInspectionId(Long inspectionId);
}