package com.epam.edp.demo.controller;

import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.admin.ReportAnalysisRequest;
import com.epam.edp.demo.dto.admin.ReportAnalysisResponse;
import com.epam.edp.demo.entity.ReviewEntity;
import com.epam.edp.demo.entity.TourBookingStatEntity;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.repository.ReviewRepository;
import com.epam.edp.demo.repository.TourBookingStatRepository;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.AIReportAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Admin-only endpoint for generating dashboard report data (US: Automated Reports).
 */
@RestController
@RequestMapping("/admin/reports")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin – Reports", description = "Dashboard report data for Admin.")
public class AdminReportController {

    private static final long REVENUE_PER_PERSON = 1_000L;
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH);

    private final TourBookingStatRepository statRepository;
    private final UserRepository userRepository;
    private final TourRepository tourRepository;
    private final ReviewRepository reviewRepository;
    private final AIReportAnalysisService aiReportAnalysisService;

    public AdminReportController(TourBookingStatRepository statRepository,
                                  UserRepository userRepository,
                                  TourRepository tourRepository,
                                  ReviewRepository reviewRepository,
                                  AIReportAnalysisService aiReportAnalysisService) {
        this.statRepository = statRepository;
        this.userRepository = userRepository;
        this.tourRepository = tourRepository;
        this.reviewRepository = reviewRepository;
        this.aiReportAnalysisService = aiReportAnalysisService;
    }

    /**
     * GET /api/v1/admin/reports?type=AGENT|TOUR&amp;periodStart=YYYY-MM-DD&amp;periodEnd=YYYY-MM-DD&amp;location=
     */
    @Operation(summary = "Generate dashboard report data", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping
    public ResponseEntity<Map<String, Object>> getReport(
            @RequestParam(defaultValue = "AGENT") String type,
            @RequestParam(required = false) String periodStart,
            @RequestParam(required = false) String periodEnd,
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(buildReportPayload(type, periodStart, periodEnd, location));
    }

    /**
     * POST /api/v1/admin/reports/analyze
     * Sends the report data to the AI model for trend and anomaly analysis.
     */
    @Operation(summary = "Analyze report data using AI", security = @SecurityRequirement(name = "bearerAuth"))
    @PostMapping("/analyze")
    public ResponseEntity<ReportAnalysisResponse> analyzeReport(
            @RequestBody ReportAnalysisRequest request) {
        Map<String, Object> reportData = buildReportPayload(
                request.getReportType(),
                request.getPeriodStart(),
                request.getPeriodEnd(),
                request.getLocation());
        ReportAnalysisResponse response = aiReportAnalysisService.analyzeReport(request, reportData);
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> buildReportPayload(
            String type, String periodStart, String periodEnd, String location) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate start = periodStart != null && !periodStart.isBlank()
                ? LocalDate.parse(periodStart, ISO) : today.minusDays(7);
        LocalDate end = periodEnd != null && !periodEnd.isBlank()
                ? LocalDate.parse(periodEnd, ISO) : today.plusDays(1);

        long days = end.toEpochDay() - start.toEpochDay();
        LocalDate prevStart = start.minusDays(days);
        LocalDate prevEnd = start;

        Instant iStart = start.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant iEnd = end.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant iPrev = prevStart.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant iPrevEnd = prevEnd.atStartOfDay(ZoneOffset.UTC).toInstant();

        List<TourBookingStatEntity> current = statRepository.findByCapturedAtBetween(iStart, iEnd);
        List<TourBookingStatEntity> prev = statRepository.findByCapturedAtBetween(iPrev, iPrevEnd);

        String periodStartStr = start.format(DISPLAY);
        String periodEndStr = end.minusDays(1).format(DISPLAY);

        Map<String, Object> result = new HashMap<>();
        if ("TOUR".equalsIgnoreCase(type)) {
            result.put("tourRows", buildTourRows(current, prev, periodStartStr, periodEndStr, location));
            result.put("agentRows", List.of());
        } else {
            result.put("agentRows", buildAgentRows(current, prev, periodStartStr, periodEndStr));
            result.put("tourRows", List.of());
        }
        return result;
    }

    // ── Agent Performance ─────────────────────────────────────────────────────

    private List<Map<String, Object>> buildAgentRows(
            List<TourBookingStatEntity> current,
            List<TourBookingStatEntity> prev,
            String periodStart, String periodEnd) {

        Map<String, List<TourBookingStatEntity>> byCur = current.stream()
                .filter(s -> s.getTravelAgentId() != null)
                .collect(Collectors.groupingBy(TourBookingStatEntity::getTravelAgentId));

        Map<String, List<TourBookingStatEntity>> byPrev = prev.stream()
                .filter(s -> s.getTravelAgentId() != null)
                .collect(Collectors.groupingBy(TourBookingStatEntity::getTravelAgentId));

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map.Entry<String, List<TourBookingStatEntity>> e : byCur.entrySet()) {
            String agentId = e.getKey();
            List<TourBookingStatEntity> curStats  = e.getValue();
            List<TourBookingStatEntity> prevStats = byPrev.getOrDefault(agentId, List.of());

            User agent = userRepository.findById(agentId).orElse(null);
            String name  = agent != null ? agent.fullName() : "Agent (" + agentId.substring(0, 8) + "...)";
            String email = agent != null ? agent.getEmail() : "";

            long curSold  = curStats.size();
            long prevSold = prevStats.size();
            long curRev   = revenue(curStats);
            long prevRev  = revenue(prevStats);

            // Avg/min feedback from published reviews on tours handled by this agent
            List<String> tourIds = curStats.stream().map(TourBookingStatEntity::getTourId).distinct().toList();
            DoubleSummaryStatistics ratingStats = tourIds.stream()
                    .flatMap(tid -> reviewRepository.findByTourId(tid).stream())
                    .mapToDouble(ReviewEntity::getRate)
                    .summaryStatistics();

            double avgFeedback = ratingStats.getCount() > 0 ? Math.round(ratingStats.getAverage() * 10.0) / 10.0 : 0.0;
            int minFeedback    = ratingStats.getCount() > 0 ? (int) ratingStats.getMin() : 0;

            // Prev period avg for delta
            List<String> prevTourIds = prevStats.stream().map(TourBookingStatEntity::getTourId).distinct().toList();
            double prevAvg = prevTourIds.stream()
                    .flatMap(tid -> reviewRepository.findByTourId(tid).stream())
                    .mapToDouble(ReviewEntity::getRate).average().orElse(0.0);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("agentName",          name);
            row.put("agentEmail",         email);
            row.put("periodStart",        periodStart);
            row.put("periodEnd",          periodEnd);
            row.put("toursSold",          curSold);
            row.put("deltaToursPercent",  delta(curSold, prevSold));
            row.put("avgFeedbackRate",    avgFeedback);
            row.put("minFeedbackRate",    minFeedback);
            row.put("deltaAvgFeedback",   delta(Math.round(avgFeedback * 10), Math.round(prevAvg * 10)));
            row.put("revenueUsd",         curRev);
            row.put("deltaRevenue",       delta(curRev, prevRev));
            rows.add(row);
        }
        return rows;
    }

    // ── Sales Statistics ──────────────────────────────────────────────────────

    private List<Map<String, Object>> buildTourRows(
            List<TourBookingStatEntity> current,
            List<TourBookingStatEntity> prev,
            String periodStart, String periodEnd,
            String location) {

        Map<String, List<TourBookingStatEntity>> byCur = current.stream()
                .filter(s -> s.getTourId() != null)
                .collect(Collectors.groupingBy(TourBookingStatEntity::getTourId));

        Map<String, List<TourBookingStatEntity>> byPrev = prev.stream()
                .filter(s -> s.getTourId() != null)
                .collect(Collectors.groupingBy(TourBookingStatEntity::getTourId));

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map.Entry<String, List<TourBookingStatEntity>> e : byCur.entrySet()) {
            String tourId = e.getKey();
            TourEntity tour = tourRepository.findById(tourId).orElse(null);
            if (isExcludedByLocation(tour, location)) continue;
            rows.add(buildTourRowEntry(tourId, tour, e.getValue(),
                    byPrev.getOrDefault(tourId, List.of()), periodStart, periodEnd));
        }
        return rows;
    }

    private boolean isExcludedByLocation(TourEntity tour, String location) {
        if (location == null || location.isBlank()) return false;
        String dest = tour != null ? tour.getDestination() : "";
        return !dest.toLowerCase().contains(location.toLowerCase());
    }

    private Map<String, Object> buildTourRowEntry(
            String tourId, TourEntity tour,
            List<TourBookingStatEntity> curStats,
            List<TourBookingStatEntity> prevStats,
            String periodStart, String periodEnd) {

        String tourName = tour != null ? tour.getName() : tourId;
        String[] countryCity = splitDestination(tour != null ? tour.getDestination() : "");

        long curSold  = curStats.size();
        long prevSold = prevStats.size();
        long curRev   = revenue(curStats);
        long prevRev  = revenue(prevStats);

        double[] feedbackStats = calcFeedbackStats(tourId, tour);
        double avgFeedback = feedbackStats[0];
        int    minFeedback = (int) feedbackStats[1];
        double prevAvgFeedback = feedbackStats[2];

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("tourName",          tourName);
        row.put("country",           countryCity[1]);
        row.put("city",              countryCity[0]);
        row.put("periodStart",       periodStart);
        row.put("periodEnd",         periodEnd);
        row.put("toursSold",         curSold);
        row.put("deltaToursPercent", delta(curSold, prevSold));
        row.put("avgFeedbackRate",   avgFeedback);
        row.put("minFeedbackRate",   minFeedback);
        row.put("deltaAvgFeedback",  delta(Math.round(avgFeedback * 10), Math.round(prevAvgFeedback * 10)));
        row.put("revenueUsd",        curRev);
        row.put("deltaRevenue",      delta(curRev, prevRev));
        return row;
    }

    /** Returns [avgFeedback, minFeedback, prevAvgFeedback]. */
    private double[] calcFeedbackStats(String tourId, TourEntity tour) {
        List<ReviewEntity> tourReviews = reviewRepository.findByTourId(tourId);
        DoubleSummaryStatistics ratingStats = tourReviews.stream()
                .mapToDouble(ReviewEntity::getRate).summaryStatistics();
        double avg = ratingStats.getCount() > 0 ? Math.round(ratingStats.getAverage() * 10.0) / 10.0 : 0.0;
        int    min = ratingStats.getCount() > 0 ? (int) ratingStats.getMin() : 0;
        double prevAvg = tour != null ? tour.getRating() : avg;
        return new double[]{avg, min, prevAvg};
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private long revenue(List<TourBookingStatEntity> stats) {
        return stats.stream()
                .mapToLong(s -> (s.getAdultCount() + s.getChildrenCount()) * REVENUE_PER_PERSON)
                .sum();
    }

    private String delta(long current, long previous) {
        if (previous == 0) return current > 0 ? "N/A" : "0%";
        long pct = Math.round(((double)(current - previous) / previous) * 100);
        return (pct >= 0 ? "+" : "") + pct + "%";
    }

    /** "City, Country" → ["City", "Country"], handles "Region" → ["Region", ""] */
    private String[] splitDestination(String dest) {
        if (dest == null) return new String[]{"", ""};
        int idx = dest.lastIndexOf(", ");
        if (idx < 0) return new String[]{dest, ""};
        return new String[]{dest.substring(0, idx), dest.substring(idx + 2)};
    }
}


