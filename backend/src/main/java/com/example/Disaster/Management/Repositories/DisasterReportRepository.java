package com.example.Disaster.Management.Repositories;

import com.example.Disaster.Management.Tables.DisasterReport;
import com.example.Disaster.Management.Tables.DisasterReport.DisasterCategory;
import com.example.Disaster.Management.Tables.DisasterReport.Priority;
import com.example.Disaster.Management.Tables.DisasterReport.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DisasterReportRepository extends JpaRepository<DisasterReport, Long> {

    // Basic Finder Methods
    Optional<DisasterReport> findByReportId(String reportId);

    // Search Methods
    List<DisasterReport> findByIncidentTitleContainingIgnoreCaseOrLocationContainingIgnoreCaseOrReportIdContainingIgnoreCase(
            String title, String location, String reportId, Sort sort);

    Page<DisasterReport> findByIncidentTitleContainingIgnoreCaseOrLocationContainingIgnoreCaseOrReportIdContainingIgnoreCase(
            String title, String location, String reportId, Pageable pageable);

    // Category-based queries
    List<DisasterReport> findByCategoryOrderByReportedAtDesc(DisasterCategory category);

    List<DisasterReport> findByCategoryAndReportedAtBetween(DisasterCategory category,
                                                            LocalDateTime startDate,
                                                            LocalDateTime endDate,
                                                            Sort sort);

    // Priority-based queries
    List<DisasterReport> findByPriorityOrderByReportedAtDesc(Priority priority);

    List<DisasterReport> findByPriorityAndReportedAtBetween(Priority priority,
                                                            LocalDateTime startDate,
                                                            LocalDateTime endDate,
                                                            Sort sort);

    // Status-based queries
    List<DisasterReport> findByStatusOrderByReportedAtDesc(ReportStatus status);

    List<DisasterReport> findByStatusAndReportedAtBetween(ReportStatus status,
                                                          LocalDateTime startDate,
                                                          LocalDateTime endDate,
                                                          Sort sort);

    // Reporter-based queries
    List<DisasterReport> findByReporterNameContainingIgnoreCaseOrderByReportedAtDesc(String reporterName);

    List<DisasterReport> findByReporterContactOrderByReportedAtDesc(String reporterContact);

    // Date range queries
    List<DisasterReport> findByReportedAtBetweenOrderByReportedAtDesc(LocalDateTime startDate, LocalDateTime endDate);

    List<DisasterReport> findByIncidentDateTimeBetweenOrderByIncidentDateTimeDesc(LocalDateTime startDate, LocalDateTime endDate);

    // Combined category and status queries
    List<DisasterReport> findByCategoryAndStatusAndReportedAtBetween(DisasterCategory category,
                                                                     ReportStatus status,
                                                                     LocalDateTime startDate,
                                                                     LocalDateTime endDate,
                                                                     Sort sort);

    // Count queries for statistics
    long countByStatus(ReportStatus status);

    long countByPriority(Priority priority);

    long countByCategory(DisasterCategory category);

    long countByReportedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    long countByCategoryAndStatus(DisasterCategory category, ReportStatus status);

    // Custom complex queries using @Query annotation
    @Query("SELECT dr FROM DisasterReport dr WHERE " +
            "(:category IS NULL OR dr.category = :category) AND " +
            "(:priority IS NULL OR dr.priority = :priority) AND " +
            "(:status IS NULL OR dr.status = :status) " +
            "ORDER BY dr.reportedAt DESC")
    List<DisasterReport> findFilteredReports(@Param("category") DisasterCategory category,
                                             @Param("priority") Priority priority,
                                             @Param("status") ReportStatus status);

    @Query("SELECT dr FROM DisasterReport dr WHERE " +
            "(:category IS NULL OR dr.category = :category) AND " +
            "(:priority IS NULL OR dr.priority = :priority) AND " +
            "(:status IS NULL OR dr.status = :status) " +
            "ORDER BY dr.reportedAt DESC")
    Page<DisasterReport> findFilteredReports(@Param("category") DisasterCategory category,
                                             @Param("priority") Priority priority,
                                             @Param("status") ReportStatus status,
                                             Pageable pageable);

    @Query("SELECT dr FROM DisasterReport dr WHERE " +
            "(:category IS NULL OR dr.category = :category) AND " +
            "(:priority IS NULL OR dr.priority = :priority) AND " +
            "(:status IS NULL OR dr.status = :status) AND " +
            "(LOWER(dr.incidentTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(dr.location) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(dr.reportId) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
            "ORDER BY dr.reportedAt DESC")
    List<DisasterReport> findFilteredReportsWithSearch(@Param("category") DisasterCategory category,
                                                       @Param("priority") Priority priority,
                                                       @Param("status") ReportStatus status,
                                                       @Param("searchTerm") String searchTerm);

    @Query("SELECT dr FROM DisasterReport dr WHERE " +
            "(:category IS NULL OR dr.category = :category) AND " +
            "(:priority IS NULL OR dr.priority = :priority) AND " +
            "(:status IS NULL OR dr.status = :status) AND " +
            "(LOWER(dr.incidentTitle) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(dr.location) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(dr.reportId) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
            "ORDER BY dr.reportedAt DESC")
    Page<DisasterReport> findFilteredReportsWithSearch(@Param("category") DisasterCategory category,
                                                       @Param("priority") Priority priority,
                                                       @Param("status") ReportStatus status,
                                                       @Param("searchTerm") String searchTerm,
                                                       Pageable pageable);

    // Location-based queries (requires spatial database functions)
    @Query(value = "SELECT * FROM disaster_reports WHERE " +
            "ST_Distance_Sphere(point(longitude, latitude), point(:longitude, :latitude)) <= (:radiusKm * 1000) " +
            "ORDER BY ST_Distance_Sphere(point(longitude, latitude), point(:longitude, :latitude))",
            nativeQuery = true)
    List<DisasterReport> findReportsNearLocation(@Param("latitude") double latitude,
                                                 @Param("longitude") double longitude,
                                                 @Param("radiusKm") double radiusKm);

    // Advanced analytics queries
    @Query("SELECT dr.category, COUNT(dr) FROM DisasterReport dr GROUP BY dr.category")
    List<Object[]> countReportsByCategory();

    @Query("SELECT dr.priority, COUNT(dr) FROM DisasterReport dr GROUP BY dr.priority")
    List<Object[]> countReportsByPriority();

    @Query("SELECT dr.status, COUNT(dr) FROM DisasterReport dr GROUP BY dr.status")
    List<Object[]> countReportsByStatus();

    @Query("SELECT DATE(dr.reportedAt), COUNT(dr) FROM DisasterReport dr " +
            "WHERE dr.reportedAt >= :startDate AND dr.reportedAt <= :endDate " +
            "GROUP BY DATE(dr.reportedAt) ORDER BY DATE(dr.reportedAt)")
    List<Object[]> getReportsCountByDateRange(@Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate);

    // Time-based queries for dashboard
    @Query("SELECT dr FROM DisasterReport dr WHERE dr.reportedAt >= :since ORDER BY dr.reportedAt DESC")
    List<DisasterReport> findRecentReports(@Param("since") LocalDateTime since);

    @Query("SELECT dr FROM DisasterReport dr WHERE dr.reportedAt >= :since ORDER BY dr.reportedAt DESC")
    Page<DisasterReport> findRecentReports(@Param("since") LocalDateTime since, Pageable pageable);

    // Reports requiring attention (pending for too long)
    @Query("SELECT dr FROM DisasterReport dr WHERE " +
            "dr.status = :status AND " +
            "dr.priority IN (:priorities) AND " +
            "dr.reportedAt <= :cutoffTime " +
            "ORDER BY dr.priority DESC, dr.reportedAt ASC")
    List<DisasterReport> findReportsRequiringAttention(@Param("status") ReportStatus status,
                                                       @Param("priorities") List<Priority> priorities,
                                                       @Param("cutoffTime") LocalDateTime cutoffTime);

    // Reports by time period
    @Query("SELECT dr FROM DisasterReport dr WHERE " +
            "dr.reportedAt >= :startOfDay AND dr.reportedAt < :endOfDay " +
            "ORDER BY dr.reportedAt DESC")
    List<DisasterReport> findReportsByDay(@Param("startOfDay") LocalDateTime startOfDay,
                                          @Param("endOfDay") LocalDateTime endOfDay);

    @Query("SELECT dr FROM DisasterReport dr WHERE " +
            "dr.reportedAt >= :startOfWeek AND dr.reportedAt < :endOfWeek " +
            "ORDER BY dr.reportedAt DESC")
    List<DisasterReport> findReportsByWeek(@Param("startOfWeek") LocalDateTime startOfWeek,
                                           @Param("endOfWeek") LocalDateTime endOfWeek);

    @Query("SELECT dr FROM DisasterReport dr WHERE " +
            "dr.reportedAt >= :startOfMonth AND dr.reportedAt < :endOfMonth " +
            "ORDER BY dr.reportedAt DESC")
    List<DisasterReport> findReportsByMonth(@Param("startOfMonth") LocalDateTime startOfMonth,
                                            @Param("endOfMonth") LocalDateTime endOfMonth);

    // High priority reports by location pattern
    @Query("SELECT dr FROM DisasterReport dr WHERE " +
            "dr.priority IN (:priorities) AND " +
            "LOWER(dr.location) LIKE LOWER(CONCAT('%', :locationPattern, '%')) " +
            "ORDER BY dr.priority DESC, dr.reportedAt DESC")
    List<DisasterReport> findHighPriorityReportsByLocationPattern(@Param("priorities") List<Priority> priorities,
                                                                  @Param("locationPattern") String locationPattern);

    // Reports with images
    @Query("SELECT dr FROM DisasterReport dr WHERE dr.imagePaths IS NOT NULL AND LENGTH(dr.imagePaths) > 0")
    List<DisasterReport> findReportsWithImages();

    // Duplicate detection (similar titles and locations within time window)
    @Query("SELECT dr FROM DisasterReport dr WHERE " +
            "LOWER(dr.incidentTitle) LIKE LOWER(CONCAT('%', :titleKeyword, '%')) AND " +
            "LOWER(dr.location) LIKE LOWER(CONCAT('%', :locationKeyword, '%')) AND " +
            "dr.reportedAt >= :timeWindow " +
            "ORDER BY dr.reportedAt DESC")
    List<DisasterReport> findPotentialDuplicates(@Param("titleKeyword") String titleKeyword,
                                                 @Param("locationKeyword") String locationKeyword,
                                                 @Param("timeWindow") LocalDateTime timeWindow);

    // Custom update queries
    @Query("UPDATE DisasterReport dr SET dr.status = :newStatus, dr.updatedAt = :updateTime " +
            "WHERE dr.id IN :ids")
    int updateStatusForReports(@Param("ids") List<Long> ids,
                               @Param("newStatus") ReportStatus newStatus,
                               @Param("updateTime") LocalDateTime updateTime);

    // Reporter statistics
    @Query("SELECT dr.reporterName, COUNT(dr) as reportCount FROM DisasterReport dr " +
            "GROUP BY dr.reporterName ORDER BY reportCount DESC")
    List<Object[]> getTopReporters();

    @Query("SELECT COUNT(DISTINCT dr.reporterName) FROM DisasterReport dr")
    long countUniqueReporters();

    // Emergency response metrics
    @Query("SELECT AVG(TIMESTAMPDIFF(HOUR, dr.reportedAt, dr.updatedAt)) FROM DisasterReport dr " +
            "WHERE dr.status = :resolvedStatus AND dr.updatedAt IS NOT NULL")
    Double getAverageResponseTimeInHours(@Param("resolvedStatus") ReportStatus resolvedStatus);

    // Validation queries
    boolean existsByReportId(String reportId);

    @Query("SELECT COUNT(dr) > 0 FROM DisasterReport dr WHERE " +
            "dr.reporterContact = :contact AND dr.reportedAt >= :recentTime")
    boolean hasRecentReportFromContact(@Param("contact") String contact,
                                       @Param("recentTime") LocalDateTime recentTime);
}