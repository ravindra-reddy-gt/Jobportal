package com.sarthakab.jobportal.repository;

import com.sarthakab.jobportal.model.ChatMessage;
import com.sarthakab.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    /**
     * Find all messages between two users, ordered by timestamp
     */
    @Query("SELECT m FROM ChatMessage m WHERE " +
           "(m.sender = :user1 AND m.receiver = :user2) OR " +
           "(m.sender = :user2 AND m.receiver = :user1) " +
           "ORDER BY m.timestamp ASC")
    List<ChatMessage> findConversationBetweenUsers(@Param("user1") User user1, @Param("user2") User user2);
    
    /**
     * Find all messages for a specific user (as sender or receiver)
     */
    @Query("SELECT m FROM ChatMessage m WHERE m.sender = :user OR m.receiver = :user ORDER BY m.timestamp DESC")
    List<ChatMessage> findAllMessagesForUser(@Param("user") User user);
    
    /**
     * Find unread messages for a user
     */
    @Query("SELECT m FROM ChatMessage m WHERE m.receiver = :user AND m.isRead = false ORDER BY m.timestamp DESC")
    List<ChatMessage> findUnreadMessagesForUser(@Param("user") User user);
    
    /**
     * Count unread messages for a user
     */
    @Query("SELECT COUNT(m) FROM ChatMessage m WHERE m.receiver = :user AND m.isRead = false")
    long countUnreadMessagesForUser(@Param("user") User user);
    
    /**
     * Count unread messages for a user by ID (more efficient)
     */
    @Query("SELECT COUNT(m) FROM ChatMessage m WHERE m.receiver.id = :userId AND m.isRead = false")
    long countUnreadMessagesByReceiverId(@Param("userId") Long userId);
    
    /**
     * Count unread messages from a specific sender to a specific receiver
     */
    @Query("SELECT COUNT(m) FROM ChatMessage m WHERE m.sender.id = :senderId AND m.receiver.id = :receiverId AND m.isRead = false")
    long countUnreadMessagesFromSender(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);
    
    /**
     * Find messages by chat type
     */
    List<ChatMessage> findByChatTypeOrderByTimestampAsc(ChatMessage.ChatType chatType);
    
    /**
     * Find messages between two users with specific chat type
     */
    @Query("SELECT m FROM ChatMessage m WHERE " +
           "((m.sender = :user1 AND m.receiver = :user2) OR (m.sender = :user2 AND m.receiver = :user1)) " +
           "AND m.chatType = :chatType " +
           "ORDER BY m.timestamp ASC")
    List<ChatMessage> findConversationByType(
        @Param("user1") User user1, 
        @Param("user2") User user2, 
        @Param("chatType") ChatMessage.ChatType chatType
    );
}

