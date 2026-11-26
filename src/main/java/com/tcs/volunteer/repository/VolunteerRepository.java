package com.tcs.volunteer.repository;

import com.tcs.common.Database;
import com.tcs.volunteer.entity.Volunteer;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class VolunteerRepository {

    private final Database db;

    public VolunteerRepository(Database db) {
        this.db = db;
    }

    public Volunteer save(Volunteer volunteer) {
        volunteer.setUpdatedAt(LocalDateTime.now());
        if (volunteer.getId() == null) {
            long id = db.insert(
                    "INSERT INTO volunteers (event_id, user_id, message, volunteer_status, application_date, updated_at) " +
                            "VALUES (?,?,?,?,?,?)",
                    volunteer.getEventId(), volunteer.getUserId(), volunteer.getMessage(), volunteer.getVolunteerStatus(),
                    volunteer.getApplicationDate(), volunteer.getUpdatedAt());
            volunteer.setId(id);
        } else {
            db.update("UPDATE volunteers SET message=?, volunteer_status=?, updated_at=? WHERE id=?",
                    volunteer.getMessage(), volunteer.getVolunteerStatus(), volunteer.getUpdatedAt(), volunteer.getId());
        }
        return volunteer;
    }

    public Optional<Volunteer> findById(Long id) {
        return db.one("SELECT * FROM volunteers WHERE id=?", this::map, id);
    }

    public List<Volunteer> findByEventId(Long eventId) {
        return db.list("SELECT * FROM volunteers WHERE event_id=? ORDER BY id DESC", this::map, eventId);
    }

    public List<Volunteer> findByUserId(Long userId) {
        return db.list("SELECT * FROM volunteers WHERE user_id=? ORDER BY id DESC", this::map, userId);
    }

    public Optional<Volunteer> findByEventIdAndUserId(Long eventId, Long userId) {
        return db.one("SELECT * FROM volunteers WHERE event_id=? AND user_id=?", this::map, eventId, userId);
    }

    public long count() {
        return db.count("SELECT COUNT(*) FROM volunteers");
    }

    private Volunteer map(ResultSet rs) throws SQLException {
        Volunteer volunteer = new Volunteer();
        volunteer.setId(rs.getLong("id"));
        volunteer.setEventId(rs.getLong("event_id"));
        volunteer.setUserId(rs.getLong("user_id"));
        volunteer.setMessage(rs.getString("message"));
        volunteer.setVolunteerStatus(rs.getString("volunteer_status"));
        volunteer.setApplicationDate(Database.dateTime(rs, "application_date"));
        volunteer.setUpdatedAt(Database.dateTime(rs, "updated_at"));
        return volunteer;
    }
}
