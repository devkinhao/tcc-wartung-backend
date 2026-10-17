package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.inspectionDocument.InspectionDocumentService;
import com.engenhariamaas.wartung.domain.document.DocumentResponseDTO;
import lombok.RequiredArgsConstructor;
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
    public ResponseEntity<DocumentResponseDTO> findById(@PathVariable Long id) {
        DocumentResponseDTO dto = documentService.findById(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping()
    public ResponseEntity<List<DocumentResponseDTO>> listByInspection(@PathVariable Long inspectionId) {
        List<DocumentResponseDTO> docs = documentService.findByInspection(inspectionId);
        return ResponseEntity.ok(docs);
    }

    @PostMapping()
    public ResponseEntity<List<DocumentResponseDTO>> upload(@PathVariable Long inspectionId,
                                                                      @RequestParam List<MultipartFile> files) {

        List<DocumentResponseDTO> created = documentService.createAll(inspectionId, files);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {

        DocumentResponseDTO docDto = documentService.findById(id);
        byte[] content = documentService.getContentById(id);

        return FileResponses.attachment(MediaType.APPLICATION_OCTET_STREAM, docDto.name(), content);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

