package com.engenhariamaas.wartung.domain.inspectionDocument;

import com.engenhariamaas.wartung.domain.config.FileUploadValidator;
import com.engenhariamaas.wartung.domain.document.DocumentResponseDTO;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InspectionDocumentService {

    private final InspectionDocumentRepository documentRepository;
    private final InspectionRepository inspectionRepository;
    private final FileUploadValidator fileUploadValidator;

    @Transactional(readOnly = true)
    public DocumentResponseDTO findById(Long id) {
        InspectionDocument doc = findOrThrow(id);
        return new DocumentResponseDTO(doc);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponseDTO> findByInspection(Long inspectionId) {
        return documentRepository.findByInspectionId(inspectionId)
                .stream()
                .map(DocumentResponseDTO::new)
                .toList();
    }

    @Transactional
    public List<DocumentResponseDTO> createAll(Long inspectionId, List<MultipartFile> files) {
        Inspection inspection = inspectionRepository.findById(inspectionId)
                .orElseThrow(() -> new EntityNotFoundException("Inspection not found"));

        inspection.requireDocumentsEditable();

        return files.stream()
                .map(file -> saveDocument(inspection, file))
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        InspectionDocument document = findOrThrow(id);

        document.getInspection().requireDocumentsEditable();

        documentRepository.delete(document);

        // O arquivo não é recuperável, então a exclusão fica registrada (sem desreferenciar associação nula).
        Inspection inspection = document.getInspection();
        log.info("Inspection document DELETED: '{}' (id={}, inspection id={})",
                document.getName(), id, inspection != null ? inspection.getId() : null);
    }

    @Transactional(readOnly = true)
    public byte[] getContentById(Long id) {

        InspectionDocument document = findOrThrow(id);

        return document.originalContent();
    }

    private DocumentResponseDTO saveDocument(Inspection inspection, MultipartFile file) {
        fileUploadValidator.validate(file);

        InspectionDocument document = new InspectionDocument();
        document.setInspection(inspection);
        document.attach(file);

        documentRepository.save(document);

        log.info("Inspection document uploaded: '{}' (id={}, inspection id={}, {} bytes)",
                document.getName(), document.getId(), inspection.getId(), document.getSize());
        return new DocumentResponseDTO(document);
    }

    private InspectionDocument findOrThrow(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Document not found"));
    }
}
