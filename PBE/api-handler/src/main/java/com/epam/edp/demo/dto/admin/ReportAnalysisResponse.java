package com.epam.edp.demo.dto.admin;

import java.util.List;

public class ReportAnalysisResponse {

    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_ERROR = "ERROR";

    private String summary;
    private List<String> keyTrends;
    private List<String> anomalies;
    private List<String> actionableInsights;
    private String analysisStatus;
    private String errorMessage;

    public static ReportAnalysisResponse success(
            String summary,
            List<String> keyTrends,
            List<String> anomalies,
            List<String> actionableInsights) {
        ReportAnalysisResponse response = new ReportAnalysisResponse();
        response.summary = summary;
        response.keyTrends = keyTrends;
        response.anomalies = anomalies;
        response.actionableInsights = actionableInsights;
        response.analysisStatus = STATUS_SUCCESS;
        return response;
    }

    public static ReportAnalysisResponse error(String errorMessage) {
        ReportAnalysisResponse response = new ReportAnalysisResponse();
        response.analysisStatus = STATUS_ERROR;
        response.errorMessage = errorMessage;
        return response;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<String> getKeyTrends() {
        return keyTrends;
    }

    public void setKeyTrends(List<String> keyTrends) {
        this.keyTrends = keyTrends;
    }

    public List<String> getAnomalies() {
        return anomalies;
    }

    public void setAnomalies(List<String> anomalies) {
        this.anomalies = anomalies;
    }

    public List<String> getActionableInsights() {
        return actionableInsights;
    }

    public void setActionableInsights(List<String> actionableInsights) {
        this.actionableInsights = actionableInsights;
    }

    public String getAnalysisStatus() {
        return analysisStatus;
    }

    public void setAnalysisStatus(String analysisStatus) {
        this.analysisStatus = analysisStatus;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
