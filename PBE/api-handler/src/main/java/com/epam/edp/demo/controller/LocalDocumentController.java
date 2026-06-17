package com.epam.edp.demo.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Serves documents stored locally when {@code app.s3.mock-enabled=true}.
 * <p>
 * Files are saved to {@code %TEMP%/booking-docs/<filename>} by
 * {@link com.epam.edp.demo.service.S3DocumentService} in mock mode,
 * and exposed at {@code GET /api/v1/documents/<filename>}.
 * <p>
 * This controller is harmless in production (the directory simply won't exist).
 */
@RestController
@RequestMapping("/documents")
@Tag(name = "Documents", description = "Local document serving (mock/dev mode only)")
public class LocalDocumentController {

    private static final Path DOCS_DIR =
            Paths.get(System.getProperty("java.io.tmpdir"), "booking-docs");

    @Operation(summary = "Retrieve a locally stored document (dev/mock mode)")
    @GetMapping("/{filename}")
    public ResponseEntity<Resource> getDocument(@PathVariable String filename) throws IOException {
        // Basic path-traversal guard
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return ResponseEntity.badRequest().build();
        }

        Path file = DOCS_DIR.resolve(filename).normalize();
        if (!file.startsWith(DOCS_DIR) || !Files.exists(file)) {
            return ResponseEntity.notFound().build();
        }

        byte[] data = Files.readAllBytes(file);
        String contentType = Files.probeContentType(file);
        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .contentLength(data.length)
                .body(new ByteArrayResource(data));
    }
}

