package com.engenhariamaas.wartung.domain.inspectionDocument;

import com.engenhariamaas.wartung.domain.config.FileUploadValidator;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.inspectionDocument.dto.request.InspectionDocumentRequestDTO;
import com.engenhariamaas.wartung.domain.inspectionDocument.dto.response.InspectionDocumentResponseDTO;
import com.engenhariamaas.wartung.infra.util.CompressionUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InspectionDocumentService {

    private final InspectionDocumentRepository documentRepository;
    private final InspectionRepository inspectionRepository;
    private final FileUploadValidator fileUploadValidator;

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

    @Transactional(readOnly = true)
    public byte[] getContentById(Long id) {

        InspectionDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Document not found"));

        try {
            return CompressionUtil.decompress(document.getContent());
        } catch (IOException e) {
            throw new IllegalStateException("Error decompressing document", e);
        }
    }

    /* DTO to Entity converter */

    private InspectionDocument createEntityFromDto(Long inspectionId, InspectionDocumentRequestDTO dto) throws IOException {
        fileUploadValidator.validateSize(dto.file());
        fileUploadValidator.validateExtension(dto.file());

        Inspection inspection = inspectionRepository.findById(inspectionId)
                .orElseThrow(() -> new EntityNotFoundException("Inspection not found"));

        InspectionDocument document = new InspectionDocument();
        document.setInspection(inspection);
        document.setDescription(dto.description());
        document.setName(dto.file().getOriginalFilename());
        document.setContent(CompressionUtil.compress(dto.file().getBytes()));
        document.setSize((int) dto.file().getSize());
        document.setUploadDate(LocalDateTime.now());

        return document;
    }
}

