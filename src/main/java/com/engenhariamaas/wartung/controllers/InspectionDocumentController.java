package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocumentService;
import com.engenhariamaas.wartung.domain.inspectionDocument.dto.response.InspectionDocumentResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    public ResponseEntity<List<InspectionDocumentResponseDTO>> upload(@PathVariable Long inspectionId,
                                                                      @RequestParam List<MultipartFile> files) {

        List<InspectionDocumentResponseDTO> created = documentService.createAll(inspectionId, files);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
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

