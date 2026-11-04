package com.engenhariamaas.wartung.domain.userDocument;

import com.engenhariamaas.wartung.domain.config.FileUploadValidator;
import com.engenhariamaas.wartung.domain.document.DocumentResponseDTO;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDocumentService {

    private final UserDocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final FileUploadValidator fileUploadValidator;

    @Transactional(readOnly = true)
    public List<DocumentResponseDTO> findByUsername(String username) {
        User user = requireUser(username);
        return documentRepository.findByUserIdOrderByUploadDateDesc(user.getId())
                .stream()
                .map(DocumentResponseDTO::new)
                .toList();
    }

    @Transactional
    public List<DocumentResponseDTO> createAll(String username, List<MultipartFile> files) {
        User user = requireUser(username);

        return files.stream()
                .map(file -> saveDocument(user, file))
                .toList();
    }

    @Transactional
    public void delete(String username, Long id) {
        User user = requireUser(username);
        UserDocument document = findOwnedOrThrow(user, id);

        documentRepository.delete(document);

        // O arquivo não é recuperável, então a exclusão fica registrada.
        log.info("User document DELETED: '{}' (id={})", document.getName(), id);
    }

    @Transactional(readOnly = true)
    public DocumentResponseDTO findById(String username, Long id) {
        User user = requireUser(username);
        return new DocumentResponseDTO(findOwnedOrThrow(user, id));
    }

    @Transactional(readOnly = true)
    public byte[] getContentById(String username, Long id) {
        User user = requireUser(username);
        UserDocument document = findOwnedOrThrow(user, id);

        return document.originalContent();
    }

    private User requireUser(String username) {
        return userRepository.findByUsernameAndIsActiveTrue(username)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    /** Documento de outro usuário é tratado como inexistente — nunca confirma a posse alheia. */
    private UserDocument findOwnedOrThrow(User user, Long id) {
        UserDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Document not found"));

        if (!document.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("Document not found");
        }

        return document;
    }

    private DocumentResponseDTO saveDocument(User user, MultipartFile file) {
        fileUploadValidator.validate(file);

        UserDocument document = new UserDocument();
        document.setUser(user);
        document.attach(file);

        documentRepository.save(document);

        log.info("User document uploaded: '{}' (id={}, {} bytes)", document.getName(), document.getId(), document.getSize());
        return new DocumentResponseDTO(document);
    }
}
