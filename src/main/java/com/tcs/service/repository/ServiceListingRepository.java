package com.tcs.service.repository;

import com.tcs.common.Database;
import com.tcs.service.entity.ServiceListing;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ServiceListingRepository {

    private static final String COLUMNS =
            "id, service_name, description, full_description, category, location, supporting_information, " +
            "image, image_mime, organization_id, created_at, updated_at";

    private final Database db;

    public ServiceListingRepository(Database db) {
        this.db = db;
    }

    public ServiceListing save(ServiceListing listing) {
        listing.setUpdatedAt(LocalDateTime.now());
        if (listing.getId() == null) {
            long id = db.insert(
                    "INSERT INTO service_listings (service_name, description, full_description, category, location, " +
                            "supporting_information, image, image_mime, organization_id, created_at, updated_at) " +
                            "VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                    listing.getServiceName(), listing.getDescription(), listing.getFullDescription(), listing.getCategory(),
                    listing.getLocation(), listing.getSupportingInformation(), listing.getImageData(),
                    listing.getImageMimeType(), listing.getOrganizationId(), listing.getCreatedAt(), listing.getUpdatedAt());
            listing.setId(id);
        } else {
            db.update(
                    "UPDATE service_listings SET service_name=?, description=?, full_description=?, category=?, location=?, " +
                            "supporting_information=?, image=?, image_mime=?, updated_at=? WHERE id=?",
                    listing.getServiceName(), listing.getDescription(), listing.getFullDescription(), listing.getCategory(),
                    listing.getLocation(), listing.getSupportingInformation(), listing.getImageData(),
                    listing.getImageMimeType(), listing.getUpdatedAt(), listing.getId());
        }
        return listing;
    }

    public Optional<ServiceListing> findById(Long id) {
        return db.one("SELECT " + COLUMNS + " FROM service_listings WHERE id=?", this::map, id);
    }

    public List<ServiceListing> findAll() {
        return db.list("SELECT " + COLUMNS + " FROM service_listings ORDER BY id DESC", this::map);
    }

    public List<ServiceListing> findByOrganizationId(Long organizationId) {
        return db.list("SELECT " + COLUMNS + " FROM service_listings WHERE organization_id=? ORDER BY id DESC",
                this::map, organizationId);
    }

    public long count() {
        return db.count("SELECT COUNT(*) FROM service_listings");
    }

    public void deleteById(Long id) {
        db.update("DELETE FROM service_listings WHERE id=?", id);
    }

    private ServiceListing map(ResultSet rs) throws SQLException {
        ServiceListing listing = new ServiceListing();
        listing.setId(rs.getLong("id"));
        listing.setServiceName(rs.getString("service_name"));
        listing.setDescription(rs.getString("description"));
        listing.setFullDescription(rs.getString("full_description"));
        listing.setCategory(rs.getString("category"));
        listing.setLocation(rs.getString("location"));
        listing.setSupportingInformation(rs.getString("supporting_information"));
        listing.setImageData(rs.getBytes("image"));
        listing.setImageMimeType(rs.getString("image_mime"));
        listing.setOrganizationId(Database.longValue(rs, "organization_id"));
        listing.setCreatedAt(Database.dateTime(rs, "created_at"));
        listing.setUpdatedAt(Database.dateTime(rs, "updated_at"));
        return listing;
    }
}
