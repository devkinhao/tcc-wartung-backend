package com.engenhariamaas.inspection.controllers;

import com.engenhariamaas.inspection.domain.inspectionDocument.InspectionDocumentService;
import com.engenhariamaas.inspection.domain.inspectionDocument.dto.request.InspectionDocumentRequestDTO;
import com.engenhariamaas.inspection.domain.inspectionDocument.dto.response.InspectionDocumentResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/inspections/{inspectionId}/documents")
@RequiredArgsConstructor
public class InspectionDocumentController {

    private final InspectionDocumentService documentService;

    @GetMapping("/{id}")
    public ResponseEntity<InspectionDocumentResponseDTO> findById(@PathVariable Long id) {
        InspectionDocumentResponseDTO dto = documentService.findById(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping()
    public ResponseEntity<List<InspectionDocumentResponseDTO>> listByInspection(@PathVariable Long inspectionId) {
        List<InspectionDocumentResponseDTO> docs = documentService.findByInspection(inspectionId);
        return ResponseEntity.ok(docs);
    }

    @PostMapping()
    public ResponseEntity<InspectionDocumentResponseDTO> upload(@PathVariable Long inspectionId,
                                                                @RequestParam String description,
                                                                @RequestParam MultipartFile file) throws IOException {

        InspectionDocumentResponseDTO dto = documentService.create(inspectionId, new InspectionDocumentRequestDTO(description, file));
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {

        InspectionDocumentResponseDTO docDto = documentService.findById(id);
        byte[] content = documentService.getContentById(id);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + docDto.name() + "\""
                )
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(content.length)
                .body(content);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

