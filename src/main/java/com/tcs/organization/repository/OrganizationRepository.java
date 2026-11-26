package com.tcs.organization.repository;

import com.tcs.common.Database;
import com.tcs.organization.entity.Organization;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OrganizationRepository {

    private static final String COLUMNS =
            "id, organization_name, registration_number, start_date, organization_address, state, pincode, website_url, " +
            "email_id, phone_no, password, description, organization_type, supporting_doc, supporting_doc_mime, " +
            "supporting_doc_name, profile_pic, profile_pic_mime, verification_status, rejection_reason, verified_by_admin, " +
            "verification_date, user_id, organization_source, created_at, updated_at";

    private final Database db;

    public OrganizationRepository(Database db) {
        this.db = db;
    }

    public Organization save(Organization org) {
        org.setUpdatedAt(LocalDateTime.now());
        if (org.getId() == null) {
            long id = db.insert(
                    "INSERT INTO organizations (organization_name, registration_number, start_date, organization_address, " +
                            "state, pincode, website_url, email_id, phone_no, password, description, organization_type, " +
                            "supporting_doc, supporting_doc_mime, supporting_doc_name, profile_pic, profile_pic_mime, " +
                            "verification_status, rejection_reason, verified_by_admin, verification_date, user_id, " +
                            "organization_source, created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    org.getOrganizationName(), org.getRegistrationNumber(), org.getStartDate(), org.getOrganizationAddress(),
                    org.getState(), org.getPincode(), org.getWebsiteUrl(), org.getEmailId(), org.getPhoneNo(), org.getPassword(), org.getDescription(),
                    org.getOrganizationType(), org.getSupportingDocData(), org.getSupportingDocMimeType(), org.getSupportingDocName(),
                    org.getProfilePicData(), org.getProfilePicMimeType(), org.getVerificationStatus(), org.getRejectionReason(),
                    org.getVerifiedByAdmin(), org.getVerificationDate(), org.getUserId(), org.getOrganizationSource(),
                    org.getCreatedAt(), org.getUpdatedAt());
            org.setId(id);
        } else {
            db.update(
                    "UPDATE organizations SET organization_name=?, registration_number=?, start_date=?, organization_address=?, " +
                            "state=?, pincode=?, website_url=?, email_id=?, phone_no=?, password=?, description=?, " +
                            "organization_type=?, supporting_doc=?, supporting_doc_mime=?, supporting_doc_name=?, profile_pic=?, " +
                            "profile_pic_mime=?, verification_status=?, rejection_reason=?, verified_by_admin=?, " +
                            "verification_date=?, user_id=?, organization_source=?, updated_at=? WHERE id=?",
                    org.getOrganizationName(), org.getRegistrationNumber(), org.getStartDate(), org.getOrganizationAddress(),
                    org.getState(), org.getPincode(), org.getWebsiteUrl(), org.getEmailId(), org.getPhoneNo(), org.getPassword(), org.getDescription(),
                    org.getOrganizationType(), org.getSupportingDocData(), org.getSupportingDocMimeType(), org.getSupportingDocName(),
                    org.getProfilePicData(), org.getProfilePicMimeType(), org.getVerificationStatus(), org.getRejectionReason(),
                    org.getVerifiedByAdmin(), org.getVerificationDate(), org.getUserId(), org.getOrganizationSource(),
                    org.getUpdatedAt(), org.getId());
        }
        return org;
    }

    public Optional<Organization> findById(Long id) {
        return db.one("SELECT " + COLUMNS + " FROM organizations WHERE id=?", this::map, id);
    }

    public Optional<Organization> findByEmailId(String emailId) {
        return db.one("SELECT " + COLUMNS + " FROM organizations WHERE LOWER(email_id)=LOWER(?)", this::map, emailId);
    }

    public Optional<Organization> findByUserId(Long userId) {
        if (userId == null) return Optional.empty();
        return db.one("SELECT " + COLUMNS + " FROM organizations WHERE user_id=?", this::map, userId);
    }

    public List<Organization> findAll() {
        return db.list("SELECT " + COLUMNS + " FROM organizations ORDER BY id DESC", this::map);
    }

    public List<Organization> findAllByStatus(String status) {
        return db.list("SELECT " + COLUMNS + " FROM organizations WHERE verification_status=? ORDER BY id DESC",
                this::map, status);
    }

    public long count() {
        return db.count("SELECT COUNT(*) FROM organizations");
    }

    public void deleteById(Long id) {
        db.update("DELETE FROM organizations WHERE id=?", id);
    }

    private Organization map(ResultSet rs) throws SQLException {
        Organization org = new Organization();
        org.setId(rs.getLong("id"));
        org.setOrganizationName(rs.getString("organization_name"));
        org.setRegistrationNumber(rs.getString("registration_number"));
        org.setStartDate(Database.date(rs, "start_date"));
        org.setOrganizationAddress(rs.getString("organization_address"));
        org.setState(rs.getString("state"));
        org.setPincode(rs.getString("pincode"));
        org.setWebsiteUrl(rs.getString("website_url"));
        org.setEmailId(rs.getString("email_id"));
        org.setPhoneNo(rs.getString("phone_no"));
        org.setPassword(rs.getString("password"));
        org.setDescription(rs.getString("description"));
        org.setOrganizationType(rs.getString("organization_type"));
        org.setSupportingDocData(rs.getBytes("supporting_doc"));
        org.setSupportingDocMimeType(rs.getString("supporting_doc_mime"));
        org.setSupportingDocName(rs.getString("supporting_doc_name"));
        org.setProfilePicData(rs.getBytes("profile_pic"));
        org.setProfilePicMimeType(rs.getString("profile_pic_mime"));
        org.setVerificationStatus(rs.getString("verification_status"));
        org.setRejectionReason(rs.getString("rejection_reason"));
        org.setVerifiedByAdmin(Database.longValue(rs, "verified_by_admin"));
        org.setVerificationDate(Database.date(rs, "verification_date"));
        org.setUserId(Database.longValue(rs, "user_id"));
        String source = rs.getString("organization_source");
        org.setOrganizationSource(source != null && !source.isBlank() ? source : "ORGANIZATION");
        org.setCreatedAt(Database.dateTime(rs, "created_at"));
        org.setUpdatedAt(Database.dateTime(rs, "updated_at"));
        return org;
    }
}
