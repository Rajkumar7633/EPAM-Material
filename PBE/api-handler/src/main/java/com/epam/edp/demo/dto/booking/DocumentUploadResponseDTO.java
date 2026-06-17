package com.epam.edp.demo.dto.booking;

import java.util.ArrayList;
import java.util.List;

public class DocumentUploadResponseDTO {
    private String message;
    private int totalDocuments;
    private List<String> documentUrls;

    public DocumentUploadResponseDTO() {}

    public DocumentUploadResponseDTO(String message, int totalDocuments, List<String> documentUrls) {
        this.message = message;
        this.totalDocuments = totalDocuments;
        this.documentUrls = documentUrls == null ? null : new ArrayList<>(documentUrls);
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public int getTotalDocuments() { return totalDocuments; }
    public void setTotalDocuments(int totalDocuments) { this.totalDocuments = totalDocuments; }
    public List<String> getDocumentUrls() { return documentUrls == null ? null : new ArrayList<>(documentUrls); }
    public void setDocumentUrls(List<String> documentUrls) { this.documentUrls = documentUrls == null ? null : new ArrayList<>(documentUrls); }
}
