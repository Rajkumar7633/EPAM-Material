package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.admin.ReportAnalysisRequest;
import com.epam.edp.demo.dto.admin.ReportAnalysisResponse;

import java.util.Map;

public interface AIReportAnalysisService {

    ReportAnalysisResponse analyzeReport(ReportAnalysisRequest request, Map<String, Object> reportData);
}
