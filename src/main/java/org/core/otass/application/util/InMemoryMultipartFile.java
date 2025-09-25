package org.core.otass.application.util;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import org.springframework.lang.NonNull;
import org.springframework.web.multipart.MultipartFile;

public class InMemoryMultipartFile implements MultipartFile {

    private final String name;
    private final String originalFilename;
    private final String contentType;
    private final byte[] content;

    public InMemoryMultipartFile(String name, String originalFilename, byte[] content) {
        this.name = name;
        this.originalFilename = originalFilename;
        this.contentType = detectarMimeType(originalFilename);
        this.content = (content != null) ? content : new byte[0];
    }

    private String detectarMimeType(String fileName) {
        try {
            String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
            // Intentar detectar MIME usando Java NIO
            String mime = Files.probeContentType(Path.of(fileName));
            if (mime != null) {
                return mime;
            }
            // Si no lo detecta, asignar según extensión
            return switch (ext) {
                case "pdf" -> "application/pdf";
                case "xlsx" -> Constantes.CONTENT_TYPE_EXCEL;
                case "xls" -> "application/vnd.ms-excel";
                case "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
                case "doc" -> "application/msword";
                case "txt" -> "text/plain";
                default -> "application/octet-stream"; // genérico
            };
        } catch (Exception e) {
            return "application/octet-stream";
        }
    }

    @Override
    @NonNull
    public String getName() {
        return name;
    }

    @Override
    public String getOriginalFilename() {
        return originalFilename;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public boolean isEmpty() {
        return content.length == 0;
    }

    @Override
    public long getSize() {
        return content.length;
    }

    @Override
    @NonNull
    public byte[] getBytes() {
        return content;
    }

    @Override
    @NonNull
    public InputStream getInputStream() {
        return new ByteArrayInputStream(content);
    }

    @Override
    public void transferTo(@NonNull File dest) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            fos.write(content);
        }
    }
}
