package com.tcs.organizerverification.repository;

import com.tcs.common.Database;
import com.tcs.organizerverification.entity.OrganizerVerification;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OrganizerVerificationRepository {

    private final Database db;

    public OrganizerVerificationRepository(Database db) {
        this.db = db;
    }

    public OrganizerVerification save(OrganizerVerification verification) {
        if (verification.getCreatedAt() == null) verification.setCreatedAt(LocalDateTime.now());
        if (verification.getId() == null) {
            long id = db.insert(
                    "INSERT INTO organizer_verifications (user_id, organization_name, organization_description, " +
                            "organization_type, contact_email, contact_phone, website_url, remarks, verification_status, " +
                            "supporting_doc, supporting_doc_name, supporting_doc_mime, application_date, created_at) " +
                            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    verification.getUserId(), verification.getOrganizationName(), verification.getOrganizationDescription(),
                    verification.getOrganizationType(), verification.getContactEmail(), verification.getContactPhone(),
                    verification.getWebsiteUrl(), verification.getRemarks(), verification.getVerificationStatus(),
                    verification.getSupportingDoc(), verification.getSupportingDocName(), verification.getSupportingDocMimeType(),
                    verification.getApplicationDate(), verification.getCreatedAt());
            verification.setId(id);
        } else {
            db.update(
                    "UPDATE organizer_verifications SET organization_name=?, organization_description=?, organization_type=?, " +
                            "contact_email=?, contact_phone=?, website_url=?, remarks=?, verification_status=?, " +
                            "supporting_doc=?, supporting_doc_name=?, supporting_doc_mime=?, verified_by_admin=?, " +
                            "verification_date=? WHERE id=?",
                    verification.getOrganizationName(), verification.getOrganizationDescription(),
                    verification.getOrganizationType(), verification.getContactEmail(), verification.getContactPhone(),
                    verification.getWebsiteUrl(), verification.getRemarks(), verification.getVerificationStatus(),
                    verification.getSupportingDoc(), verification.getSupportingDocName(), verification.getSupportingDocMimeType(),
                    verification.getVerifiedByAdmin(), verification.getVerificationDate(), verification.getId());
        }
        return verification;
    }

    public Optional<OrganizerVerification> findById(Long id) {
        return db.one("SELECT * FROM organizer_verifications WHERE id=?", this::map, id);
    }

    public List<OrganizerVerification> findByUserId(Long userId) {
        return db.list("SELECT * FROM organizer_verifications WHERE user_id=? ORDER BY id DESC", this::map, userId);
    }

    public List<OrganizerVerification> findByVerificationStatus(String status) {
        return db.list("SELECT * FROM organizer_verifications WHERE verification_status=? ORDER BY id DESC",
                this::map, status);
    }

    public List<OrganizerVerification> findAll() {
        return db.list("SELECT * FROM organizer_verifications ORDER BY id DESC", this::map);
    }

    public long count() {
        return db.count("SELECT COUNT(*) FROM organizer_verifications");
    }

    private OrganizerVerification map(ResultSet rs) throws SQLException {
        OrganizerVerification v = new OrganizerVerification();
        v.setId(rs.getLong("id"));
        v.setUserId(rs.getLong("user_id"));
        v.setOrganizationName(rs.getString("organization_name"));
        v.setOrganizationDescription(rs.getString("organization_description"));
        v.setOrganizationType(rs.getString("organization_type"));
        v.setContactEmail(rs.getString("contact_email"));
        v.setContactPhone(rs.getString("contact_phone"));
        v.setWebsiteUrl(rs.getString("website_url"));
        v.setRemarks(rs.getString("remarks"));
        v.setVerificationStatus(rs.getString("verification_status"));
        v.setSupportingDoc(rs.getBytes("supporting_doc"));
        v.setSupportingDocName(rs.getString("supporting_doc_name"));
        v.setSupportingDocMimeType(rs.getString("supporting_doc_mime"));
        v.setVerifiedByAdmin(Database.longValue(rs, "verified_by_admin"));
        v.setVerificationDate(Database.date(rs, "verification_date"));
        v.setApplicationDate(Database.date(rs, "application_date"));
        v.setCreatedAt(Database.dateTime(rs, "created_at"));
        return v;
    }
}
