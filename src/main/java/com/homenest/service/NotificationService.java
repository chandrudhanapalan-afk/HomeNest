package com.homenest.service;

import com.homenest.entity.Notification;
import com.homenest.entity.User;
import com.homenest.repository.NotificationRepository;
import com.homenest.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public Notification createNotification(
            String email, String message) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message);
        notification.setIsRead(false);

        return notificationRepository.save(notification);
    }

    public List<Notification> getNotifications(String email) {
        return notificationRepository
                .findByUser_EmailOrderByCreatedAtDesc(email);
    }

    public Notification markAsRead(
            Long notificationId, String email) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        if (!notification.getUser().getEmail().equals(email)) {
            throw new RuntimeException(
                    "You cannot access this notification");
        }

        notification.setIsRead(true);

        return notificationRepository.save(notification);
    }
}