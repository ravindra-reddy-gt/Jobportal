package com.sarthakab.jobportal;

import com.sarthakab.jobportal.dto.ChatMessageDTO;
import com.sarthakab.jobportal.model.ChatMessage;
import com.sarthakab.jobportal.model.User;
import com.sarthakab.jobportal.repository.UserRepository;
import com.sarthakab.jobportal.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class ChatController {
    
    @Autowired
    private ChatService chatService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    /**
     * Convert ChatMessage entity to DTO
     */
    private ChatMessageDTO toDTO(ChatMessage msg) {
        if (msg == null) {
            return null;
        }
        
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(msg.getId());
        
        // Handle sender
        if (msg.getSender() != null) {
            dto.setSenderId(msg.getSender().getId());
            dto.setSenderName(msg.getSender().getFullName() != null ? msg.getSender().getFullName() : msg.getSender().getEmail());
            dto.setSenderEmail(msg.getSender().getEmail() != null ? msg.getSender().getEmail() : "Unknown");
        } else {
            dto.setSenderId(null);
            dto.setSenderName("Unknown");
            dto.setSenderEmail("Unknown");
        }
        
        // Handle receiver
        if (msg.getReceiver() != null) {
            dto.setReceiverId(msg.getReceiver().getId());
            dto.setReceiverName(msg.getReceiver().getFullName() != null ? msg.getReceiver().getFullName() : msg.getReceiver().getEmail());
            dto.setReceiverEmail(msg.getReceiver().getEmail() != null ? msg.getReceiver().getEmail() : "Unknown");
        } else {
            dto.setReceiverId(null);
            dto.setReceiverName("Unknown");
            dto.setReceiverEmail("Unknown");
        }
        
        dto.setMessage(msg.getMessage() != null ? msg.getMessage() : "");
        dto.setTimestamp(msg.getTimestamp());
        dto.setChatType(msg.getChatType() != null ? msg.getChatType().name() : "ADMIN_CHAT");
        dto.setIsRead(msg.getIsRead() != null ? msg.getIsRead() : false);
        return dto;
    }
    
    /**
     * HTTP GET: Load chat history between current user and another user
     */
    @GetMapping("/chat/{receiverId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getChatHistory(@PathVariable Long receiverId) {
        try {
            System.out.println("[ChatController] Loading chat history for receiverId: " + receiverId);
            
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
                System.out.println("[ChatController] Unauthorized access");
                return ResponseEntity.status(401).build();
            }
            
            User currentUser = userRepository.findByEmail(auth.getName()).orElse(null);
            if (currentUser == null) {
                System.out.println("[ChatController] Current user not found");
                return ResponseEntity.status(404).build();
            }
            
            // Validate receiver exists
            User receiver = userRepository.findById(receiverId).orElse(null);
            if (receiver == null) {
                System.out.println("[ChatController] Receiver user not found: " + receiverId);
                return ResponseEntity.status(404).build();
            }
            
            System.out.println("[ChatController] Loading conversation between " + currentUser.getId() + " and " + receiverId);
            List<ChatMessage> messages = chatService.getConversation(currentUser.getId(), receiverId);
            System.out.println("[ChatController] Found " + messages.size() + " messages");
            
            List<ChatMessageDTO> messageDTOs = messages.stream()
                .map(this::toDTO)
                .filter(dto -> dto != null)
                .collect(Collectors.toList());
            
            // Mark messages as read
            try {
                chatService.markMessagesAsRead(currentUser.getId(), receiverId);
            } catch (Exception e) {
                System.err.println("[ChatController] Error marking messages as read: " + e.getMessage());
                // Continue even if marking as read fails
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("messages", messageDTOs);
            response.put("currentUserId", currentUser.getId());
            
            System.out.println("[ChatController] Returning " + messageDTOs.size() + " messages");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("[ChatController] Error loading chat history: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * HTTP POST: Send a message (fallback for non-WebSocket clients)
     */
    @PostMapping("/chat/send")
    @ResponseBody
    public ResponseEntity<ChatMessageDTO> sendMessage(
            @RequestParam Long receiverId,
            @RequestParam String message,
            @RequestParam String chatType) {
        
        try {
            System.out.println("[ChatController] HTTP sendMessage called: receiverId=" + receiverId + ", message=" + message + ", chatType=" + chatType);
            
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
                System.out.println("[ChatController] Unauthorized HTTP send request");
                return ResponseEntity.status(401).build();
            }
            
            User sender = userRepository.findByEmail(auth.getName()).orElse(null);
            if (sender == null) {
                System.out.println("[ChatController] Sender not found: " + auth.getName());
                return ResponseEntity.status(404).build();
            }
            
            System.out.println("[ChatController] Sender found: " + sender.getId() + " (" + sender.getEmail() + ")");
            
            ChatMessage.ChatType type = ChatMessage.ChatType.valueOf(chatType);
            ChatMessage chatMessage = chatService.sendMessage(sender.getId(), receiverId, message, type);
            
            System.out.println("[ChatController] Message saved with ID: " + chatMessage.getId());
            
            // Broadcast via WebSocket
            ChatMessageDTO dto = toDTO(chatMessage);
            messagingTemplate.convertAndSend("/topic/messages/" + receiverId, dto);
            messagingTemplate.convertAndSend("/topic/messages/" + sender.getId(), dto);
            
            System.out.println("[ChatController] Message broadcasted via WebSocket");
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            System.err.println("[ChatController] Error in HTTP sendMessage: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }
    
    /**
     * WebSocket Message Handler: Handle real-time messages
     */
    @MessageMapping("/send")
    public void handleMessage(@Payload Map<String, Object> payload) {
        try {
            Long senderId = Long.valueOf(payload.get("senderId").toString());
            Long receiverId = Long.valueOf(payload.get("receiverId").toString());
            String message = payload.get("message").toString();
            String chatTypeStr = payload.get("chatType").toString();
            
            System.out.println("[ChatController] Received WebSocket message from " + senderId + " to " + receiverId + ", message: " + message + ", chatType: " + chatTypeStr);
            
            ChatMessage.ChatType chatType = ChatMessage.ChatType.valueOf(chatTypeStr);
            ChatMessage chatMessage = chatService.sendMessage(senderId, receiverId, message, chatType);
            
            System.out.println("[ChatController] WebSocket message saved with ID: " + chatMessage.getId());
            
            ChatMessageDTO dto = toDTO(chatMessage);
            
            // Send to specific receiver
            messagingTemplate.convertAndSend("/topic/messages/" + receiverId, dto);
            System.out.println("[ChatController] Sent message to receiver: " + receiverId);
            
            // Also send back to sender for confirmation
            messagingTemplate.convertAndSend("/topic/messages/" + senderId, dto);
            System.out.println("[ChatController] Sent message to sender: " + senderId);
        } catch (Exception e) {
            System.err.println("[ChatController] Error handling WebSocket message: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get chat status (can chat with HR/Admin)
     */
    @GetMapping("/chat/status")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getChatStatus() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return ResponseEntity.status(401).build();
        }
        
        User currentUser = userRepository.findByEmail(auth.getName()).orElse(null);
        if (currentUser == null) {
            return ResponseEntity.status(404).build();
        }
        
        Map<String, Object> status = new HashMap<>();
        status.put("canChatWithAdmin", chatService.canChatWithAdmin(currentUser.getId()));
        status.put("canChatWithHR", chatService.canChatWithHR(currentUser.getId()));
        status.put("isShortlisted", currentUser.isShortlisted());
        status.put("unreadCount", chatService.countUnreadMessages(currentUser.getId()));
        
        return ResponseEntity.ok(status);
    }
    
    /**
     * Get list of users for chat (HR/Admin views)
     */
    @GetMapping("/chat/users")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getChatUsers(@RequestParam(required = false) String type) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return ResponseEntity.status(401).build();
        }
        
        User currentUser = userRepository.findByEmail(auth.getName()).orElse(null);
        if (currentUser == null) {
            return ResponseEntity.status(404).build();
        }
        
        List<User> users;
        if ("shortlisted".equals(type)) {
            // For HR: show only shortlisted users
            users = chatService.getShortlistedUsers();
        } else if ("all".equals(type)) {
            // For Admin: show all regular users
            users = userRepository.findAll().stream()
                .filter(user -> user.getRoles().stream().noneMatch(role -> 
                    role.getName().equals("ROLE_EMPLOYER") || role.getName().equals("ROLE_ADMIN")))
                .collect(Collectors.toList());
        } else {
            return ResponseEntity.badRequest().build();
        }
        
        List<Map<String, Object>> userList = users.stream().map(user -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("name", user.getFullName() != null ? user.getFullName() : user.getEmail());
            userMap.put("email", user.getEmail());
            // Count unread messages FROM this user TO the current admin/HR
            long unreadFromThisUser = chatService.countUnreadMessagesFromSender(user.getId(), currentUser.getId());
            userMap.put("unreadCount", unreadFromThisUser);
            return userMap;
        }).collect(Collectors.toList());
        
        return ResponseEntity.ok(userList);
    }
    
    /**
     * Get unread count for a specific conversation
     */
    @GetMapping("/chat/unread/{senderId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUnreadCount(@PathVariable Long senderId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(String.valueOf(auth.getPrincipal()))) {
            return ResponseEntity.status(401).build();
        }
        
        User currentUser = userRepository.findByEmail(auth.getName()).orElse(null);
        if (currentUser == null) {
            return ResponseEntity.status(404).build();
        }
        
        long unreadCount = chatService.countUnreadMessagesFromSender(senderId, currentUser.getId());
        Map<String, Object> response = new HashMap<>();
        response.put("unreadCount", unreadCount);
        response.put("senderId", senderId);
        
        return ResponseEntity.ok(response);
    }
}

