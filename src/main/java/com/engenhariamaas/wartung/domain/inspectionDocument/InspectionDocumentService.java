package com.engenhariamaas.wartung.domain.inspectionDocument;

import com.engenhariamaas.wartung.domain.config.FileUploadValidator;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
import com.engenhariamaas.wartung.domain.inspectionDocument.dto.response.InspectionDocumentResponseDTO;
import com.engenhariamaas.wartung.infra.util.CompressionUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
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
    public List<InspectionDocumentResponseDTO> createAll(Long inspectionId, List<MultipartFile> files) {
        Inspection inspection = inspectionRepository.findById(inspectionId)
                .orElseThrow(() -> new EntityNotFoundException("Inspection not found"));

        requireActiveInspection(inspection);

        return files.stream()
                .map(file -> saveDocument(inspection, file))
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        InspectionDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Document not found"));

        requireActiveInspection(document.getInspection());

        documentRepository.delete(document);

        // Documentos de inspeção guardam as ARTs e comprovantes: a exclusão de um
        // anexo precisa ficar registrada, já que o arquivo em si não é recuperável.
        // Mesmo cuidado dos demais logs: nunca desreferenciar associação sem checar,
        // para que o registro não vire uma nova causa de falha da própria exclusão.
        Inspection inspection = document.getInspection();
        log.info("Documento de inspeção EXCLUÍDO: '{}' (id={}, inspeção id={})",
                document.getName(), id, inspection != null ? inspection.getId() : null);
    }

    private void requireActiveInspection(Inspection inspection) {
        if (!Boolean.TRUE.equals(inspection.getIsActive())) {
            throw new BusinessException(
                    "Cannot change documents of an inactive inspection. Reactivate it first.",
                    "INSPECTION_INACTIVE");
        }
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

    private InspectionDocumentResponseDTO saveDocument(Inspection inspection, MultipartFile file) {
        fileUploadValidator.validateSize(file);
        fileUploadValidator.validateExtension(file);

        InspectionDocument document = new InspectionDocument();
        document.setInspection(inspection);
        document.setName(file.getOriginalFilename());
        document.setContent(compress(file));
        document.setSize((int) file.getSize());
        document.setUploadDate(LocalDateTime.now());

        documentRepository.save(document);
        return new InspectionDocumentResponseDTO(document);
    }

    private byte[] compress(MultipartFile file) {
        try {
            return CompressionUtil.compress(file.getBytes());
        } catch (IOException e) {
            throw new IllegalStateException("Error reading uploaded file", e);
        }
    }
}
