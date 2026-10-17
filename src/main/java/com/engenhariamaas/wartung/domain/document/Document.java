package com.engenhariamaas.wartung.domain.document;

import com.engenhariamaas.wartung.infra.util.CompressionUtil;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;

/** Arquivo enviado e guardado no banco, comprimido, que as colunas de documento de inspeção e de usuário compartilham. */
@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
public abstract class Document {

    @Id
    @Column(name = "COD_DOCUMENTO")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "DES_DOCUMENTO", length = 50)
    private String description;

    @Column(name = "NOM_DOCUMENTO", length = 100, nullable = false)
    private String name;

    @Column(name = "TAM_DOCUMENTO", nullable = false)
    private int size;

    @Column(name = "CON_DOCUMENTO", columnDefinition = "bytea", nullable = false)
    private byte[] content;

    @Column(name = "DAT_UPLOAD_ARQUIVO", nullable = false)
    private LocalDateTime uploadDate;

    /** Grava o arquivo enviado: nome, tamanho original, data e o conteúdo comprimido. */
    public void attach(MultipartFile file) {
        try {
            content = CompressionUtil.compress(file.getBytes());
        } catch (IOException e) {
            throw new IllegalStateException("Error reading uploaded file", e);
        }
        name = file.getOriginalFilename();
        size = (int) file.getSize();
        uploadDate = LocalDateTime.now();
    }

    /** Conteúdo original do arquivo, descomprimido. */
    public byte[] originalContent() {
        try {
            return CompressionUtil.decompress(content);
        } catch (IOException e) {
            throw new IllegalStateException("Error decompressing document", e);
        }
    }
}
