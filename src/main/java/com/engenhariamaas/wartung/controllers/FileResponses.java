package com.engenhariamaas.wartung.controllers;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.nio.charset.StandardCharsets;

/** Resposta de arquivo para download, com o nome codificado para aceitar acentos e aspas. */
final class FileResponses {

    private FileResponses() {
    }

    static ResponseEntity<byte[]> attachment(MediaType mediaType, String filename, byte[] content) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build().toString())
                .contentType(mediaType)
                .contentLength(content.length)
                .body(content);
    }
}
