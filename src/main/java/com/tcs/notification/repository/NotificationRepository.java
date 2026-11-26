package com.tcs.notification.repository;

import com.tcs.common.Database;
import com.tcs.notification.entity.Notification;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class NotificationRepository {

    private final Database db;

    public NotificationRepository(Database db) {
        this.db = db;
    }

    public Notification save(Notification notification) {
        long id = db.insert(
                "INSERT INTO notifications (user_id, title, message, notification_type, link, is_read, created_at) VALUES (?,?,?,?,?,?,?)",
                notification.getUserId(), notification.getTitle(), notification.getMessage(), notification.getType(),
                notification.getLink(), notification.isRead(), notification.getCreatedAt());
        notification.setId(id);
        return notification;
    }

    public List<Notification> findByUserId(Long userId) {
        return db.list("SELECT * FROM notifications WHERE user_id=? ORDER BY id DESC", this::map, userId);
    }

    public void markAllRead(Long userId) {
        db.update("UPDATE notifications SET is_read=TRUE WHERE user_id=?", userId);
    }

    public void markRead(Long userId, Long notificationId) {
        db.update("UPDATE notifications SET is_read=TRUE WHERE user_id=? AND id=?", userId, notificationId);
    }

    public long unreadCount(Long userId) {
        return db.count("SELECT COUNT(*) FROM notifications WHERE user_id=? AND is_read=FALSE", userId);
    }

    private Notification map(ResultSet rs) throws SQLException {
        Notification notification = new Notification();
        notification.setId(rs.getLong("id"));
        notification.setUserId(Database.longValue(rs, "user_id"));
        notification.setTitle(rs.getString("title"));
        notification.setMessage(rs.getString("message"));
        notification.setType(rs.getString("notification_type"));
        notification.setLink(rs.getString("link"));
        notification.setRead(rs.getBoolean("is_read"));
        notification.setCreatedAt(Database.dateTime(rs, "created_at"));
        return notification;
    }
}
