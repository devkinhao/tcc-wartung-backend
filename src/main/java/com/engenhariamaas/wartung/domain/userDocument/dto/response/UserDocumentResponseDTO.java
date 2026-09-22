package com.engenhariamaas.wartung.domain.userDocument.dto.response;

import com.engenhariamaas.wartung.domain.userDocument.UserDocument;

import java.time.LocalDateTime;

public record UserDocumentResponseDTO(Long id,
                                      String description,
                                      String name,
                                      int size,
                                      LocalDateTime uploadDate
                                      ) {

    public UserDocumentResponseDTO(UserDocument userDocument) {
        this(userDocument.getId(),
                userDocument.getDescription(),
                userDocument.getName(),
                userDocument.getSize(),
                userDocument.getUploadDate());
    }

}
