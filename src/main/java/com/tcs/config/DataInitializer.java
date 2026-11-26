package com.tcs.config;

import com.tcs.common.Database;
import com.tcs.security.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Creates the Gatherly tables in the configured PostgreSQL database and seeds
 * only the administrator account on a fresh installation.
 *
 * Media is stored as bytes in BYTEA columns with a matching MIME column;
 * no files are written to disk and no external URLs are used.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final Database db;
    private final ApplicationConfig config;

    public DataInitializer(Database db, ApplicationConfig config) {
        this.db = db;
        this.config = config;
    }

    @Override
    public void run(String... args) {
        createTables();
        backfillUserOrganizations();
        if (db.count("SELECT COUNT(*) FROM users") > 0) return;
        seedData();
    }

    private void createTables() {
        execute("CREATE TABLE IF NOT EXISTS users ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "first_name VARCHAR(100), last_name VARCHAR(100), "
                + "email_id VARCHAR(190) NOT NULL UNIQUE, phone_number VARCHAR(40), "
                + "password VARCHAR(255) NOT NULL, address VARCHAR(500), "
                + "city VARCHAR(120), state VARCHAR(100), pincode VARCHAR(20), "
                + "profile_pic BYTEA, profile_pic_mime VARCHAR(120), "
                + "role VARCHAR(40) NOT NULL DEFAULT 'CITIZEN', "
                + "account_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE', "
                + "bio TEXT, interests TEXT, "
                + "created_at TIMESTAMP, updated_at TIMESTAMP"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS organizations ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "organization_name VARCHAR(200), registration_number VARCHAR(100), "
                + "start_date DATE, organization_address VARCHAR(500), state VARCHAR(100), pincode VARCHAR(20), "
                + "website_url VARCHAR(300), "
                + "email_id VARCHAR(190) NOT NULL UNIQUE, phone_no VARCHAR(40), "
                + "password VARCHAR(255) NOT NULL, description TEXT, organization_type VARCHAR(100), "
                + "supporting_doc BYTEA, supporting_doc_mime VARCHAR(120), supporting_doc_name VARCHAR(255), "
                + "profile_pic BYTEA, profile_pic_mime VARCHAR(120), "
                + "verification_status VARCHAR(40) NOT NULL DEFAULT 'PENDING', rejection_reason TEXT, "
                + "verified_by_admin BIGINT, verification_date DATE, "
                + "user_id BIGINT NULL, organization_source VARCHAR(40) NOT NULL DEFAULT 'ORGANIZATION', "
                + "created_at TIMESTAMP, updated_at TIMESTAMP, "
                + "CONSTRAINT uk_organizations_user UNIQUE (user_id)"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS organizers ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "organizer_type VARCHAR(40), user_id BIGINT, organization_id BIGINT, created_at TIMESTAMP"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS organizer_verifications ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "user_id BIGINT, organization_name VARCHAR(200), organization_description TEXT, "
                + "organization_type VARCHAR(100), contact_email VARCHAR(190), contact_phone VARCHAR(40), "
                + "website_url VARCHAR(300), remarks TEXT, verification_status VARCHAR(40) DEFAULT 'PENDING', "
                + "supporting_doc BYTEA, supporting_doc_name VARCHAR(255), supporting_doc_mime VARCHAR(120), "
                + "verified_by_admin BIGINT, verification_date DATE, application_date DATE, created_at TIMESTAMP"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS events ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "title VARCHAR(250), description TEXT, full_description TEXT, category VARCHAR(100), "
                + "event_date DATE, start_time VARCHAR(30), end_time VARCHAR(30), location VARCHAR(500), "
                + "capacity INT, available_slots INT, volunteer_slots INT, registration_deadline DATE, pincode VARCHAR(20), "
                + "registration_information TEXT, "
                + "volunteers_allowed BOOLEAN NOT NULL DEFAULT FALSE, "
                + "image BYTEA, image_mime VARCHAR(120), organizer_id BIGINT, "
                + "event_status VARCHAR(40) NOT NULL DEFAULT 'ACTIVE', created_at TIMESTAMP, updated_at TIMESTAMP"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS event_registrations ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "event_id BIGINT NOT NULL, user_id BIGINT NOT NULL, "
                + "registration_status VARCHAR(40) NOT NULL DEFAULT 'REGISTERED', registration_date TIMESTAMP, "
                + "created_at TIMESTAMP, updated_at TIMESTAMP, "
                + "CONSTRAINT uk_event_user UNIQUE (event_id, user_id)"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS service_listings ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "service_name VARCHAR(250), description TEXT, full_description TEXT, category VARCHAR(100), "
                + "location VARCHAR(500), supporting_information TEXT, "
                + "image BYTEA, image_mime VARCHAR(120), organization_id BIGINT, "
                + "created_at TIMESTAMP, updated_at TIMESTAMP"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS reports ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "subject VARCHAR(250), description TEXT, category VARCHAR(100), "
                + "event_id BIGINT, submitted_by BIGINT, report_status VARCHAR(40) DEFAULT 'OPEN', "
                + "resolution TEXT, image BYTEA, image_mime VARCHAR(120), created_at TIMESTAMP, updated_at TIMESTAMP"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS volunteers ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "event_id BIGINT, user_id BIGINT, message TEXT, "
                + "volunteer_status VARCHAR(40) DEFAULT 'PENDING', application_date TIMESTAMP, updated_at TIMESTAMP"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS notifications ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "user_id BIGINT, title VARCHAR(250), message TEXT, notification_type VARCHAR(80), "
                + "link VARCHAR(500), is_read BOOLEAN NOT NULL DEFAULT FALSE, created_at TIMESTAMP"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS activity_logs ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "action VARCHAR(300), actor VARCHAR(190), details TEXT, created_at TIMESTAMP"
                + ")");

        execute("CREATE TABLE IF NOT EXISTS error_logs ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "status INT, error VARCHAR(255), message TEXT, path VARCHAR(500), created_at TIMESTAMP"
                + ")");

        createIndexes();
        migrateExistingTables();
    }

    private void createIndexes() {
        execute("CREATE INDEX IF NOT EXISTS idx_organizer_user ON organizers (user_id)");
        execute("CREATE INDEX IF NOT EXISTS idx_organizer_org ON organizers (organization_id)");
        execute("CREATE INDEX IF NOT EXISTS idx_verification_user ON organizer_verifications (user_id)");
        execute("CREATE INDEX IF NOT EXISTS idx_event_date ON events (event_date)");
        execute("CREATE INDEX IF NOT EXISTS idx_event_organizer ON events (organizer_id)");
        execute("CREATE INDEX IF NOT EXISTS idx_registration_user ON event_registrations (user_id)");
        execute("CREATE INDEX IF NOT EXISTS idx_service_org ON service_listings (organization_id)");
        execute("CREATE INDEX IF NOT EXISTS idx_report_user ON reports (submitted_by)");
        execute("CREATE INDEX IF NOT EXISTS idx_report_event ON reports (event_id)");
        execute("CREATE INDEX IF NOT EXISTS idx_volunteer_event ON volunteers (event_id)");
        execute("CREATE INDEX IF NOT EXISTS idx_volunteer_user ON volunteers (user_id)");
        execute("CREATE INDEX IF NOT EXISTS idx_notification_user ON notifications (user_id)");
    }

    private void seedData() {
        LocalDateTime now = LocalDateTime.now();

        insertUser("System", "Admin", config.getAdminEmail(), "+91 90000 00001",
                config.getAdminPassword(), "Gatherly Head Office, Bengaluru", "Karnataka", "560001",
                "ADMIN", null, now);

        log("Seeded Gatherly administrator", "system", "Fresh database initialized with admin account only");
    }

    private long insertUser(String firstName, String lastName, String email, String phone, String password,
                            String address, String state, String pincode, String role, String bio, LocalDateTime now) {
        return db.insert("INSERT INTO users (first_name, last_name, email_id, phone_number, password, address, "
                        + "state, pincode, role, account_status, bio, interests, created_at, updated_at) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                firstName, lastName, email, phone, hash(password), address, state, pincode, role, "ACTIVE", bio,
                "Community events, volunteering, local causes", now, now);
    }

    private void log(String action, String actor, String details) {
        db.insert("INSERT INTO activity_logs (action, actor, details, created_at) VALUES (?,?,?,?)",
                action, actor, details, LocalDateTime.now());
    }

    private String hash(String password) {
        return PasswordUtil.hashPassword(password);
    }

    private void migrateExistingTables() {
        addColumnIfMissing("users", "city", "VARCHAR(120)");
        addColumnIfMissing("users", "state", "VARCHAR(100)");
        addColumnIfMissing("users", "pincode", "VARCHAR(20)");
        addColumnIfMissing("organizations", "state", "VARCHAR(100)");
        addColumnIfMissing("organizations", "pincode", "VARCHAR(20)");
        addColumnIfMissing("organizations", "user_id", "BIGINT NULL");
        addColumnIfMissing("organizations", "organization_source", "VARCHAR(40) NOT NULL DEFAULT 'ORGANIZATION'");
        db.execute("UPDATE organizations SET organization_source='ORGANIZATION' "
                + "WHERE organization_source IS NULL OR organization_source=''");
        addUniqueIndexIfMissing("organizations", "uk_organizations_user", "user_id");
        addColumnIfMissing("events", "volunteers_allowed", "BOOLEAN NOT NULL DEFAULT FALSE");
        addColumnIfMissing("events", "available_slots", "INT");
        addColumnIfMissing("events", "volunteer_slots", "INT");
        addColumnIfMissing("events", "registration_deadline", "DATE");
        addColumnIfMissing("events", "pincode", "VARCHAR(20)");
        addColumnIfMissing("organizer_verifications", "supporting_doc", "BYTEA");
        addColumnIfMissing("organizer_verifications", "supporting_doc_name", "VARCHAR(255)");
        addColumnIfMissing("organizer_verifications", "supporting_doc_mime", "VARCHAR(120)");
        addColumnIfMissing("reports", "resolution", "TEXT");
        addColumnIfMissing("notifications", "link", "VARCHAR(500)");
        db.execute("UPDATE events SET available_slots = capacity WHERE available_slots IS NULL AND capacity IS NOT NULL");
    }

    /**
     * Older databases have organizer applications with no matching organization
     * row. Recreate those rows so the admin review queue can accept/reject them.
     */
    private void backfillUserOrganizations() {
        LocalDateTime now = LocalDateTime.now();
        var rows = db.list(
                "SELECT v.user_id, v.organization_name, v.organization_description, v.organization_type, "
                        + "v.contact_email, v.contact_phone, v.website_url, v.verification_status, "
                        + "u.address, u.state, u.pincode, v.application_date, u.email_id "
                        + "FROM organizer_verifications v "
                        + "JOIN users u ON u.id = v.user_id "
                        + "LEFT JOIN organizations o ON o.user_id = v.user_id "
                        + "WHERE o.id IS NULL",
                rs -> new String[]{
                        rs.getString("user_id"),
                        rs.getString("organization_name"),
                        rs.getString("organization_description"),
                        rs.getString("organization_type"),
                        rs.getString("contact_email"),
                        rs.getString("contact_phone"),
                        rs.getString("website_url"),
                        rs.getString("verification_status"),
                        rs.getString("address"),
                        rs.getString("state"),
                        rs.getString("pincode"),
                        rs.getString("application_date"),
                        rs.getString("email_id")
                }
        );

        for (String[] row : rows) {
            Long userId = parseLong(row[0]);
            if (userId == null) continue;
            String email = firstNonBlank(row[4], row[12]).trim().toLowerCase();
            if (email.isEmpty()
                    || db.count("SELECT COUNT(*) FROM organizations WHERE LOWER(email_id)=LOWER(?)", email) > 0) {
                continue;
            }

            boolean approved = "APPROVED".equalsIgnoreCase(row[7]);
            LocalDate startDate = parseDate(row[11]);
            long organizationId = db.insert(
                    "INSERT INTO organizations (organization_name, registration_number, start_date, "
                            + "organization_address, state, pincode, website_url, email_id, phone_no, password, "
                            + "description, organization_type, verification_status, user_id, organization_source, "
                            + "created_at, updated_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    firstNonBlank(row[1], "User Organization"),
                    "USER-ORG-" + userId,
                    startDate != null ? startDate : LocalDate.now(),
                    firstNonBlank(row[8], "Address not provided"),
                    row[9], row[10], row[6], email,
                    firstNonBlank(row[5], ""),
                    hash(UUID.randomUUID().toString()),
                    row[2], firstNonBlank(row[3], "User Organization"),
                    approved ? "VERIFIED" : "PENDING",
                    userId, "USER", now, now
            );

            if (db.count("SELECT COUNT(*) FROM organizers WHERE user_id=?", userId) == 0) {
                db.insert("INSERT INTO organizers (organizer_type, user_id, organization_id, created_at) "
                                + "VALUES (?,?,?,?)",
                        "USER", userId, approved ? Long.valueOf(organizationId) : null, now);
            }
            if (approved) {
                db.update("UPDATE users SET role='USER_ORGANIZER', updated_at=? WHERE id=?", now, userId);
            }
        }
    }

    private Long parseLong(String value) {
        try {
            return value == null || value.isBlank() ? null : Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String value) {
        try {
            return value == null || value.isBlank() ? null : LocalDate.parse(value.substring(0, 10));
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String firstNonBlank(String preferred, String fallback) {
        return preferred != null && !preferred.isBlank() ? preferred.trim() : fallback;
    }

    private void addColumnIfMissing(String table, String column, String definition) {
        long exists = db.count(
                "SELECT COUNT(*) FROM information_schema.columns "
                        + "WHERE table_schema = current_schema() AND table_name = ? AND column_name = ?",
                table, column);
        if (exists == 0) {
            db.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    private void addUniqueIndexIfMissing(String table, String indexName, String column) {
        long exists = db.count(
                "SELECT COUNT(*) FROM pg_indexes "
                        + "WHERE schemaname = current_schema() AND tablename = ? AND indexname = ?",
                table, indexName);
        if (exists == 0) {
            db.execute("CREATE UNIQUE INDEX " + indexName + " ON " + table + " (" + column + ")");
        }
    }

    private void execute(String sql) {
        db.execute(sql);
    }
}
