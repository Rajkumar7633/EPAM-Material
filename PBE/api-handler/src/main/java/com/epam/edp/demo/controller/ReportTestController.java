package com.epam.edp.demo.controller;

import com.epam.edp.demo.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Temporary test endpoint — remove before production
@RestController
@RequestMapping("/internal")
public class ReportTestController {

    private final ReportService reportService;

    public ReportTestController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/trigger-report")
    public ResponseEntity<String> trigger() {
        reportService.generateAndSendWeeklyReport();
        return ResponseEntity.ok("Report generation triggered");
    }
}

