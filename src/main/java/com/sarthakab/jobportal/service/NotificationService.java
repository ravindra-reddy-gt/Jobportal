package com.sarthakab.jobportal.service;

import com.sarthakab.jobportal.model.Notification;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.NotificationRepository;
import com.sarthakab.jobportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for managing notifications
 * Handles creation, retrieval, and marking notifications as read
 */
@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Create a notification for a specific user
     */
    @Transactional
    public Notification createNotificationForUser(User user, String message, String iconType, String relatedEntityType, Long relatedEntityId) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setReceiverRole("USER");
        notification.setMessage(message);
        notification.setIconType(iconType);
        notification.setIsRead(false);
        notification.setTimestamp(LocalDateTime.now());
        notification.setRelatedEntityType(relatedEntityType);
        notification.setRelatedEntityId(relatedEntityId);
        return notificationRepository.save(notification);
    }

    /**
     * Create a notification for all users (broadcast)
     */
    @Transactional
    public void createNotificationForAllUsers(String message, String iconType, String relatedEntityType, Long relatedEntityId) {
        List<User> allUsers = userRepository.findAll();
        for (User user : allUsers) {
            // Only send to regular users, not HR/Admin
            if (user.getRoles().stream().noneMatch(role -> 
                role.getName().equals("ROLE_EMPLOYER") || role.getName().equals("ROLE_ADMIN"))) {
                createNotificationForUser(user, message, iconType, relatedEntityType, relatedEntityId);
            }
        }
    }

    /**
     * Create a notification for a specific HR user
     */
    @Transactional
    public Notification createNotificationForHR(User hrUser, String message, String iconType, String relatedEntityType, Long relatedEntityId) {
        Notification notification = new Notification();
        notification.setUser(hrUser);
        notification.setReceiverRole("HR");
        notification.setMessage(message);
        notification.setIconType(iconType);
        notification.setIsRead(false);
        notification.setTimestamp(LocalDateTime.now());
        notification.setRelatedEntityType(relatedEntityType);
        notification.setRelatedEntityId(relatedEntityId);
        return notificationRepository.save(notification);
    }

    /**
     * Create a notification for all HR users (broadcast)
     */
    @Transactional
    public void createNotificationForAllHRs(String message, String iconType, String relatedEntityType, Long relatedEntityId) {
        List<User> allUsers = userRepository.findAll();
        for (User user : allUsers) {
            // Only send to HR/Admin users
            if (user.getRoles().stream().anyMatch(role -> 
                role.getName().equals("ROLE_EMPLOYER") || role.getName().equals("ROLE_ADMIN"))) {
                createNotificationForHR(user, message, iconType, relatedEntityType, relatedEntityId);
            }
        }
    }

    /**
     * Get all notifications for a user
     */
    public List<Notification> getNotificationsForUser(User user) {
        return notificationRepository.findByUserOrderByTimestampDesc(user);
    }

    /**
     * Get unread notifications for a user
     */
    public List<Notification> getUnreadNotificationsForUser(User user) {
        return notificationRepository.findByUserAndIsReadFalseOrderByTimestampDesc(user);
    }

    /**
     * Get unread notification count for a user
     */
    public long getUnreadNotificationCount(User user) {
        return notificationRepository.countByUserAndIsReadFalse(user);
    }

    /**
     * Get unread notification count for HR role
     */
    public long getUnreadNotificationCountForHR(User hrUser) {
        return notificationRepository.countByUserAndIsReadFalse(hrUser);
    }

    /**
     * Mark notification as read
     */
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.markAsRead(notificationId);
    }

    /**
     * Mark all notifications as read for a user
     */
    @Transactional
    public void markAllAsReadForUser(User user) {
        notificationRepository.markAllAsReadForUser(user);
    }

    /**
     * Delete a notification
     */
    @Transactional
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }
}

