package com.sarthakab.jobportal.repository;

import com.sarthakab.jobportal.model.Notification;
import com.sarthakab.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Notification entity
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    /**
     * Find all notifications for a specific user
     */
    List<Notification> findByUserOrderByTimestampDesc(User user);
    
    /**
     * Find all notifications for a specific role (HR or USER)
     */
    List<Notification> findByReceiverRoleOrderByTimestampDesc(String receiverRole);
    
    /**
     * Find unread notifications for a specific user
     */
    List<Notification> findByUserAndIsReadFalseOrderByTimestampDesc(User user);
    
    /**
     * Find unread notifications for a specific role
     */
    List<Notification> findByReceiverRoleAndIsReadFalseOrderByTimestampDesc(String receiverRole);
    
    /**
     * Count unread notifications for a specific user
     */
    long countByUserAndIsReadFalse(User user);
    
    /**
     * Count unread notifications for a specific role
     */
    long countByReceiverRoleAndIsReadFalse(String receiverRole);
    
    /**
     * Mark all notifications as read for a specific user
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user = :user AND n.isRead = false")
    void markAllAsReadForUser(@Param("user") User user);
    
    /**
     * Mark a specific notification as read
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.id = :id")
    void markAsRead(@Param("id") Long id);
}

