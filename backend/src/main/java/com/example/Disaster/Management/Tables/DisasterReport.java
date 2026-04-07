package com.example.Disaster.Management.Tables;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "disaster_reports")
public class DisasterReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Basic Incident Information
    @Column(name = "incident_title", nullable = false, length = 255)
    private String incidentTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private DisasterCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReportStatus status;

    @Column(name = "description", columnDefinition = "TEXT", nullable = false)
    private String description;

    // Location Information
    @Column(name = "location", nullable = false, length = 500)
    private String location;

    @Column(name = "latitude", precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 11, scale = 8)
    private BigDecimal longitude;

    // Time Information
    @Column(name = "incident_date_time", nullable = false)
    private LocalDateTime incidentDateTime;

    @Column(name = "reported_at", nullable = false)
    private LocalDateTime reportedAt;

    // Reporter Information
    @Column(name = "reporter_name", nullable = false, length = 100)
    private String reporterName;

    @Column(name = "reporter_contact", nullable = false, length = 20)
    private String reporterContact;

    @Column(name = "reporter_email", length = 100)
    private String reporterEmail;

    // System Information
    @Column(name = "report_id", unique = true, nullable = false, length = 50)
    private String reportId;

    // Image paths (stored as comma-separated values or JSON)
    @Column(name = "image_paths", columnDefinition = "TEXT")
    private String imagePaths;

    // Additional fields for tracking
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Enums
    public enum DisasterCategory {
        NATURAL_DISASTER,
        FLOOD,
        FIRE_EMERGENCY,
        MEDICAL_EMERGENCY,
        INFRASTRUCTURE_FAILURE,
        SECURITY_THREAT,
        ENVIRONMENTAL_HAZARD,
        TRANSPORTATION_ACCIDENT,
        OTHER
    }

    public enum Priority {
        CRITICAL,
        HIGH,
        MEDIUM,
        LOW
    }

    public enum ReportStatus {
        PENDING,
        INVESTIGATING,
        RESOLVED,
        CLOSED
    }

    // Constructors
    public DisasterReport() {
        this.reportedAt = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
        this.status = ReportStatus.PENDING;
    }

    public DisasterReport(String incidentTitle, DisasterCategory category, Priority priority,
                          String description, String location, LocalDateTime incidentDateTime,
                          String reporterName, String reporterContact) {
        this();
        this.incidentTitle = incidentTitle;
        this.category = category;
        this.priority = priority;
        this.description = description;
        this.location = location;
        this.incidentDateTime = incidentDateTime;
        this.reporterName = reporterName;
        this.reporterContact = reporterContact;
    }

    // JPA Lifecycle callbacks
    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.reportedAt == null) {
            this.reportedAt = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = ReportStatus.PENDING;
        }
        // Generate report ID if not set
        if (this.reportId == null) {
            this.reportId = generateReportId();
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Helper method to generate report ID
    private String generateReportId() {
        return "RPT-" + java.time.LocalDate.now().getYear() + "-" +
                String.format("%06d", this.id != null ? this.id : System.currentTimeMillis() % 1000000);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIncidentTitle() {
        return incidentTitle;
    }

    public void setIncidentTitle(String incidentTitle) {
        this.incidentTitle = incidentTitle;
    }

    public DisasterCategory getCategory() {
        return category;
    }

    public void setCategory(DisasterCategory category) {
        this.category = category;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public LocalDateTime getIncidentDateTime() {
        return incidentDateTime;
    }

    public void setIncidentDateTime(LocalDateTime incidentDateTime) {
        this.incidentDateTime = incidentDateTime;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public void setReportedAt(LocalDateTime reportedAt) {
        this.reportedAt = reportedAt;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getReporterContact() {
        return reporterContact;
    }

    public void setReporterContact(String reporterContact) {
        this.reporterContact = reporterContact;
    }

    public String getReporterEmail() {
        return reporterEmail;
    }

    public void setReporterEmail(String reporterEmail) {
        this.reporterEmail = reporterEmail;
    }

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    public String getImagePaths() {
        return imagePaths;
    }

    public void setImagePaths(String imagePaths) {
        this.imagePaths = imagePaths;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Utility methods
    public List<String> getImagePathsList() {
        if (imagePaths == null || imagePaths.trim().isEmpty()) {
            return List.of();
        }
        return List.of(imagePaths.split(","));
    }

    public void setImagePathsList(List<String> paths) {
        if (paths == null || paths.isEmpty()) {
            this.imagePaths = null;
        } else {
            this.imagePaths = String.join(",", paths);
        }
    }

    public String getCategoryDisplayName() {
        return switch (category) {
            case NATURAL_DISASTER -> "Natural Disaster";
            case FLOOD ->"FLOOD";
            case FIRE_EMERGENCY -> "Fire Emergency";
            case MEDICAL_EMERGENCY -> "Medical Emergency";
            case INFRASTRUCTURE_FAILURE -> "Infrastructure Failure";
            case SECURITY_THREAT -> "Security Threat";
            case ENVIRONMENTAL_HAZARD -> "Environmental Hazard";
            case TRANSPORTATION_ACCIDENT -> "Transportation Accident";
            case OTHER -> "Other";
        };
    }

    public String getPriorityDisplayName() {
        return switch (priority) {
            case CRITICAL -> "Critical";
            case HIGH -> "High";
            case MEDIUM -> "Medium";
            case LOW -> "Low";
        };
    }

    public String getStatusDisplayName() {
        return switch (status) {
            case PENDING -> "Pending Review";
            case INVESTIGATING -> "Under Investigation";
            case RESOLVED -> "Resolved";
            case CLOSED -> "Closed";
        };
    }

    // toString method
    @Override
    public String toString() {
        return "DisasterReport{" +
                "id=" + id +
                ", incidentTitle='" + incidentTitle + '\'' +
                ", category=" + category +
                ", priority=" + priority +
                ", status=" + status +
                ", location='" + location + '\'' +
                ", reporterName='" + reporterName + '\'' +
                ", reportId='" + reportId + '\'' +
                ", incidentDateTime=" + incidentDateTime +
                ", reportedAt=" + reportedAt +
                '}';
    }

    // equals and hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DisasterReport that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}