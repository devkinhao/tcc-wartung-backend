package com.engenhariamaas.wartung.domain.config;

import com.engenhariamaas.wartung.domain.exceptions.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class FileUploadValidator {

    /** Tamanho da coluna NOM_DOCUMENTO, onde o nome original do arquivo é gravado. */
    private static final int FILE_NAME_MAX_LENGTH = 100;

    private final ConfigurationService configurationService;

    public void validate(MultipartFile file) {
        validateSize(file);
        validateName(file);
        validateExtension(file);
    }

    public void validateSize(MultipartFile file) {
        long maxBytes = configurationService.getIntValue(ConfigNames.MAX_FILE_SIZE_MB) * 1024L * 1024L;

        if (file.getSize() > maxBytes) {
            throw new MaxUploadSizeExceededException(maxBytes);
        }
    }

    public void validateName(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename != null && filename.length() > FILE_NAME_MAX_LENGTH) {
            throw new BusinessException(
                    "File name must have at most " + FILE_NAME_MAX_LENGTH + " characters", "FILE_NAME_TOO_LONG");
        }
    }

    public void validateExtension(MultipartFile file) {
        String filename = file.getOriginalFilename();
        int dotIndex = filename == null ? -1 : filename.lastIndexOf('.');

        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            throw new BusinessException("File must have an extension", "FILE_EXTENSION_MISSING");
        }

        String extension = filename.substring(dotIndex + 1).toLowerCase();

        Set<String> allowedExtensions = Arrays.stream(
                        configurationService.getValue(ConfigNames.ALLOWED_FILE_EXTENSIONS).split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        if (!allowedExtensions.contains(extension)) {
            throw new BusinessException("File extension not allowed: ." + extension, "FILE_EXTENSION_NOT_ALLOWED");
        }
    }
}
