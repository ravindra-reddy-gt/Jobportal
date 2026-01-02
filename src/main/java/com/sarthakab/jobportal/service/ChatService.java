package com.sarthakab.jobportal.service;

import com.sarthakab.jobportal.model.ChatMessage;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.ChatMessageRepository;
import com.sarthakab.jobportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ChatService {
    
    @Autowired
    private ChatMessageRepository chatMessageRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Send a chat message
     */
    @Transactional
    public ChatMessage sendMessage(Long senderId, Long receiverId, String message, ChatMessage.ChatType chatType) {
        System.out.println("[ChatService] sendMessage called: senderId=" + senderId + ", receiverId=" + receiverId + ", message=" + message + ", chatType=" + chatType);
        
        try {
            Optional<User> senderOpt = userRepository.findById(senderId);
            Optional<User> receiverOpt = userRepository.findById(receiverId);
            
            if (senderOpt.isEmpty() || receiverOpt.isEmpty()) {
                System.err.println("[ChatService] Sender or receiver not found: senderId=" + senderId + ", receiverId=" + receiverId);
                throw new IllegalArgumentException("Sender or receiver not found");
            }
            
            User sender = senderOpt.get();
            User receiver = receiverOpt.get();
            
            System.out.println("[ChatService] Creating ChatMessage: sender=" + sender.getEmail() + ", receiver=" + receiver.getEmail());
            
            ChatMessage chatMessage = new ChatMessage(sender, receiver, message, chatType);
            chatMessage.setTimestamp(LocalDateTime.now());
            chatMessage.setIsRead(false);
            
            System.out.println("[ChatService] Saving ChatMessage to database...");
            ChatMessage saved = chatMessageRepository.save(chatMessage);
            System.out.println("[ChatService] ChatMessage saved successfully with ID: " + saved.getId());
            
            // Flush to ensure it's written to database immediately
            chatMessageRepository.flush();
            System.out.println("[ChatService] Database flushed");
            
            return saved;
        } catch (Exception e) {
            System.err.println("[ChatService] Error in sendMessage: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    /**
     * Get conversation between two users
     */
    public List<ChatMessage> getConversation(Long userId1, Long userId2) {
        if (userId1 == null || userId2 == null) {
            System.err.println("[ChatService] Invalid user IDs: userId1=" + userId1 + ", userId2=" + userId2);
            return new java.util.ArrayList<>();
        }
        
        Optional<User> user1Opt = userRepository.findById(userId1);
        Optional<User> user2Opt = userRepository.findById(userId2);
        
        if (user1Opt.isEmpty() || user2Opt.isEmpty()) {
            System.err.println("[ChatService] Users not found: userId1=" + userId1 + ", userId2=" + userId2);
            return new java.util.ArrayList<>();
        }
        
        try {
            return chatMessageRepository.findConversationBetweenUsers(user1Opt.get(), user2Opt.get());
        } catch (Exception e) {
            System.err.println("[ChatService] Error fetching conversation: " + e.getMessage());
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }
    
    /**
     * Get conversation by chat type
     */
    public List<ChatMessage> getConversationByType(Long userId1, Long userId2, ChatMessage.ChatType chatType) {
        Optional<User> user1Opt = userRepository.findById(userId1);
        Optional<User> user2Opt = userRepository.findById(userId2);
        
        if (user1Opt.isEmpty() || user2Opt.isEmpty()) {
            throw new IllegalArgumentException("Users not found");
        }
        
        return chatMessageRepository.findConversationByType(user1Opt.get(), user2Opt.get(), chatType);
    }
    
    /**
     * Get all messages for a user
     */
    public List<ChatMessage> getAllMessagesForUser(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        return chatMessageRepository.findAllMessagesForUser(userOpt.get());
    }
    
    /**
     * Get unread messages for a user
     */
    public List<ChatMessage> getUnreadMessages(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User not found");
        }
        return chatMessageRepository.findUnreadMessagesForUser(userOpt.get());
    }
    
    /**
     * Count unread messages for a user
     */
    public long countUnreadMessages(Long userId) {
        if (userId == null) {
            return 0;
        }
        try {
            // Use the more efficient method that queries by ID directly
            return chatMessageRepository.countUnreadMessagesByReceiverId(userId);
        } catch (Exception e) {
            System.err.println("[ChatService] Error counting unread messages: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Count unread messages from a specific sender to a specific receiver
     */
    public long countUnreadMessagesFromSender(Long senderId, Long receiverId) {
        if (senderId == null || receiverId == null) {
            return 0;
        }
        try {
            return chatMessageRepository.countUnreadMessagesFromSender(senderId, receiverId);
        } catch (Exception e) {
            System.err.println("[ChatService] Error counting unread messages from sender: " + e.getMessage());
            return 0;
        }
    }
    
    /**
     * Mark messages as read
     */
    @Transactional
    public void markMessagesAsRead(Long userId, Long otherUserId) {
        if (userId == null || otherUserId == null) {
            return;
        }
        
        try {
            Optional<User> userOpt = userRepository.findById(userId);
            Optional<User> otherUserOpt = userRepository.findById(otherUserId);
            
            if (userOpt.isEmpty() || otherUserOpt.isEmpty()) {
                return;
            }
            
            List<ChatMessage> unreadMessages = chatMessageRepository.findConversationBetweenUsers(
                otherUserOpt.get(), userOpt.get()
            );
            
            unreadMessages.stream()
                .filter(msg -> msg != null && msg.getReceiver() != null && msg.getReceiver().getId() != null)
                .filter(msg -> msg.getReceiver().getId().equals(userId) && (msg.getIsRead() == null || !msg.getIsRead()))
                .forEach(msg -> {
                    try {
                        msg.setIsRead(true);
                        chatMessageRepository.save(msg);
                    } catch (Exception e) {
                        System.err.println("[ChatService] Error marking message as read: " + e.getMessage());
                    }
                });
        } catch (Exception e) {
            System.err.println("[ChatService] Error in markMessagesAsRead: " + e.getMessage());
            // Don't throw - this is not critical
        }
    }
    
    /**
     * Check if user can chat with HR (must be shortlisted)
     */
    public boolean canChatWithHR(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return false;
        }
        User user = userOpt.get();
        return user.isShortlisted();
    }
    
    /**
     * Check if user can chat with Admin (always true)
     */
    public boolean canChatWithAdmin(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        return userOpt.isPresent();
    }
    
    /**
     * Get all HR users
     */
    public List<User> getAllHRUsers() {
        return userRepository.findAll().stream()
            .filter(user -> user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_EMPLOYER")))
            .toList();
    }
    
    /**
     * Get all Admin users
     */
    public List<User> getAllAdminUsers() {
        return userRepository.findAll().stream()
            .filter(user -> user.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ADMIN")))
            .toList();
    }
    
    /**
     * Get shortlisted users (for HR chat)
     */
    public List<User> getShortlistedUsers() {
        return userRepository.findAll().stream()
            .filter(user -> user.isShortlisted() && 
                   user.getRoles().stream().noneMatch(role -> 
                       role.getName().equals("ROLE_EMPLOYER") || role.getName().equals("ROLE_ADMIN")))
            .toList();
    }
}

