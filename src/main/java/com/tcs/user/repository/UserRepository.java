package com.tcs.user.repository;

import com.tcs.common.Database;
import com.tcs.user.entity.User;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {

    private static final String COLUMNS =
            "id, first_name, last_name, email_id, phone_number, password, address, city, state, pincode, profile_pic, " +
            "profile_pic_mime, role, account_status, bio, interests, created_at, updated_at";

    private final Database db;

    public UserRepository(Database db) {
        this.db = db;
    }

    public User save(User user) {
        user.setUpdatedAt(LocalDateTime.now());
        if (user.getId() == null) {
            long id = db.insert(
                    "INSERT INTO users (first_name, last_name, email_id, phone_number, password, address, city, state, pincode, " +
                            "profile_pic, profile_pic_mime, role, account_status, bio, interests, created_at, updated_at) " +
                            "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    user.getFirstName(), user.getLastName(), user.getEmailId(), user.getPhoneNumber(),
                    user.getPassword(), user.getAddress(), user.getCity(), user.getState(), user.getPincode(),
                    user.getProfilePicData(), user.getProfilePicMimeType(),
                    user.getRole(), user.getAccountStatus(), user.getBio(), user.getInterests(),
                    user.getCreatedAt(), user.getUpdatedAt());
            user.setId(id);
        } else {
            db.update(
                    "UPDATE users SET first_name=?, last_name=?, email_id=?, phone_number=?, password=?, address=?, " +
                            "city=?, state=?, pincode=?, profile_pic=?, profile_pic_mime=?, role=?, account_status=?, bio=?, " +
                            "interests=?, updated_at=? WHERE id=?",
                    user.getFirstName(), user.getLastName(), user.getEmailId(), user.getPhoneNumber(),
                    user.getPassword(), user.getAddress(), user.getCity(), user.getState(), user.getPincode(),
                    user.getProfilePicData(), user.getProfilePicMimeType(),
                    user.getRole(), user.getAccountStatus(), user.getBio(), user.getInterests(),
                    user.getUpdatedAt(), user.getId());
        }
        return user;
    }

    public Optional<User> findById(Long id) {
        return db.one("SELECT " + COLUMNS + " FROM users WHERE id=?", this::map, id);
    }

    public Optional<User> findByEmailId(String emailId) {
        return db.one("SELECT " + COLUMNS + " FROM users WHERE LOWER(email_id)=LOWER(?)", this::map, emailId);
    }

    public List<User> findAll() {
        return db.list("SELECT " + COLUMNS + " FROM users ORDER BY id DESC", this::map);
    }

    public long count() {
        return db.count("SELECT COUNT(*) FROM users");
    }

    public void deleteById(Long id) {
        db.update("DELETE FROM users WHERE id=?", id);
    }

    private User map(java.sql.ResultSet rs) throws java.sql.SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setEmailId(rs.getString("email_id"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setPassword(rs.getString("password"));
        user.setAddress(rs.getString("address"));
        user.setCity(rs.getString("city"));
        user.setState(rs.getString("state"));
        user.setPincode(rs.getString("pincode"));
        user.setProfilePicData(rs.getBytes("profile_pic"));
        user.setProfilePicMimeType(rs.getString("profile_pic_mime"));
        user.setRole(rs.getString("role"));
        user.setAccountStatus(rs.getString("account_status"));
        user.setBio(rs.getString("bio"));
        user.setInterests(rs.getString("interests"));
        user.setCreatedAt(Database.dateTime(rs, "created_at"));
        user.setUpdatedAt(Database.dateTime(rs, "updated_at"));
        return user;
    }
}
