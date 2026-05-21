package app.com.thuvienso.service.impl;

import app.com.thuvienso.entity.Notification;
import app.com.thuvienso.entity.User;
import app.com.thuvienso.exception.ResourceNotFoundException;
import app.com.thuvienso.repository.NotificationRepository;
import app.com.thuvienso.repository.UserRepository;
import app.com.thuvienso.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public void notifyUser(String username, String title, String message) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReadFlag(false);
        notificationRepository.save(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Notification> getMyNotifications(String username, Pageable pageable) {
        return notificationRepository.findByUserUsernameOrderByCreatedAtDesc(username, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(String username) {
        return notificationRepository.countByUserUsernameAndReadFlagFalse(username);
    }

    @Override
    public void markAllRead(String username) {
        notificationRepository.findByUserUsernameOrderByCreatedAtDesc(username, Pageable.unpaged())
                .forEach(notification -> notification.setReadFlag(true));
    }
}
