package com.epam.edp.demo.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.epam.edp.demo.config.ReportProperties;
import com.epam.edp.demo.domain.Role;
import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.entity.TourBookingStatEntity;
import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.repository.TourBookingStatRepository;
import com.epam.edp.demo.repository.TourRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.EmailService;
import com.epam.edp.demo.service.ReportService;

@Service
public class ReportServiceImpl implements ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportServiceImpl.class);
    private static final long REVENUE_PER_PERSON = 1_000L;
    private static final DateTimeFormatter REPORT_DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final TourBookingStatRepository statRepository;
    private final TourRepository tourRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final ReportProperties reportProperties;

    public ReportServiceImpl(
            TourBookingStatRepository statRepository,
            TourRepository tourRepository,
            UserRepository userRepository,
            EmailService emailService,
            ReportProperties reportProperties) {
        this.statRepository = statRepository;
        this.tourRepository = tourRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.reportProperties = reportProperties;
    }

    @Override
    @Async
    public void generateAndSendWeeklyReport() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate weekStart = today.minusDays(7);
        LocalDate prevWeekStart = today.minusDays(14);

        Instant currentStart = weekStart.atStartOfDay(ZoneOffset.UTC).toInstant();
        // Use end-of-today so stats captured any time today are included in the report
        Instant currentEnd = today.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant prevStart = prevWeekStart.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant prevEnd = currentStart;

        List<TourBookingStatEntity> currentStats = statRepository.findByCapturedAtBetween(currentStart, currentEnd);
        List<TourBookingStatEntity> prevStats = statRepository.findByCapturedAtBetween(prevStart, prevEnd);

        log.info("Generating weekly report: current={} stats, prev={} stats", currentStats.size(), prevStats.size());

        try (Workbook workbook = new XSSFWorkbook()) {
            buildAgentPerformanceSheet(workbook, currentStats, prevStats, weekStart, today);
            buildSalesStatisticsSheet(workbook, currentStats, prevStats, weekStart, today);

            byte[] excelBytes = toBytes(workbook);
            String fileName = "weekly_report_" + today.format(DateTimeFormatter.ISO_LOCAL_DATE) + ".xlsx";
            String subject = "Weekly Travel Agency Report - " + weekStart.format(REPORT_DATE_FMT)
                    + " to " + today.minusDays(1).format(REPORT_DATE_FMT);
            String body = "Please find attached the weekly performance report for the period "
                    + weekStart.format(REPORT_DATE_FMT) + " – " + today.minusDays(1).format(REPORT_DATE_FMT) + ".";

            sendToAdmins(subject, body, excelBytes, fileName);
        } catch (IOException e) {
            log.error("Failed to generate weekly report: {}", e.getMessage(), e);
        }
    }

    // --- Agent Performance Sheet ---

    private void buildAgentPerformanceSheet(
            Workbook wb,
            List<TourBookingStatEntity> current,
            List<TourBookingStatEntity> prev,
            LocalDate weekStart,
            LocalDate weekEnd) {

        Sheet sheet = wb.createSheet("Agent Performance");

        String[] headers = {
            "Name", "Email",
            "Week Start", "Week End",
            "Total Bookings", "Change %",
            "Avg Rating", "Distinct Tours", "Change %",
            "Revenue ($)", "Change %"
        };
        writeHeaderRow(wb, sheet, headers);

        Map<String, List<TourBookingStatEntity>> byAgent = current.stream()
                .filter(s -> s.getTravelAgentId() != null)
                .collect(Collectors.groupingBy(TourBookingStatEntity::getTravelAgentId));

        Map<String, List<TourBookingStatEntity>> prevByAgent = prev.stream()
                .filter(s -> s.getTravelAgentId() != null)
                .collect(Collectors.groupingBy(TourBookingStatEntity::getTravelAgentId));

        int rowNum = 1;
        for (Map.Entry<String, List<TourBookingStatEntity>> entry : byAgent.entrySet()) {
            String agentId = entry.getKey();
            List<TourBookingStatEntity> agentStats = entry.getValue();
            List<TourBookingStatEntity> prevAgentStats = prevByAgent.getOrDefault(agentId, List.of());

            User agent = userRepository.findById(agentId).orElse(null);
            String name = agent != null ? agent.fullName() : agentId;
            String email = agent != null ? agent.getEmail() : "";

            long bookings = agentStats.size();
            long prevBookings = prevAgentStats.size();

            Set<String> distinctTours = agentStats.stream()
                    .map(TourBookingStatEntity::getTourId)
                    .collect(Collectors.toSet());
            Set<String> prevDistinctTours = prevAgentStats.stream()
                    .map(TourBookingStatEntity::getTourId)
                    .collect(Collectors.toSet());

            long revenue = agentStats.stream()
                    .mapToLong(s -> (long)(s.getAdultCount() + s.getChildrenCount()) * REVENUE_PER_PERSON)
                    .sum();
            long prevRevenue = prevAgentStats.stream()
                    .mapToLong(s -> (long)(s.getAdultCount() + s.getChildrenCount()) * REVENUE_PER_PERSON)
                    .sum();

            double avgRating = computeAvgRatingForAgent(agentStats);

            Row row = sheet.createRow(rowNum);
            rowNum++;
            int col = 0;
            row.createCell(col).setCellValue(name);             col++;
            row.createCell(col).setCellValue(email);            col++;
            row.createCell(col).setCellValue(weekStart.format(REPORT_DATE_FMT)); col++;
            row.createCell(col).setCellValue(weekEnd.minusDays(1).format(REPORT_DATE_FMT)); col++;
            row.createCell(col).setCellValue(bookings);         col++;
            row.createCell(col).setCellValue(formatChange(bookings, prevBookings)); col++;
            row.createCell(col).setCellValue(String.format("%.1f", avgRating)); col++;
            row.createCell(col).setCellValue(distinctTours.size()); col++;
            row.createCell(col).setCellValue(formatChange(distinctTours.size(), prevDistinctTours.size())); col++;
            row.createCell(col).setCellValue(revenue);          col++;
            row.createCell(col).setCellValue(formatChange(revenue, prevRevenue));
        }

        autoSizeColumns(sheet, headers.length);
    }

    // --- Sales Statistics Sheet ---

    private void buildSalesStatisticsSheet(
            Workbook wb,
            List<TourBookingStatEntity> current,
            List<TourBookingStatEntity> prev,
            LocalDate weekStart,
            LocalDate weekEnd) {

        Sheet sheet = wb.createSheet("Sales Statistics");

        String[] headers = {
            "Tour Name", "Destination", "Location",
            "Week Start", "Week End",
            "Total Bookings", "Change %",
            "Avg Rating", "Distinct Agents", "Change %",
            "Revenue ($)", "Change %"
        };
        writeHeaderRow(wb, sheet, headers);

        Map<String, List<TourBookingStatEntity>> byTour = current.stream()
                .filter(s -> s.getTourId() != null)
                .collect(Collectors.groupingBy(TourBookingStatEntity::getTourId));

        Map<String, List<TourBookingStatEntity>> prevByTour = prev.stream()
                .filter(s -> s.getTourId() != null)
                .collect(Collectors.groupingBy(TourBookingStatEntity::getTourId));

        int rowNum = 1;
        for (Map.Entry<String, List<TourBookingStatEntity>> entry : byTour.entrySet()) {
            String tourId = entry.getKey();
            List<TourBookingStatEntity> tourStats = entry.getValue();
            List<TourBookingStatEntity> prevTourStats = prevByTour.getOrDefault(tourId, List.of());

            TourEntity tour = tourRepository.findById(tourId).orElse(null);
            String tourName = tour != null ? tour.getName() : tourId;
            String destination = tour != null ? tour.getDestination() : "";
            String location = resolveLocation(tour);
            double rating = tour != null ? tour.getRating() : 0.0;

            long bookings = tourStats.size();
            long prevBookings = prevTourStats.size();

            Set<String> distinctAgents = tourStats.stream()
                    .map(TourBookingStatEntity::getTravelAgentId)
                    .collect(Collectors.toSet());
            Set<String> prevDistinctAgents = prevTourStats.stream()
                    .map(TourBookingStatEntity::getTravelAgentId)
                    .collect(Collectors.toSet());

            long revenue = tourStats.stream()
                    .mapToLong(s -> (long)(s.getAdultCount() + s.getChildrenCount()) * REVENUE_PER_PERSON)
                    .sum();
            long prevRevenue = prevTourStats.stream()
                    .mapToLong(s -> (long)(s.getAdultCount() + s.getChildrenCount()) * REVENUE_PER_PERSON)
                    .sum();

            Row row = sheet.createRow(rowNum);
            rowNum++;
            int col = 0;
            row.createCell(col).setCellValue(tourName);    col++;
            row.createCell(col).setCellValue(destination); col++;
            row.createCell(col).setCellValue(location);    col++;
            row.createCell(col).setCellValue(weekStart.format(REPORT_DATE_FMT)); col++;
            row.createCell(col).setCellValue(weekEnd.minusDays(1).format(REPORT_DATE_FMT)); col++;
            row.createCell(col).setCellValue(bookings);    col++;
            row.createCell(col).setCellValue(formatChange(bookings, prevBookings)); col++;
            row.createCell(col).setCellValue(String.format("%.1f", rating)); col++;
            row.createCell(col).setCellValue(distinctAgents.size()); col++;
            row.createCell(col).setCellValue(formatChange(distinctAgents.size(), prevDistinctAgents.size())); col++;
            row.createCell(col).setCellValue(revenue);     col++;
            row.createCell(col).setCellValue(formatChange(revenue, prevRevenue));
        }

        autoSizeColumns(sheet, headers.length);
    }

    // --- Helpers ---

    private double computeAvgRatingForAgent(List<TourBookingStatEntity> stats) {
        List<String> tourIds = stats.stream()
                .map(TourBookingStatEntity::getTourId)
                .distinct()
                .toList();

        return tourIds.stream()
                .map(id -> tourRepository.findById(id).orElse(null))
                .filter(t -> t != null)
                .mapToDouble(TourEntity::getRating)
                .average()
                .orElse(0.0);
    }

    private String resolveLocation(TourEntity tour) {
        if (tour == null) return "";
        if (tour.getAccommodation() != null && !tour.getAccommodation().isBlank()) {
            return tour.getAccommodation();
        }
        if (tour.getHotelName() != null && !tour.getHotelName().isBlank()) {
            return tour.getHotelName();
        }
        return tour.getDestination() != null ? tour.getDestination() : "";
    }

    private String formatChange(long current, long previous) {
        if (previous == 0) {
            return current > 0 ? "N/A" : "0%";
        }
        long pct = Math.round(((double)(current - previous) / previous) * 100);
        return (pct >= 0 ? "+" : "") + pct + "%";
    }

    private void writeHeaderRow(Workbook wb, Sheet sheet, String[] headers) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(style);
        }
    }

    private void autoSizeColumns(Sheet sheet, int count) {
        for (int i = 0; i < count; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private byte[] toBytes(Workbook wb) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        wb.write(out);
        return out.toByteArray();
    }

    private void sendToAdmins(String subject, String body, byte[] bytes, String fileName) {
        String recipientEmail = reportProperties.getRecipientEmail();

        if (recipientEmail != null && !recipientEmail.isBlank()) {
            emailService.sendReportEmail(recipientEmail, subject, body, bytes, fileName);
            return;
        }

        List<User> admins = userRepository.findByRole(Role.ADMIN);
        if (admins.isEmpty()) {
            log.warn("No admin users found and no recipient email configured — report not sent");
            return;
        }
        for (User admin : admins) {
            emailService.sendReportEmail(admin.getEmail(), subject, body, bytes, fileName);
        }
    }
}
