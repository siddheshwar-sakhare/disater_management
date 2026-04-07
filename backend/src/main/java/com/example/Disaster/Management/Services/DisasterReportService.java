package com.example.Disaster.Management.Services;

import com.example.Disaster.Management.Repositories.DisasterReportRepository;
import com.example.Disaster.Management.Tables.DisasterReport;
import com.example.Disaster.Management.Tables.DisasterReport.DisasterCategory;
import com.example.Disaster.Management.Tables.DisasterReport.Priority;
import com.example.Disaster.Management.Tables.DisasterReport.ReportStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DisasterReportService {

    @Autowired
    private DisasterReportRepository disasterReportRepository;

    // Basic CRUD Operations
    public List<DisasterReport> getAllDisasterReports() {
        return disasterReportRepository.findAll(Sort.by(Sort.Direction.DESC, "reportedAt"));
    }

    public Page<DisasterReport> getAllDisasterReports(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return disasterReportRepository.findAll(pageable);
    }

    public Optional<DisasterReport> getDisasterReportById(Long id) {
        return disasterReportRepository.findById(id);
    }

    public Optional<DisasterReport> getDisasterReportByReportId(String reportId) {
        return disasterReportRepository.findByReportId(reportId);
    }

    public DisasterReport createDisasterReport(DisasterReport disasterReport) {
        // Set default values if not provided
        if (disasterReport.getReportedAt() == null) {
            disasterReport.setReportedAt(LocalDateTime.now());
        }
        if (disasterReport.getStatus() == null) {
            disasterReport.setStatus(ReportStatus.PENDING);
        }
        if (disasterReport.getCreatedAt() == null) {
            disasterReport.setCreatedAt(LocalDateTime.now());
        }

        return disasterReportRepository.save(disasterReport);
    }

    public DisasterReport updateDisasterReport(Long id, DisasterReport disasterReportDetails) {
        return disasterReportRepository.findById(id)
                .map(existingReport -> {
                    updateReportFields(existingReport, disasterReportDetails);
                    existingReport.setUpdatedAt(LocalDateTime.now());
                    return disasterReportRepository.save(existingReport);
                })
                .orElseThrow(() -> new RuntimeException("Disaster report not found with id: " + id));
    }

    public DisasterReport updateReportStatus(Long id, ReportStatus newStatus) {
        return disasterReportRepository.findById(id)
                .map(report -> {
                    report.setStatus(newStatus);
                    report.setUpdatedAt(LocalDateTime.now());
                    return disasterReportRepository.save(report);
                })
                .orElseThrow(() -> new RuntimeException("Disaster report not found with id: " + id));
    }

    public DisasterReport updateReportPriority(Long id, Priority newPriority) {
        return disasterReportRepository.findById(id)
                .map(report -> {
                    report.setPriority(newPriority);
                    report.setUpdatedAt(LocalDateTime.now());
                    return disasterReportRepository.save(report);
                })
                .orElseThrow(() -> new RuntimeException("Disaster report not found with id: " + id));
    }

    public boolean deleteDisasterReport(Long id) {
        if (disasterReportRepository.existsById(id)) {
            disasterReportRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public void deleteDisasterReportByReportId(String reportId) {
        disasterReportRepository.findByReportId(reportId)
                .ifPresentOrElse(
                        report -> disasterReportRepository.delete(report),
                        () -> { throw new RuntimeException("Disaster report not found with reportId: " + reportId); }
                );
    }

    // Search and Filter Operations
    public List<DisasterReport> searchReports(String searchTerm) {
        return disasterReportRepository.findByIncidentTitleContainingIgnoreCaseOrLocationContainingIgnoreCaseOrReportIdContainingIgnoreCase(
                searchTerm, searchTerm, searchTerm,
                Sort.by(Sort.Direction.DESC, "reportedAt"));
    }

    public Page<DisasterReport> searchReports(String searchTerm, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "reportedAt"));
        return disasterReportRepository.findByIncidentTitleContainingIgnoreCaseOrLocationContainingIgnoreCaseOrReportIdContainingIgnoreCase(
                searchTerm, searchTerm, searchTerm, pageable);
    }

    public List<DisasterReport> getReportsByCategory(DisasterCategory category) {
        return disasterReportRepository.findByCategoryOrderByReportedAtDesc(category);
    }

    public List<DisasterReport> getReportsByPriority(Priority priority) {
        return disasterReportRepository.findByPriorityOrderByReportedAtDesc(priority);
    }

    public List<DisasterReport> getReportsByStatus(ReportStatus status) {
        return disasterReportRepository.findByStatusOrderByReportedAtDesc(status);
    }

    public List<DisasterReport> getReportsByReporter(String reporterName) {
        return disasterReportRepository.findByReporterNameContainingIgnoreCaseOrderByReportedAtDesc(reporterName);
    }

    // Advanced Filtering
    public List<DisasterReport> getFilteredReports(DisasterCategory category, Priority priority,
                                                   ReportStatus status, String searchTerm) {
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            return disasterReportRepository.findFilteredReportsWithSearch(category, priority, status, searchTerm);
        } else {
            return disasterReportRepository.findFilteredReports(category, priority, status);
        }
    }

    public Page<DisasterReport> getFilteredReports(DisasterCategory category, Priority priority,
                                                   ReportStatus status, String searchTerm,
                                                   int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            return disasterReportRepository.findFilteredReportsWithSearch(category, priority, status, searchTerm, pageable);
        } else {
            return disasterReportRepository.findFilteredReports(category, priority, status, pageable);
        }
    }

    // Date Range Queries
    public List<DisasterReport> getReportsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return disasterReportRepository.findByReportedAtBetweenOrderByReportedAtDesc(startDate, endDate);
    }

    public List<DisasterReport> getIncidentsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return disasterReportRepository.findByIncidentDateTimeBetweenOrderByIncidentDateTimeDesc(startDate, endDate);
    }

    // Statistics and Analytics
    public long getTotalReportsCount() {
        return disasterReportRepository.count();
    }

    public long getReportsCountByStatus(ReportStatus status) {
        return disasterReportRepository.countByStatus(status);
    }

    public long getReportsCountByPriority(Priority priority) {
        return disasterReportRepository.countByPriority(priority);
    }

    public long getReportsCountByCategory(DisasterCategory category) {
        return disasterReportRepository.countByCategory(category);
    }

    public List<DisasterReport> getCriticalReports() {
        return disasterReportRepository.findByPriorityOrderByReportedAtDesc(Priority.CRITICAL);
    }

    public List<DisasterReport> getPendingReports() {
        return disasterReportRepository.findByStatusOrderByReportedAtDesc(ReportStatus.PENDING);
    }

    public List<DisasterReport> getRecentReports(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "reportedAt"));
        return disasterReportRepository.findAll(pageable).getContent();
    }

    // Location-based queries (if latitude/longitude are provided)
    public List<DisasterReport> getReportsNearLocation(double latitude, double longitude, double radiusKm) {
        // This would require a custom query with spatial functions
        // For now, returning all reports (implement spatial queries based on your database)
        return disasterReportRepository.findReportsNearLocation(latitude, longitude, radiusKm);
    }

    // Bulk Operations
    public List<DisasterReport> updateMultipleReportsStatus(List<Long> ids, ReportStatus newStatus) {
        List<DisasterReport> reports = disasterReportRepository.findAllById(ids);
        reports.forEach(report -> {
            report.setStatus(newStatus);
            report.setUpdatedAt(LocalDateTime.now());
        });
        return disasterReportRepository.saveAll(reports);
    }

    public void deleteMultipleReports(List<Long> ids) {
        disasterReportRepository.deleteAllById(ids);
    }

    // Export Operations
    public List<DisasterReport> getReportsForExport(LocalDateTime startDate, LocalDateTime endDate,
                                                    DisasterCategory category, ReportStatus status) {
        if (startDate != null && endDate != null) {
            if (category != null && status != null) {
                return disasterReportRepository.findByCategoryAndStatusAndReportedAtBetween(
                        category, status, startDate, endDate,
                        Sort.by(Sort.Direction.DESC, "reportedAt"));
            } else if (category != null) {
                return disasterReportRepository.findByCategoryAndReportedAtBetween(
                        category, startDate, endDate,
                        Sort.by(Sort.Direction.DESC, "reportedAt"));
            } else if (status != null) {
                return disasterReportRepository.findByStatusAndReportedAtBetween(
                        status, startDate, endDate,
                        Sort.by(Sort.Direction.DESC, "reportedAt"));
            } else {
                return getReportsByDateRange(startDate, endDate);
            }
        }
        return getAllDisasterReports();
    }

    // Helper method to update report fields
    private void updateReportFields(DisasterReport existingReport, DisasterReport newDetails) {
        if (newDetails.getIncidentTitle() != null) {
            existingReport.setIncidentTitle(newDetails.getIncidentTitle());
        }
        if (newDetails.getCategory() != null) {
            existingReport.setCategory(newDetails.getCategory());
        }
        if (newDetails.getPriority() != null) {
            existingReport.setPriority(newDetails.getPriority());
        }
        if (newDetails.getStatus() != null) {
            existingReport.setStatus(newDetails.getStatus());
        }
        if (newDetails.getDescription() != null) {
            existingReport.setDescription(newDetails.getDescription());
        }
        if (newDetails.getLocation() != null) {
            existingReport.setLocation(newDetails.getLocation());
        }
        if (newDetails.getLatitude() != null) {
            existingReport.setLatitude(newDetails.getLatitude());
        }
        if (newDetails.getLongitude() != null) {
            existingReport.setLongitude(newDetails.getLongitude());
        }
        if (newDetails.getIncidentDateTime() != null) {
            existingReport.setIncidentDateTime(newDetails.getIncidentDateTime());
        }
        if (newDetails.getReporterName() != null) {
            existingReport.setReporterName(newDetails.getReporterName());
        }
        if (newDetails.getReporterContact() != null) {
            existingReport.setReporterContact(newDetails.getReporterContact());
        }
        if (newDetails.getReporterEmail() != null) {
            existingReport.setReporterEmail(newDetails.getReporterEmail());
        }
        if (newDetails.getImagePaths() != null) {
            existingReport.setImagePaths(newDetails.getImagePaths());
        }
    }

    // Validation helper
    public boolean isValidReportId(String reportId) {
        return reportId != null && reportId.matches("RPT-\\d{4}-\\d{6}");
    }

    // Business logic methods
    public boolean canDeleteReport(Long id) {
        return disasterReportRepository.findById(id)
                .map(report -> report.getStatus() != ReportStatus.INVESTIGATING)
                .orElse(false);
    }

    public boolean isPriorityEscalationRequired(DisasterReport report) {
        // Example business logic: escalate if pending for more than 24 hours and critical/high priority
        if (report.getStatus() == ReportStatus.PENDING &&
                (report.getPriority() == Priority.CRITICAL || report.getPriority() == Priority.HIGH)) {
            return report.getReportedAt().isBefore(LocalDateTime.now().minusHours(24));
        }
        return false;
    }
}