package com.engenhariamaas.wartung.domain.userDocument;

import com.engenhariamaas.wartung.domain.config.FileUploadValidator;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserRepository;
import com.engenhariamaas.wartung.infra.util.CompressionUtil;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDocumentServiceTest {

    @Mock
    private UserDocumentRepository documentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private FileUploadValidator fileUploadValidator;

    @InjectMocks
    private UserDocumentService userDocumentService;

    @Test
    void findByUsernameShouldThrowWhenUserNotFound() {
        when(userRepository.findByUsernameAndIsActiveTrue("erick")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDocumentService.findByUsername("erick"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void createAllShouldSaveEachFileForTheResolvedUser() {
        User user = userOf(1L, "erick");
        List<MultipartFile> files = List.of(
                new MockMultipartFile("files", "laudo.pdf", "application/pdf", new byte[]{1, 2, 3})
        );

        when(userRepository.findByUsernameAndIsActiveTrue("erick")).thenReturn(Optional.of(user));

        userDocumentService.createAll("erick", files);

        verify(documentRepository).save(any(UserDocument.class));
    }

    @Test
    void deleteShouldRemoveDocumentWhenOwnedByUser() {
        User user = userOf(1L, "erick");
        UserDocument document = new UserDocument();
        document.setId(10L);
        document.setUser(user);

        when(userRepository.findByUsernameAndIsActiveTrue("erick")).thenReturn(Optional.of(user));
        when(documentRepository.findById(10L)).thenReturn(Optional.of(document));

        userDocumentService.delete("erick", 10L);

        verify(documentRepository).delete(document);
    }

    @Test
    void deleteShouldThrowWhenDocumentNotFound() {
        User user = userOf(1L, "erick");
        when(userRepository.findByUsernameAndIsActiveTrue("erick")).thenReturn(Optional.of(user));
        when(documentRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDocumentService.delete("erick", 10L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Document not found");
    }

    @Test
    void deleteShouldTreatAnotherUsersDocumentAsNotFound() {
        User owner = userOf(1L, "erick");
        User otherUser = userOf(2L, "outro");

        UserDocument document = new UserDocument();
        document.setId(10L);
        document.setUser(otherUser);

        when(userRepository.findByUsernameAndIsActiveTrue("erick")).thenReturn(Optional.of(owner));
        when(documentRepository.findById(10L)).thenReturn(Optional.of(document));

        assertThatThrownBy(() -> userDocumentService.delete("erick", 10L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Document not found");

        verify(documentRepository, never()).delete(any());
    }

    @Test
    void getContentByIdShouldDecompressStoredContentWhenOwnedByUser() throws Exception {
        User user = userOf(1L, "erick");
        byte[] original = "conteudo do documento".getBytes();

        UserDocument document = new UserDocument();
        document.setId(10L);
        document.setUser(user);
        document.setContent(CompressionUtil.compress(original));

        when(userRepository.findByUsernameAndIsActiveTrue("erick")).thenReturn(Optional.of(user));
        when(documentRepository.findById(10L)).thenReturn(Optional.of(document));

        byte[] result = userDocumentService.getContentById("erick", 10L);

        assertThat(result).isEqualTo(original);
    }

    @Test
    void getContentByIdShouldTreatAnotherUsersDocumentAsNotFound() {
        User owner = userOf(1L, "erick");
        User otherUser = userOf(2L, "outro");

        UserDocument document = new UserDocument();
        document.setId(10L);
        document.setUser(otherUser);

        when(userRepository.findByUsernameAndIsActiveTrue("erick")).thenReturn(Optional.of(owner));
        when(documentRepository.findById(10L)).thenReturn(Optional.of(document));

        assertThatThrownBy(() -> userDocumentService.getContentById("erick", 10L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Document not found");
    }

    private User userOf(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        return user;
    }
}
