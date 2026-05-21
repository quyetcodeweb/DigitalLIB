package app.com.thuvienso.service;

import app.com.thuvienso.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {
    void notifyUser(String username, String title, String message);

    Page<Notification> getMyNotifications(String username, Pageable pageable);

    long countUnread(String username);

    void markAllRead(String username);
}
