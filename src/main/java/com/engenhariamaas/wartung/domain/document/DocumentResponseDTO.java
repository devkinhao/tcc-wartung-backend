package com.engenhariamaas.wartung.domain.document;

import java.time.LocalDateTime;

public record DocumentResponseDTO(Long id,
                                  String description,
                                  String name,
                                  int size,
                                  LocalDateTime uploadDate
                                  ) {

    public DocumentResponseDTO(Document document) {
        this(document.getId(),
                document.getDescription(),
                document.getName(),
                document.getSize(),
                document.getUploadDate());
    }
}
