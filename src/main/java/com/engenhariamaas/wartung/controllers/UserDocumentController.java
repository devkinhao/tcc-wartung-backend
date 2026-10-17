package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.userDocument.UserDocumentService;
import com.engenhariamaas.wartung.domain.document.DocumentResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Documentos pessoais do usuário autenticado. Opera sempre sobre o usuário resolvido via
 * {@link Authentication}, nunca por id na URL, então a posse é garantida por construção.
 */
@RestController
@RequestMapping("/users/me/documents")
@RequiredArgsConstructor
public class UserDocumentController {

    private final UserDocumentService documentService;

    @GetMapping
    public ResponseEntity<List<DocumentResponseDTO>> list(Authentication authentication) {
        List<DocumentResponseDTO> docs = documentService.findByUsername(authentication.getName());
        return ResponseEntity.ok(docs);
    }

    @PostMapping
    public ResponseEntity<List<DocumentResponseDTO>> upload(Authentication authentication,
                                                                  @RequestParam List<MultipartFile> files) {
        List<DocumentResponseDTO> created = documentService.createAll(authentication.getName(), files);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(Authentication authentication, @PathVariable Long id) {
        String username = authentication.getName();

        DocumentResponseDTO docDto = documentService.findById(username, id);
        byte[] content = documentService.getContentById(username, id);

        return FileResponses.attachment(MediaType.APPLICATION_OCTET_STREAM, docDto.name(), content);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication authentication, @PathVariable Long id) {
        documentService.delete(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
