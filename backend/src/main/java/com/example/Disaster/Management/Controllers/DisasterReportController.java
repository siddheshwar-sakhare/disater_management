package com.example.Disaster.Management.Controllers;

import com.example.Disaster.Management.Repositories.EmailRepository;
import com.example.Disaster.Management.Services.DisasterReportService;
import com.example.Disaster.Management.Services.EmailService;
import com.example.Disaster.Management.Tables.DisasterReport;
import com.example.Disaster.Management.Tables.DisasterReport.DisasterCategory;
import com.example.Disaster.Management.Tables.DisasterReport.Priority;
import com.example.Disaster.Management.Tables.DisasterReport.ReportStatus;
import com.example.Disaster.Management.Tables.Emails;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/disaster-reports")
@CrossOrigin(origins = "http://localhost:5173", maxAge = 3600)
public class DisasterReportController {

    @Autowired
    private DisasterReportService disasterReportService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private EmailRepository emailRepository;

    // Basic CRUD Operations
    @GetMapping
    public ResponseEntity<List<DisasterReport>> getAllDisasterReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "reportedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        if (page > 0 || size != 10) {
            // Return paginated results
            Page<DisasterReport> reportsPage = disasterReportService.getAllDisasterReports(page, size, sortBy, sortDir);
            return ResponseEntity.ok()
                    .header("X-Total-Count", String.valueOf(reportsPage.getTotalElements()))
                    .header("X-Total-Pages", String.valueOf(reportsPage.getTotalPages()))
                    .body(reportsPage.getContent());
        } else {
            // Return all results
            List<DisasterReport> reports = disasterReportService.getAllDisasterReports();
            return new ResponseEntity<>(reports, HttpStatus.OK);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<DisasterReport> getDisasterReportById(@PathVariable Long id) {
        Optional<DisasterReport> report = disasterReportService.getDisasterReportById(id);
        return report.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/report-id/{reportId}")
    public ResponseEntity<DisasterReport> getDisasterReportByReportId(@PathVariable String reportId) {
        Optional<DisasterReport> report = disasterReportService.getDisasterReportByReportId(reportId);
        return report.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<DisasterReport> createDisasterReport(@RequestBody DisasterReport disasterReport) {
        try {

            // Create the disaster report in the database
            DisasterReport createdReport = disasterReportService.createDisasterReport(disasterReport);

            // Send email alerts for critical and high priority reports
            if (createdReport.getPriority() == Priority.CRITICAL || createdReport.getPriority() == Priority.HIGH) {
                sendEmailAlert(createdReport);
            }

            return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/with-images")
    public ResponseEntity<DisasterReport> createDisasterReportWithImages(
            @RequestParam("incidentTitle") String incidentTitle,
            @RequestParam("category") DisasterCategory category,
            @RequestParam("priority") Priority priority,
            @RequestParam("description") String description,
            @RequestParam("location") String location,
            @RequestParam("incidentDateTime") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime incidentDateTime,
            @RequestParam("reporterName") String reporterName,
            @RequestParam("reporterContact") String reporterContact,
            @RequestParam(value = "reporterEmail", required = false) String reporterEmail,
            @RequestParam(value = "latitude", required = false) BigDecimal latitude,
            @RequestParam(value = "longitude", required = false) BigDecimal longitude,
            @RequestParam(value = "images", required = false) List<MultipartFile> images) {

        try {
            DisasterReport disasterReport = new DisasterReport();
            disasterReport.setIncidentTitle(incidentTitle);
            disasterReport.setCategory(category);
            disasterReport.setPriority(priority);
            disasterReport.setDescription(description);
            disasterReport.setLocation(location);
            disasterReport.setIncidentDateTime(incidentDateTime);
            disasterReport.setReporterName(reporterName);
            disasterReport.setReporterContact(reporterContact);
            disasterReport.setReporterEmail(reporterEmail);
            disasterReport.setLatitude(latitude);
            disasterReport.setLongitude(longitude);

            // Handle image uploads (implement file storage logic)
            if (images != null && !images.isEmpty()) {
                List<String> imagePaths = handleImageUploads(images);
                disasterReport.setImagePathsList(imagePaths);
            }

            DisasterReport createdReport = disasterReportService.createDisasterReport(disasterReport);

            // Send email alerts for critical and high priority reports
            if (createdReport.getPriority() == Priority.CRITICAL || createdReport.getPriority() == Priority.HIGH) {
                sendEmailAlert(createdReport);
            }

            return new ResponseEntity<>(createdReport, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<DisasterReport> updateDisasterReport(@PathVariable Long id, @RequestBody DisasterReport disasterReportDetails) {
        try {
            DisasterReport updatedReport = disasterReportService.updateDisasterReport(id, disasterReportDetails);
            return new ResponseEntity<>(updatedReport, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<DisasterReport> updateReportStatus(@PathVariable Long id, @RequestParam ReportStatus status) {
        try {
            DisasterReport updatedReport = disasterReportService.updateReportStatus(id, status);
            return new ResponseEntity<>(updatedReport, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @PatchMapping("/{id}/priority")
    public ResponseEntity<DisasterReport> updateReportPriority(@PathVariable Long id, @RequestParam Priority priority) {
        try {
            DisasterReport updatedReport = disasterReportService.updateReportPriority(id, priority);
            return new ResponseEntity<>(updatedReport, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDisasterReport(@PathVariable Long id) {
        if (disasterReportService.canDeleteReport(id)) {
            boolean deleted = disasterReportService.deleteDisasterReport(id);
            if (deleted) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } else {
            return new ResponseEntity<>(HttpStatus.CONFLICT); // Cannot delete report under investigation
        }
    }

    // Search and Filter Operations
    @GetMapping("/search")
    public ResponseEntity<List<DisasterReport>> searchReports(
            @RequestParam String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        if (page > 0 || size != 10) {
            Page<DisasterReport> reportsPage = disasterReportService.searchReports(searchTerm, page, size);
            return ResponseEntity.ok()
                    .header("X-Total-Count", String.valueOf(reportsPage.getTotalElements()))
                    .header("X-Total-Pages", String.valueOf(reportsPage.getTotalPages()))
                    .body(reportsPage.getContent());
        } else {
            List<DisasterReport> reports = disasterReportService.searchReports(searchTerm);
            return new ResponseEntity<>(reports, HttpStatus.OK);
        }
    }

    @GetMapping("/filter")
    public ResponseEntity<List<DisasterReport>> getFilteredReports(
            @RequestParam(required = false) DisasterCategory category,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) ReportStatus status,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "reportedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        if (page > 0 || size != 10) {
            Page<DisasterReport> reportsPage = disasterReportService.getFilteredReports(
                    category, priority, status, searchTerm, page, size, sortBy, sortDir);
            return ResponseEntity.ok()
                    .header("X-Total-Count", String.valueOf(reportsPage.getTotalElements()))
                    .header("X-Total-Pages", String.valueOf(reportsPage.getTotalPages()))
                    .body(reportsPage.getContent());
        } else {
            List<DisasterReport> reports = disasterReportService.getFilteredReports(category, priority, status, searchTerm);
            return new ResponseEntity<>(reports, HttpStatus.OK);
        }
    }

    // Category-based Operations
    @GetMapping("/category/{category}")
    public ResponseEntity<List<DisasterReport>> getReportsByCategory(@PathVariable DisasterCategory category) {
        List<DisasterReport> reports = disasterReportService.getReportsByCategory(category);
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<DisasterReport>> getReportsByPriority(@PathVariable Priority priority) {
        List<DisasterReport> reports = disasterReportService.getReportsByPriority(priority);
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<DisasterReport>> getReportsByStatus(@PathVariable ReportStatus status) {
        List<DisasterReport> reports = disasterReportService.getReportsByStatus(status);
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    // Analytics and Statistics
    @GetMapping("/statistics/counts")
    public ResponseEntity<Map<String, Object>> getReportStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalReports", disasterReportService.getTotalReportsCount());
        statistics.put("pendingReports", disasterReportService.getReportsCountByStatus(ReportStatus.PENDING));
        statistics.put("investigatingReports", disasterReportService.getReportsCountByStatus(ReportStatus.INVESTIGATING));
        statistics.put("resolvedReports", disasterReportService.getReportsCountByStatus(ReportStatus.RESOLVED));
        statistics.put("criticalReports", disasterReportService.getReportsCountByPriority(Priority.CRITICAL));
        statistics.put("highPriorityReports", disasterReportService.getReportsCountByPriority(Priority.HIGH));

        return new ResponseEntity<>(statistics, HttpStatus.OK);
    }

    @GetMapping("/critical")
    public ResponseEntity<List<DisasterReport>> getCriticalReports() {
        List<DisasterReport> reports = disasterReportService.getCriticalReports();
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<DisasterReport>> getPendingReports() {
        List<DisasterReport> reports = disasterReportService.getPendingReports();
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<DisasterReport>> getRecentReports(@RequestParam(defaultValue = "10") int limit) {
        List<DisasterReport> reports = disasterReportService.getRecentReports(limit);
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    // Date Range Operations
    @GetMapping("/date-range")
    public ResponseEntity<List<DisasterReport>> getReportsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<DisasterReport> reports = disasterReportService.getReportsByDateRange(startDate, endDate);
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    @GetMapping("/incident-date-range")
    public ResponseEntity<List<DisasterReport>> getIncidentsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<DisasterReport> reports = disasterReportService.getIncidentsByDateRange(startDate, endDate);
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    // Location-based Operations
    @GetMapping("/near")
    public ResponseEntity<List<DisasterReport>> getReportsNearLocation(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "10.0") double radiusKm) {
        List<DisasterReport> reports = disasterReportService.getReportsNearLocation(latitude, longitude, radiusKm);
        return new ResponseEntity<>(reports, HttpStatus.OK);
    }

    // Bulk Operations
    @PatchMapping("/bulk/status")
    public ResponseEntity<List<DisasterReport>> updateMultipleReportsStatus(
            @RequestParam List<Long> ids,
            @RequestParam ReportStatus status) {
        List<DisasterReport> updatedReports = disasterReportService.updateMultipleReportsStatus(ids, status);
        return new ResponseEntity<>(updatedReports, HttpStatus.OK);
    }

    @DeleteMapping("/bulk")
    public ResponseEntity<Void> deleteMultipleReports(@RequestParam List<Long> ids) {
        disasterReportService.deleteMultipleReports(ids);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // Export Operations
    @GetMapping("/export")
    public ResponseEntity<List<DisasterReport>> getReportsForExport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) DisasterCategory category,
            @RequestParam(required = false) ReportStatus status) {
        List<DisasterReport> reports = disasterReportService.getReportsForExport(startDate, endDate, category, status);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=disaster_reports.json")
                .body(reports);
    }

    // Helper Methods
    private void sendEmailAlert(DisasterReport report) {
        try {
            // Get all emails from the repository
            List<Emails> emailList = emailRepository.findAll();

            // Filter out invalid email addresses
            List<String> validEmailAddresses = emailList.stream()
                    .map(Emails::getMail)
                    .filter(this::isValidEmail)
                    .collect(Collectors.toList());

            // Log any invalid email addresses
            emailList.stream()
                    .map(Emails::getMail)
                    .filter(email -> !isValidEmail(email))
                    .forEach(email -> System.out.println("Invalid email address: " + email));

            if (!validEmailAddresses.isEmpty()) {
                // Send email alert to valid email addresses
                emailService.sendAlertEmail(validEmailAddresses,
                        report.getDescription(),
                        report.getIncidentTitle(), // Updated to use incidentTitle instead of name
                        report.getLatitude(),
                        report.getLongitude());
            }
        } catch (Exception e) {
            System.err.println("Failed to send email alert: " + e.getMessage());
        }
    }

    private boolean isValidEmail(String email) {
        try {
            InternetAddress internetAddress = new InternetAddress(email);
            internetAddress.validate();
            return true;
        } catch (AddressException ex) {
            return false;
        }
    }

    private List<String> handleImageUploads(List<MultipartFile> images) {
        List<String> imagePaths = new ArrayList<>();
        // Implement your file storage logic here
        // This could be saving to local filesystem, AWS S3, etc.

        for (MultipartFile image : images) {
            try {
                // Example: Save to local directory
                String filename = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
                String imagePath = "/uploads/disaster-reports/" + filename;

                // Save file logic goes here
                // Files.copy(image.getInputStream(), Paths.get(uploadDir + filename), StandardCopyOption.REPLACE_EXISTING);

                imagePaths.add(imagePath);
            } catch (Exception e) {
                System.err.println("Failed to upload image: " + e.getMessage());
            }
        }

        return imagePaths;
    }

    // Validation endpoint
    @GetMapping("/validate-report-id/{reportId}")
    public ResponseEntity<Map<String, Boolean>> validateReportId(@PathVariable String reportId) {
        boolean isValid = disasterReportService.isValidReportId(reportId);
        Map<String, Boolean> response = new HashMap<>();
        response.put("valid", isValid);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now().toString());
        return new ResponseEntity<>(health, HttpStatus.OK);
    }
}