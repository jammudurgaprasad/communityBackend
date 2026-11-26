package com.tcs.notification.service;

import com.tcs.notification.entity.Notification;
import com.tcs.notification.repository.NotificationRepository;
import com.tcs.security.CurrentUser;
import com.tcs.exception.exception.UnauthorizedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * Persists an in-app notification. Notifications are stored in PostgreSQL
     * like every other piece of application data.
     */
    public void sendNotification(Long userId, String title, String message, String type) {
        sendNotification(userId, title, message, type, null);
    }

    public void sendNotification(Long userId, String title, String message, String type, String link) {
        if (userId == null) return;
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type != null ? type : "GENERAL");
        notification.setLink(link);
        notification.setRead(false);
        notificationRepository.save(notification);
    }

    public List<Notification> getMyNotifications() {
        return notificationRepository.findByUserId(requireUser());
    }

    public long getUnreadCount() {
        return notificationRepository.unreadCount(requireUser());
    }

    public void markAllRead() {
        notificationRepository.markAllRead(requireUser());
    }

    public void markRead(Long notificationId) {
        notificationRepository.markRead(requireUser(), notificationId);
    }

    private Long requireUser() {
        Long id = CurrentUser.getId();
        if (id == null) throw new UnauthorizedException("Please sign in to continue");
        return id;
    }
}
