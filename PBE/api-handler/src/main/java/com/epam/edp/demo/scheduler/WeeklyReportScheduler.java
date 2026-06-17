package com.epam.edp.demo.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.epam.edp.demo.service.ReportService;

@Component
public class WeeklyReportScheduler {

    private static final Logger log = LoggerFactory.getLogger(WeeklyReportScheduler.class);

    private final ReportService reportService;

    public WeeklyReportScheduler(ReportService reportService) {
        this.reportService = reportService;
    }

    // Every Monday at 08:00 UTC
    @Scheduled(cron = "${app.report.cron:0 0 8 * * MON}", zone = "UTC")
    public void triggerWeeklyReport() {
        log.info("Weekly report generation triggered");
        reportService.generateAndSendWeeklyReport();
    }
}
