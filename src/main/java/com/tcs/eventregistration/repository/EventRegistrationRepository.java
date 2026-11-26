package com.tcs.eventregistration.repository;

import com.tcs.common.Database;
import com.tcs.eventregistration.entity.EventRegistration;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class EventRegistrationRepository {

    private final Database db;

    public EventRegistrationRepository(Database db) {
        this.db = db;
    }

    public EventRegistration save(EventRegistration registration) {
        registration.setUpdatedAt(LocalDateTime.now());
        if (registration.getId() == null) {
            long id = db.insert(
                    "INSERT INTO event_registrations (event_id, user_id, registration_status, registration_date, created_at, updated_at) " +
                            "VALUES (?,?,?,?,?,?)",
                    registration.getEventId(), registration.getUserId(), registration.getRegistrationStatus(),
                    registration.getRegistrationDate(), registration.getCreatedAt(), registration.getUpdatedAt());
            registration.setId(id);
        } else {
            db.update("UPDATE event_registrations SET registration_status=?, updated_at=? WHERE id=?",
                    registration.getRegistrationStatus(), registration.getUpdatedAt(), registration.getId());
        }
        return registration;
    }

    public Optional<EventRegistration> findById(Long id) {
        return db.one("SELECT * FROM event_registrations WHERE id=?", this::map, id);
    }

    public List<EventRegistration> findByEventId(Long eventId) {
        return db.list("SELECT * FROM event_registrations WHERE event_id=? ORDER BY id DESC", this::map, eventId);
    }

    public List<EventRegistration> findByUserId(Long userId) {
        return db.list("SELECT * FROM event_registrations WHERE user_id=? ORDER BY registration_date DESC",
                this::map, userId);
    }

    public Optional<EventRegistration> findByEventIdAndUserId(Long eventId, Long userId) {
        return db.one("SELECT * FROM event_registrations WHERE event_id=? AND user_id=?", this::map, eventId, userId);
    }

    public long countByEventId(Long eventId) {
        return db.count("SELECT COUNT(*) FROM event_registrations WHERE event_id=? AND registration_status<>'CANCELLED'", eventId);
    }

    public long count() {
        return db.count("SELECT COUNT(*) FROM event_registrations");
    }

    public void deleteById(Long id) {
        db.update("DELETE FROM event_registrations WHERE id=?", id);
    }

    private EventRegistration map(ResultSet rs) throws SQLException {
        EventRegistration registration = new EventRegistration();
        registration.setId(rs.getLong("id"));
        registration.setEventId(rs.getLong("event_id"));
        registration.setUserId(rs.getLong("user_id"));
        registration.setRegistrationStatus(rs.getString("registration_status"));
        registration.setRegistrationDate(Database.dateTime(rs, "registration_date"));
        registration.setCreatedAt(Database.dateTime(rs, "created_at"));
        registration.setUpdatedAt(Database.dateTime(rs, "updated_at"));
        return registration;
    }
}
