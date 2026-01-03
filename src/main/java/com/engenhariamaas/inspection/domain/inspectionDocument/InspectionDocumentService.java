package com.engenhariamaas.inspection.domain.inspectionDocument;

import com.engenhariamaas.inspection.domain.inspection.Inspection;
import com.engenhariamaas.inspection.domain.inspection.InspectionRepository;
import com.engenhariamaas.inspection.domain.inspectionDocument.dto.request.InspectionDocumentRequestDTO;
import com.engenhariamaas.inspection.domain.inspectionDocument.dto.response.InspectionDocumentResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InspectionDocumentService {

    @Autowired
    private InspectionDocumentRepository documentRepository;

    @Autowired
    private InspectionRepository inspectionRepository;

    public InspectionDocumentResponseDTO findById(Long id) {
        InspectionDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Document not found"));
        return new InspectionDocumentResponseDTO(doc);
    }

    public List<InspectionDocumentResponseDTO> findByInspection(Long inspectionId) {
        return documentRepository.findByInspectionId(inspectionId)
                .stream()
                .map(InspectionDocumentResponseDTO::new)
                .toList();
    }

    @Transactional
    public InspectionDocumentResponseDTO create(Long inspectionId, InspectionDocumentRequestDTO dto) throws IOException {
        InspectionDocument document = createEntityFromDto(inspectionId, dto);
        documentRepository.save(document);
        return new InspectionDocumentResponseDTO(document);
    }

    @Transactional
    public void delete(Long id) {
        InspectionDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Document not found"));
        documentRepository.delete(document);
    }

    public byte[] getContentById(Long id) {
        InspectionDocument doc = documentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Document not found"));
        return doc.getContent();
    }

    /* DTO to Entity converter */

    private InspectionDocument createEntityFromDto(Long inspectionId, InspectionDocumentRequestDTO dto) throws IOException {
        Inspection inspection = inspectionRepository.findById(inspectionId)
                .orElseThrow(() -> new EntityNotFoundException("Inspection not found"));

        InspectionDocument document = new InspectionDocument();
        document.setInspection(inspection);
        document.setDescription(dto.description());
        document.setName(dto.file().getOriginalFilename());
        document.setContent(dto.file().getBytes());
        document.setSize((int) dto.file().getSize());
        document.setUploadDate(LocalDateTime.now());

        return document;
    }
}

