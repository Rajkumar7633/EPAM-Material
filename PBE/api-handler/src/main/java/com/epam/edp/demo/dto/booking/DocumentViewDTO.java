package com.epam.edp.demo.dto.booking;

/**
 * Represents a single uploaded booking document with a short-lived pre-signed URL
 * so the customer can view/download it from the private S3 bucket.
 */
public class DocumentViewDTO {
    /** The S3 key or local identifier stored in the database. */
    private String key;
    /** Short-lived pre-signed HTTPS URL (1 hour, for S3 objects). */
    private String presignedUrl;
    /** Human-readable filename extracted from the key. */
    private String filename;

    public DocumentViewDTO() {}

    public DocumentViewDTO(String key, String presignedUrl, String filename) {
        this.key = key;
        this.presignedUrl = presignedUrl;
        this.filename = filename;
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getPresignedUrl() { return presignedUrl; }
    public void setPresignedUrl(String presignedUrl) { this.presignedUrl = presignedUrl; }
    public String getFilename() { return filename; }
    public void setFilename(String filename) { this.filename = filename; }
}

