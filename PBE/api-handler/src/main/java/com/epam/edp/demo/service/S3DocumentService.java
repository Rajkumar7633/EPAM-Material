package com.epam.edp.demo.service;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
/**
 * Handles file validation, upload to S3, presign (view URL), and deletion.
 *
 * mock-enabled=false (prod)  - S3: stores S3 key, generates pre-signed URLs.
 * mock-enabled=true  (local) - filesystem: stores localhost URL, returned as-is.
 *
 * Stored value in BookingEntity.documentUrls = S3 key or localhost URL.
 * To view the file: call generatePresignedUrl(storedValue).
 *
 * Accepted formats: PDF, JPEG | Max file size: 200 KB
 */
@Service
public class S3DocumentService {
    private static final Logger log = LoggerFactory.getLogger(S3DocumentService.class);
    private static final long MAX_FILE_SIZE = 200L * 1024;
    private static final long MAX_PHOTO_FILE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_CONTENT_TYPES =
            Set.of("application/pdf", "image/jpeg", "image/jpg");
    private static final Set<String> ALLOWED_PHOTO_CONTENT_TYPES =
            Set.of("image/jpeg", "image/jpg", "image/png");
    private static final Duration PRESIGN_DURATION = Duration.ofHours(1);
    @Value("${app.s3.bucket-name:test-bucket}")
    private String bucketName;
    @Value("${aws.region:ap-southeast-1}")
    private String region;
    @Value("${app.s3.mock-enabled:false}")
    private boolean mockEnabled;
    @Value("${app.openapi.server-url:http://localhost:8080/api/v1}")
    private String serverUrl;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    public S3DocumentService(S3Client s3Client, S3Presigner s3Presigner) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
    }
    // ── Validation ──────────────────────────────────────────────────────────────
    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty or missing.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File \"" + file.getOriginalFilename() + "\" exceeds the 200 KB size limit "
                    + "(" + (file.getSize() / 1024) + " KB).");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException(
                    "File \"" + file.getOriginalFilename() + "\" has an unsupported format. "
                    + "Only PDF and JPEG are accepted.");
        }
    }
    // ── Upload ───────────────────────────────────────────────────────────────────
    public String uploadFile(MultipartFile file, String bookingId, String userId) throws IOException {
        return mockEnabled ? uploadLocal(file, bookingId, userId) : uploadToS3(file, bookingId, userId);
    }

    public String uploadProfilePhoto(MultipartFile file, String userId) throws IOException {
        validateProfilePhoto(file);
        return mockEnabled ? uploadPhotoLocal(file, userId) : uploadPhotoToS3(file, userId);
    }
    // ── Presign ──────────────────────────────────────────────────────────────────
    public String generatePresignedUrl(String storedValue) {
        if (storedValue == null) return null;
        if (storedValue.startsWith("http://") || storedValue.startsWith("https://")) {
            if (storedValue.contains("localhost") || storedValue.contains("127.0.0.1")) {
                return storedValue;
            }
            return presign(extractKeyFromUrl(storedValue));
        }
        return presign(storedValue);
    }
    // ── Delete ───────────────────────────────────────────────────────────────────
    public void deleteObject(String storedValue) {
        if (storedValue == null || storedValue.startsWith("http://")) return;
        if (mockEnabled) return;
        try {
            String key = storedValue.startsWith("https://")
                    ? extractKeyFromUrl(storedValue) : storedValue;
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucketName.strip()).key(key).build());
            log.info("Deleted S3 object: {}", key);
        } catch (Exception e) {
            log.warn("Failed to delete S3 object {}: {}", storedValue, e.getMessage());
        }
    }
    // ── Private helpers ──────────────────────────────────────────────────────────
    private void validateProfilePhoto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded photo is empty or missing.");
        }
        if (file.getSize() > MAX_PHOTO_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Photo exceeds the 5 MB size limit (" + (file.getSize() / (1024 * 1024)) + " MB).");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_PHOTO_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Unsupported photo format. Only JPEG and PNG are accepted.");
        }
    }

    private String uploadPhotoToS3(MultipartFile file, String userId) throws IOException {
        String bucket = bucketName.strip();
        String ext = extractExtension(file.getOriginalFilename());
        String key = "profiles/" + userId + "/" + UUID.randomUUID() + ext;
        s3Client.putObject(
                PutObjectRequest.builder().bucket(bucket).key(key)
                        .contentType(file.getContentType()).build(),
                RequestBody.fromBytes(file.getBytes()));
        log.info("Uploaded profile photo to S3 key: {}", key);
        return "https://s3." + region + ".amazonaws.com/" + bucket + "/" + key;
    }

    private String uploadPhotoLocal(MultipartFile file, String userId) throws IOException {
        Path dir = Paths.get(System.getProperty("java.io.tmpdir"), "booking-docs");
        Files.createDirectories(dir);
        String ext = extractExtension(file.getOriginalFilename());
        String filename = "profile_" + userId + "_" + UUID.randomUUID() + ext;
        Path dest = dir.resolve(filename);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
        }
        String url = serverUrl.stripTrailing() + "/documents/" + filename;
        log.info("[MOCK-S3] Saved profile photo locally: {} -> {}", dest, url);
        return url;
    }

    private String uploadToS3(MultipartFile file, String bookingId, String userId) throws IOException {
        String bucket = bucketName.strip();
        String originalName = file.getOriginalFilename();
        String safeName = (originalName != null && !originalName.isBlank())
                ? originalName.replaceAll("[^a-zA-Z0-9._\\-]", "_")
                : UUID.randomUUID() + extractExtension(originalName);
        String key = "bookings/" + userId + "/" + bookingId + "/" + safeName;
        s3Client.putObject(
                PutObjectRequest.builder().bucket(bucket).key(key)
                        .contentType(file.getContentType()).build(),
                RequestBody.fromBytes(file.getBytes()));
        log.info("Uploaded to S3 key: {}", key);
        return key;
    }
    private String uploadLocal(MultipartFile file, String bookingId, String userId) throws IOException {
        Path dir = Paths.get(System.getProperty("java.io.tmpdir"), "booking-docs");
        Files.createDirectories(dir);
        String originalName = file.getOriginalFilename();
        String safeName = (originalName != null && !originalName.isBlank())
                ? originalName.replaceAll("[^a-zA-Z0-9._\\-]", "_")
                : bookingId + "_" + UUID.randomUUID() + extractExtension(originalName);
        String filename = userId + "_" + bookingId + "_" + safeName;
        Path dest = dir.resolve(filename);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
        }
        String url = serverUrl.stripTrailing() + "/documents/" + filename;
        log.info("[MOCK-S3] Saved locally: {} -> {}", dest, url);
        return url;
    }
    private String presign(String key) {
        try {
            GetObjectPresignRequest req = GetObjectPresignRequest.builder()
                    .signatureDuration(PRESIGN_DURATION)
                    .getObjectRequest(GetObjectRequest.builder()
                            .bucket(bucketName.strip()).key(key).build())
                    .build();
            return s3Presigner.presignGetObject(req).url().toString();
        } catch (Exception e) {
            log.warn("Pre-sign failed for key {}: {}", key, e.getMessage());
            return null;
        }
    }
    private String extractKeyFromUrl(String url) {
        try {
            String path = new URL(url).getPath();
            return path.startsWith("/") ? path.substring(1) : path;
        } catch (Exception e) {
            log.warn("Could not parse S3 URL '{}', using as-is: {}", url, e.getMessage());
            return url;
        }
    }
    private String extractExtension(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return "." + filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }
}