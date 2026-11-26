package com.tcs.event.repository;

import com.tcs.common.Database;
import com.tcs.event.entity.Event;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class EventRepository {

    private static final String COLUMNS =
            "id, title, description, full_description, category, event_date, start_time, end_time, location, capacity, " +
            "available_slots, volunteer_slots, registration_deadline, pincode, registration_information, volunteers_allowed, " +
            "image, image_mime, organizer_id, event_status, created_at, updated_at";

    private final Database db;

    public EventRepository(Database db) {
        this.db = db;
    }

    public Event save(Event event) {
        event.setUpdatedAt(LocalDateTime.now());
        if (event.getId() == null) {
            long id = db.insert(
                    "INSERT INTO events (title, description, full_description, category, event_date, start_time, end_time, " +
                            "location, capacity, available_slots, volunteer_slots, registration_deadline, pincode, registration_information, volunteers_allowed, " +
                            "image, image_mime, organizer_id, event_status, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    event.getTitle(), event.getDescription(), event.getFullDescription(), event.getCategory(),
                    event.getEventDate(), event.getStartTime(), event.getEndTime(), event.getLocation(),
                    event.getCapacity(), event.getAvailableSlots(), event.getVolunteerSlots(), event.getRegistrationDeadline(), event.getPincode(),
                    event.getRegistrationInformation(), event.isVolunteersAllowed(), event.getImageData(), event.getImageMimeType(),
                    event.getOrganizerId(), event.getEventStatus(), event.getCreatedAt(), event.getUpdatedAt());
            event.setId(id);
        } else {
            db.update(
                    "UPDATE events SET title=?, description=?, full_description=?, category=?, event_date=?, start_time=?, " +
                            "end_time=?, location=?, capacity=?, available_slots=?, volunteer_slots=?, registration_deadline=?, pincode=?, " +
                            "registration_information=?, volunteers_allowed=?, image=?, image_mime=?, organizer_id=?, event_status=?, updated_at=? WHERE id=?",
                    event.getTitle(), event.getDescription(), event.getFullDescription(), event.getCategory(),
                    event.getEventDate(), event.getStartTime(), event.getEndTime(), event.getLocation(),
                    event.getCapacity(), event.getAvailableSlots(), event.getVolunteerSlots(), event.getRegistrationDeadline(), event.getPincode(),
                    event.getRegistrationInformation(), event.isVolunteersAllowed(), event.getImageData(), event.getImageMimeType(),
                    event.getOrganizerId(), event.getEventStatus(), event.getUpdatedAt(), event.getId());
        }
        return event;
    }

    public Optional<Event> findById(Long id) {
        return db.one("SELECT " + COLUMNS + " FROM events WHERE id=?", this::map, id);
    }

    public List<Event> findAll() {
        return db.list("SELECT " + COLUMNS + " FROM events ORDER BY event_date ASC, start_time ASC", this::map);
    }

    public List<Event> findByOrganizerId(Long organizerId) {
        return db.list("SELECT " + COLUMNS + " FROM events WHERE organizer_id=? ORDER BY event_date DESC, id DESC",
                this::map, organizerId);
    }

    public List<Event> findAllByStatus(String status) {
        return db.list("SELECT " + COLUMNS + " FROM events WHERE event_status=? ORDER BY event_date DESC",
                this::map, status);
    }

    public long count() {
        return db.count("SELECT COUNT(*) FROM events");
    }

    public void deleteById(Long id) {
        db.update("DELETE FROM events WHERE id=?", id);
    }

    private Event map(ResultSet rs) throws SQLException {
        Event event = new Event();
        event.setId(rs.getLong("id"));
        event.setTitle(rs.getString("title"));
        event.setDescription(rs.getString("description"));
        event.setFullDescription(rs.getString("full_description"));
        event.setCategory(rs.getString("category"));
        event.setEventDate(Database.date(rs, "event_date"));
        event.setStartTime(rs.getString("start_time"));
        event.setEndTime(rs.getString("end_time"));
        event.setLocation(rs.getString("location"));
        event.setCapacity(Database.intValue(rs, "capacity"));
        event.setAvailableSlots(Database.intValue(rs, "available_slots"));
        event.setVolunteerSlots(Database.intValue(rs, "volunteer_slots"));
        event.setRegistrationDeadline(Database.date(rs, "registration_deadline"));
        event.setPincode(rs.getString("pincode"));
        event.setRegistrationInformation(rs.getString("registration_information"));
        Boolean volunteersAllowed = Database.boolValue(rs, "volunteers_allowed");
        event.setVolunteersAllowed(volunteersAllowed != null && volunteersAllowed);
        event.setImageData(rs.getBytes("image"));
        event.setImageMimeType(rs.getString("image_mime"));
        event.setOrganizerId(Database.longValue(rs, "organizer_id"));
        event.setEventStatus(rs.getString("event_status"));
        event.setCreatedAt(Database.dateTime(rs, "created_at"));
        event.setUpdatedAt(Database.dateTime(rs, "updated_at"));
        return event;
    }
}
