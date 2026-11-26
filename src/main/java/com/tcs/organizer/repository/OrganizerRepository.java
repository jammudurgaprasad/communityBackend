package com.tcs.organizer.repository;

import com.tcs.common.Database;
import com.tcs.organizer.entity.Organizer;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OrganizerRepository {

    private final Database db;

    public OrganizerRepository(Database db) {
        this.db = db;
    }

    public Organizer save(Organizer organizer) {
        if (organizer.getCreatedAt() == null) organizer.setCreatedAt(LocalDateTime.now());
        if (organizer.getId() == null) {
            long id = db.insert(
                    "INSERT INTO organizers (organizer_type, user_id, organization_id, created_at) VALUES (?,?,?,?)",
                    organizer.getOrganizerType(), organizer.getUserId(), organizer.getOrgId(), organizer.getCreatedAt());
            organizer.setId(id);
        } else {
            db.update("UPDATE organizers SET organizer_type=?, user_id=?, organization_id=? WHERE id=?",
                    organizer.getOrganizerType(), organizer.getUserId(), organizer.getOrgId(), organizer.getId());
        }
        return organizer;
    }

    public Optional<Organizer> findById(Long id) {
        return db.one("SELECT id, organizer_type, user_id, organization_id, created_at FROM organizers WHERE id=?",
                this::map, id);
    }

    public Optional<Organizer> findByUserId(Long userId) {
        if (userId == null) return Optional.empty();
        return db.one("SELECT id, organizer_type, user_id, organization_id, created_at FROM organizers WHERE user_id=?",
                this::map, userId);
    }

    public Optional<Organizer> findByOrgId(Long orgId) {
        if (orgId == null) return Optional.empty();
        return db.one("SELECT id, organizer_type, user_id, organization_id, created_at FROM organizers WHERE organization_id=?",
                this::map, orgId);
    }

    public List<Organizer> findAll() {
        return db.list("SELECT id, organizer_type, user_id, organization_id, created_at FROM organizers ORDER BY id",
                this::map);
    }

    public long count() {
        return db.count("SELECT COUNT(*) FROM organizers");
    }

    public void deleteById(Long id) {
        db.update("DELETE FROM organizers WHERE id=?", id);
    }

    private Organizer map(ResultSet rs) throws SQLException {
        Organizer organizer = new Organizer();
        organizer.setId(rs.getLong("id"));
        organizer.setOrganizerType(rs.getString("organizer_type"));
        organizer.setUserId(Database.longValue(rs, "user_id"));
        organizer.setOrgId(Database.longValue(rs, "organization_id"));
        organizer.setCreatedAt(Database.dateTime(rs, "created_at"));
        return organizer;
    }
}
