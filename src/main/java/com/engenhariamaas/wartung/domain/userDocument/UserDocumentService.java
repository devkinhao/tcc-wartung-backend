package com.engenhariamaas.wartung.domain.userDocument;

import com.engenhariamaas.wartung.domain.config.FileUploadValidator;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import com.engenhariamaas.wartung.domain.userDocument.dto.response.UserDocumentResponseDTO;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDocumentService {

    private final UserDocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final FileUploadValidator fileUploadValidator;

    public List<UserDocumentResponseDTO> findByUsername(String username) {
        User user = requireUser(username);
        return documentRepository.findByUserIdOrderByUploadDateDesc(user.getId())
                .stream()
                .map(UserDocumentResponseDTO::new)
                .toList();
    }

    @Transactional
    public List<UserDocumentResponseDTO> createAll(String username, List<MultipartFile> files) {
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
    public UserDocumentResponseDTO findById(String username, Long id) {
        User user = requireUser(username);
        return new UserDocumentResponseDTO(findOwnedOrThrow(user, id));
    }

    @Transactional(readOnly = true)
    public byte[] getContentById(String username, Long id) {
        User user = requireUser(username);
        UserDocument document = findOwnedOrThrow(user, id);

        try {
            return CompressionUtil.decompress(document.getContent());
        } catch (IOException e) {
            throw new IllegalStateException("Error decompressing document", e);
        }
    }

    private User requireUser(String username) {
        return userRepository.findByUsername(username)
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

    private UserDocumentResponseDTO saveDocument(User user, MultipartFile file) {
        fileUploadValidator.validateSize(file);
        fileUploadValidator.validateExtension(file);

        UserDocument document = new UserDocument();
        document.setUser(user);
        document.setName(file.getOriginalFilename());
        document.setContent(compress(file));
        document.setSize((int) file.getSize());
        document.setUploadDate(LocalDateTime.now());

        documentRepository.save(document);

        log.info("User document uploaded: '{}' (id={}, {} bytes)", document.getName(), document.getId(), document.getSize());
        return new UserDocumentResponseDTO(document);
    }

    private byte[] compress(MultipartFile file) {
        try {
            return CompressionUtil.compress(file.getBytes());
        } catch (IOException e) {
            throw new IllegalStateException("Error reading uploaded file", e);
        }
    }
}
