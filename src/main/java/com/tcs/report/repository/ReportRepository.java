package com.tcs.report.repository;

import com.tcs.common.Database;
import com.tcs.report.entity.Report;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ReportRepository {

    private final Database db;

    public ReportRepository(Database db) {
        this.db = db;
    }

    public Report save(Report report) {
        report.setUpdatedAt(LocalDateTime.now());
        if (report.getId() == null) {
            long id = db.insert(
                    "INSERT INTO reports (subject, description, category, event_id, submitted_by, report_status, " +
                            "resolution, image, image_mime, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                    report.getSubject(), report.getDescription(), report.getCategory(), report.getEventId(),
                    report.getSubmittedBy(), report.getReportStatus(), report.getResolution(), report.getImageData(),
                    report.getImageMimeType(), report.getCreatedAt(), report.getUpdatedAt());
            report.setId(id);
        } else {
            db.update("UPDATE reports SET subject=?, description=?, category=?, report_status=?, resolution=?, updated_at=? WHERE id=?",
                    report.getSubject(), report.getDescription(), report.getCategory(),
                    report.getReportStatus(), report.getResolution(), report.getUpdatedAt(), report.getId());
        }
        return report;
    }

    public Optional<Report> findById(Long id) {
        return db.one("SELECT * FROM reports WHERE id=?", this::map, id);
    }

    public List<Report> findAll() {
        return db.list("SELECT * FROM reports ORDER BY id DESC", this::map);
    }

    public List<Report> findBySubmittedBy(Long userId) {
        return db.list("SELECT * FROM reports WHERE submitted_by=? ORDER BY id DESC", this::map, userId);
    }

    public boolean existsForEventAndUser(Long eventId, Long userId) {
        return db.count("SELECT COUNT(*) FROM reports WHERE event_id=? AND submitted_by=?", eventId, userId) > 0;
    }

    public long count() {
        return db.count("SELECT COUNT(*) FROM reports");
    }

    private Report map(ResultSet rs) throws SQLException {
        Report report = new Report();
        report.setId(rs.getLong("id"));
        report.setSubject(rs.getString("subject"));
        report.setDescription(rs.getString("description"));
        report.setCategory(rs.getString("category"));
        report.setEventId(Database.longValue(rs, "event_id"));
        report.setSubmittedBy(Database.longValue(rs, "submitted_by"));
        report.setReportStatus(rs.getString("report_status"));
        report.setResolution(rs.getString("resolution"));
        report.setImageData(rs.getBytes("image"));
        report.setImageMimeType(rs.getString("image_mime"));
        report.setCreatedAt(Database.dateTime(rs, "created_at"));
        report.setUpdatedAt(Database.dateTime(rs, "updated_at"));
        return report;
    }
}
