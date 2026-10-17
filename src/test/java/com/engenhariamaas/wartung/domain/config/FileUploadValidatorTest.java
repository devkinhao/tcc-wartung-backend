package com.engenhariamaas.wartung.domain.config;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileUploadValidatorTest {

    @Mock
    private ConfigurationService configurationService;

    @InjectMocks
    private FileUploadValidator fileUploadValidator;

    @Test
    void validateSizeShouldThrowWhenFileExceedsConfiguredLimit() {
        when(configurationService.getIntValue(ConfigNames.MAX_FILE_SIZE_MB)).thenReturn(1);

        MockMultipartFile file = new MockMultipartFile("file", "report.pdf", "application/pdf", new byte[2 * 1024 * 1024]);

        assertThatThrownBy(() -> fileUploadValidator.validateSize(file))
                .isInstanceOf(MaxUploadSizeExceededException.class);
    }

    @Test
    void validateSizeShouldPassWhenFileWithinConfiguredLimit() {
        when(configurationService.getIntValue(ConfigNames.MAX_FILE_SIZE_MB)).thenReturn(1);

        MockMultipartFile file = new MockMultipartFile("file", "report.pdf", "application/pdf", new byte[1024]);

        assertThatCode(() -> fileUploadValidator.validateSize(file)).doesNotThrowAnyException();
    }

    @Test
    void validateShouldCheckSizeNameAndExtension() {
        when(configurationService.getIntValue(ConfigNames.MAX_FILE_SIZE_MB)).thenReturn(1);
        when(configurationService.getValue(ConfigNames.ALLOWED_FILE_EXTENSIONS)).thenReturn("pdf");

        MockMultipartFile valid = new MockMultipartFile("file", "ok.pdf", "application/pdf", new byte[]{1});
        MockMultipartFile tooBig = new MockMultipartFile("file", "ok.pdf", "application/pdf", new byte[2 * 1024 * 1024]);
        MockMultipartFile longName = new MockMultipartFile("file", "a".repeat(100) + ".pdf", "application/pdf", new byte[]{1});
        MockMultipartFile badExtension = new MockMultipartFile("file", "ok.exe", "application/octet-stream", new byte[]{1});

        assertThatCode(() -> fileUploadValidator.validate(valid)).doesNotThrowAnyException();
        assertThatThrownBy(() -> fileUploadValidator.validate(tooBig)).isInstanceOf(MaxUploadSizeExceededException.class);
        assertThatThrownBy(() -> fileUploadValidator.validate(longName)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> fileUploadValidator.validate(badExtension)).isInstanceOf(BusinessException.class);
    }

    @Test
    void validateNameShouldThrowWhenNameExceedsColumnLimit() {
        MockMultipartFile file = new MockMultipartFile("file", "a".repeat(97) + ".pdf", "application/pdf", new byte[]{1});

        assertThatThrownBy(() -> fileUploadValidator.validateName(file))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("code", "FILE_NAME_TOO_LONG");
    }

    @Test
    void validateNameShouldPassWhenNameHasExactlyColumnLimit() {
        MockMultipartFile file = new MockMultipartFile("file", "a".repeat(96) + ".pdf", "application/pdf", new byte[]{1});

        assertThatCode(() -> fileUploadValidator.validateName(file)).doesNotThrowAnyException();
    }

    @Test
    void validateExtensionShouldThrowWhenExtensionNotAllowed() {
        when(configurationService.getValue(ConfigNames.ALLOWED_FILE_EXTENSIONS)).thenReturn("pdf,docx,png");

        MockMultipartFile file = new MockMultipartFile("file", "malware.exe", "application/octet-stream", new byte[]{1});

        assertThatThrownBy(() -> fileUploadValidator.validateExtension(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("File extension not allowed");
    }

    @Test
    void validateExtensionShouldThrowWhenFilenameHasNoExtension() {
        MockMultipartFile file = new MockMultipartFile("file", "report", "application/octet-stream", new byte[]{1});

        assertThatThrownBy(() -> fileUploadValidator.validateExtension(file))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("must have an extension");
    }

    @Test
    void validateExtensionShouldPassWhenExtensionAllowed() {
        when(configurationService.getValue(ConfigNames.ALLOWED_FILE_EXTENSIONS)).thenReturn("pdf,docx,png");

        MockMultipartFile file = new MockMultipartFile("file", "report.PDF", "application/pdf", new byte[]{1});

        assertThatCode(() -> fileUploadValidator.validateExtension(file)).doesNotThrowAnyException();
    }
}
