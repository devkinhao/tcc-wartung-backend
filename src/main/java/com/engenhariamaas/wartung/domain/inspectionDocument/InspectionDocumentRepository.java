package com.engenhariamaas.wartung.domain.inspectionDocument;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InspectionDocumentRepository extends JpaRepository<InspectionDocument, Long> {

    List<InspectionDocument> findByInspectionId(Long inspectionId);

    boolean existsByInspectionId(Long inspectionId);
}