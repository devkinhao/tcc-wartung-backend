package com.engenhariamaas.wartung.domain.inspectionDocument;

import com.engenhariamaas.wartung.domain.config.FileUploadValidator;
import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import com.engenhariamaas.wartung.domain.inspection.Inspection;
import com.engenhariamaas.wartung.domain.inspection.InspectionRepository;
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
class InspectionDocumentServiceTest {

    @Mock
    private InspectionDocumentRepository documentRepository;
    @Mock
    private InspectionRepository inspectionRepository;
    @Mock
    private FileUploadValidator fileUploadValidator;

    @InjectMocks
    private InspectionDocumentService inspectionDocumentService;

    @Test
    void findByIdShouldThrowWhenDocumentNotFound() {
        when(documentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inspectionDocumentService.findById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Document not found");
    }

    @Test
    void deleteShouldThrowWhenDocumentNotFound() {
        when(documentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inspectionDocumentService.delete(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Document not found");
    }

    @Test
    void deleteShouldRemoveDocumentWhenFound() {
        InspectionDocument document = new InspectionDocument();
        document.setId(1L);
        document.setInspection(activeInspection());
        when(documentRepository.findById(1L)).thenReturn(Optional.of(document));

        inspectionDocumentService.delete(1L);

        verify(documentRepository).delete(document);
    }

    @Test
    void deleteShouldRejectWhenInspectionInactive() {
        Inspection inactive = new Inspection();
        inactive.setIsActive(false);

        InspectionDocument document = new InspectionDocument();
        document.setId(1L);
        document.setInspection(inactive);
        when(documentRepository.findById(1L)).thenReturn(Optional.of(document));

        assertThatThrownBy(() -> inspectionDocumentService.delete(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inactive inspection");

        verify(documentRepository, never()).delete(any());
    }

    @Test
    void createAllShouldRejectWhenInspectionInactive() {
        Inspection inactive = new Inspection();
        inactive.setId(1L);
        inactive.setIsActive(false);

        List<MultipartFile> files = List.of(
                new MockMultipartFile("files", "report.pdf", "application/pdf", new byte[]{1, 2, 3})
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(inactive));

        assertThatThrownBy(() -> inspectionDocumentService.createAll(1L, files))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("inactive inspection");

        verify(documentRepository, never()).save(any());
    }

    @Test
    void deleteShouldRemoveDocumentWhenInspectionRenewed() {
        InspectionDocument document = new InspectionDocument();
        document.setId(1L);
        document.setInspection(renewedInspection());
        when(documentRepository.findById(1L)).thenReturn(Optional.of(document));

        inspectionDocumentService.delete(1L);

        verify(documentRepository).delete(document);
    }

    @Test
    void createAllShouldSaveDocumentsWhenInspectionRenewed() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("files", "report.pdf", "application/pdf", new byte[]{1, 2, 3})
        );
        when(inspectionRepository.findById(1L)).thenReturn(Optional.of(renewedInspection()));

        inspectionDocumentService.createAll(1L, files);

        verify(documentRepository).save(any(InspectionDocument.class));
    }

    private Inspection renewedInspection() {
        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(false);
        inspection.setIsRenewed(true);
        return inspection;
    }

    private Inspection activeInspection() {
        Inspection inspection = new Inspection();
        inspection.setId(1L);
        inspection.setIsActive(true);
        return inspection;
    }

    @Test
    void createAllShouldThrowWhenInspectionNotFound() {
        List<MultipartFile> files = List.of(
                new MockMultipartFile("files", "report.pdf", "application/pdf", new byte[]{1, 2, 3})
        );

        when(inspectionRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inspectionDocumentService.createAll(1L, files))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Inspection not found");
    }

    @Test
    void getContentByIdShouldDecompressStoredContent() throws Exception {
        byte[] original = "conteudo do documento".getBytes();
        InspectionDocument document = new InspectionDocument();
        document.setId(1L);
        document.setContent(CompressionUtil.compress(original));

        when(documentRepository.findById(1L)).thenReturn(Optional.of(document));

        byte[] result = inspectionDocumentService.getContentById(1L);

        assertThat(result).isEqualTo(original);
    }

    @Test
    void getContentByIdShouldThrowWhenDocumentNotFound() {
        when(documentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inspectionDocumentService.getContentById(1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Document not found");
    }
}
