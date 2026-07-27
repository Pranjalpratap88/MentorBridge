package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.ConnectionDto;
import com.myanatomy.sandboxpro.dto.ConversationDto;
import com.myanatomy.sandboxpro.dto.MessageDto;
import com.myanatomy.sandboxpro.exception.AppException;
import com.myanatomy.sandboxpro.model.Connection;
import com.myanatomy.sandboxpro.model.Connection.ConnectionStatus;
import com.myanatomy.sandboxpro.model.Message;
import com.myanatomy.sandboxpro.model.User;
import com.myanatomy.sandboxpro.repository.ConnectionRepository;
import com.myanatomy.sandboxpro.repository.MessageRepository;
import com.myanatomy.sandboxpro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConnectionService {

    private final ConnectionRepository connectionRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    // ── Connection management ─────────────────────────────────────────────────

    @Transactional
    public ConnectionDto sendRequest(String receiverId, String requesterUsername) {
        User requester = findUser(requesterUsername);
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        if (requester.getId().equals(receiverId))
            throw new AppException("You cannot connect with yourself", HttpStatus.BAD_REQUEST);

        Optional<Connection> existing = connectionRepository.findBetween(requester.getId(), receiver.getId());
        if (existing.isPresent()) {
            ConnectionStatus s = existing.get().getStatus();
            if (s == ConnectionStatus.ACCEPTED) throw new AppException("Already connected", HttpStatus.CONFLICT);
            if (s == ConnectionStatus.PENDING)  throw new AppException("Request already sent", HttpStatus.CONFLICT);
            if (s == ConnectionStatus.REJECTED || s == ConnectionStatus.WITHDRAWN) {
                // Allow re-sending
                Connection c = existing.get();
                c.setRequesterId(requester.getId());
                c.setReceiverId(receiver.getId());
                c.setStatus(ConnectionStatus.PENDING);
                Connection saved = connectionRepository.save(c);
                notificationService.createConnectionRequestNotification(receiver.getId(), requester.getId());
                return toDto(saved);
            }
        }

        Connection c = Connection.builder()
                .requesterId(requester.getId())
                .receiverId(receiver.getId())
                .status(ConnectionStatus.PENDING)
                .build();
        Connection saved = connectionRepository.save(c);
        notificationService.createConnectionRequestNotification(receiver.getId(), requester.getId());
        log.info("{} sent connection request to {}", requesterUsername, receiver.getUsername());
        return toDto(saved);
    }

    @Transactional
    public ConnectionDto respondToRequest(String connectionId, boolean accept, String receiverUsername) {
        Connection c = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new AppException("Connection request not found", HttpStatus.NOT_FOUND));

        User receiver = userRepository.findById(c.getReceiverId())
                .orElseThrow(() -> new AppException("Receiver not found", HttpStatus.NOT_FOUND));

        if (!receiver.getUsername().equals(receiverUsername))
            throw new AppException("Access denied", HttpStatus.FORBIDDEN);

        if (c.getStatus() != ConnectionStatus.PENDING)
            throw new AppException("Request is no longer pending", HttpStatus.BAD_REQUEST);

        c.setStatus(accept ? ConnectionStatus.ACCEPTED : ConnectionStatus.REJECTED);
        Connection saved = connectionRepository.save(c);

        if (accept) {
            notificationService.createConnectionAcceptedNotification(c.getRequesterId(), c.getReceiverId());
            log.info("{} accepted connection from requester ID: {}", receiverUsername, c.getRequesterId());
        }
        return toDto(saved);
    }

    @Transactional
    public void withdrawRequest(String connectionId, String requesterUsername) {
        Connection c = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new AppException("Connection not found", HttpStatus.NOT_FOUND));

        User requester = userRepository.findById(c.getRequesterId())
                .orElseThrow(() -> new AppException("Requester not found", HttpStatus.NOT_FOUND));

        if (!requester.getUsername().equals(requesterUsername))
            throw new AppException("Access denied", HttpStatus.FORBIDDEN);

        c.setStatus(ConnectionStatus.WITHDRAWN);
        connectionRepository.save(c);
    }

    @Transactional
    public void removeConnection(String connectionId, String username) {
        Connection c = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new AppException("Connection not found", HttpStatus.NOT_FOUND));

        User user = findUser(username);
        boolean isParty = c.getRequesterId().equals(user.getId()) ||
                          c.getReceiverId().equals(user.getId());
        if (!isParty) throw new AppException("Access denied", HttpStatus.FORBIDDEN);

        connectionRepository.delete(c);
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public List<ConnectionDto> getMyConnections(String username) {
        User user = findUser(username);
        return connectionRepository.findAcceptedConnections(user.getId())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<ConnectionDto> getPendingReceived(String username) {
        User user = findUser(username);
        return connectionRepository.findByReceiverIdAndStatusOrderByCreatedAtDesc(user.getId(), ConnectionStatus.PENDING)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<ConnectionDto> getPendingSent(String username) {
        User user = findUser(username);
        return connectionRepository.findByRequesterIdAndStatusOrderByCreatedAtDesc(user.getId(), ConnectionStatus.PENDING)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /** Returns the connection status between the current user and another user */
    public String getConnectionStatus(String otherUserId, String username) {
        User me = findUser(username);
        User other = userRepository.findById(otherUserId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        return connectionRepository.findBetween(me.getId(), other.getId())
                .map(c -> c.getStatus().name())
                .orElse("NONE");
    }

    // ── Messaging ─────────────────────────────────────────────────────────────

    @Transactional
    public MessageDto sendMessage(String receiverId, String content, String senderUsername) {
        User sender = findUser(senderUsername);
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        // Enforce: must be connected to message
        Connection conn = connectionRepository.findBetween(sender.getId(), receiver.getId())
                .orElseThrow(() -> new AppException("You must be connected to send messages", HttpStatus.FORBIDDEN));
        if (conn.getStatus() != ConnectionStatus.ACCEPTED)
            throw new AppException("You must be connected to send messages", HttpStatus.FORBIDDEN);

        if (content == null || content.isBlank())
            throw new AppException("Message cannot be empty", HttpStatus.BAD_REQUEST);

        Message msg = Message.builder()
                .senderId(sender.getId())
                .receiverId(receiver.getId())
                .content(content.trim())
                .build();
        return toMessageDto(messageRepository.save(msg));
    }

    public List<MessageDto> getConversation(String partnerId, String username) {
        User me = findUser(username);
        User partner = userRepository.findById(partnerId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        // Must be connected
        Connection conn = connectionRepository.findBetween(me.getId(), partner.getId())
                .orElseThrow(() -> new AppException("Not connected", HttpStatus.FORBIDDEN));
        if (conn.getStatus() != ConnectionStatus.ACCEPTED)
            throw new AppException("Not connected", HttpStatus.FORBIDDEN);

        // Mark messages from partner as read
        List<Message> unreadMessages = messageRepository.findBySenderIdAndReceiverIdAndIsReadFalse(partner.getId(), me.getId());
        for (Message msg : unreadMessages) {
            msg.setIsRead(true);
            msg.setReadAt(java.time.LocalDateTime.now());
        }
        if (!unreadMessages.isEmpty()) {
            messageRepository.saveAll(unreadMessages);
        }

        return messageRepository.findConversation(me.getId(), partner.getId())
                .stream().map(this::toMessageDto).collect(Collectors.toList());
    }

    public List<ConversationDto> getInbox(String username) {
        User me = findUser(username);
        
        // Get all accepted connections
        List<Connection> connections = connectionRepository.findAcceptedConnections(me.getId());
        
        List<ConversationDto> conversations = new java.util.ArrayList<>();
        
        for (Connection conn : connections) {
            // Determine partner ID
            String partnerId = conn.getRequesterId().equals(me.getId()) 
                    ? conn.getReceiverId() 
                    : conn.getRequesterId();
            
            User partner = userRepository.findById(partnerId).orElse(null);
            if (partner == null) continue;
            
            // Get all messages between me and partner
            List<Message> messages = messageRepository.findConversation(me.getId(), partnerId);
            if (messages.isEmpty()) continue;
            
            // Get latest message
            Message latestMsg = messages.get(messages.size() - 1);
            
            // Count unread
            long unread = messageRepository.countBySenderIdAndReceiverIdAndIsReadFalse(partnerId, me.getId());
            
            ConversationDto dto = ConversationDto.builder()
                    .partnerId(partner.getId())
                    .partnerName(partner.getFullName())
                    .partnerRole(partner.getUserRole() != null ? partner.getUserRole().name() : null)
                    .partnerProfilePicture(partner.getProfilePicture())
                    .partnerCompany(partner.getCurrentCompany())
                    .lastMessage(latestMsg.getContent())
                    .lastMessageAt(latestMsg.getSentAt())
                    .unreadCount(unread)
                    .build();
            
            conversations.add(dto);
        }
        
        return conversations;
    }

    public long getUnreadMessageCount(String username) {
        User me = findUser(username);
        return messageRepository.countByReceiverIdAndIsReadFalse(me.getId());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
    }

    private ConnectionDto toDto(Connection c) {
        // Fetch requester and receiver details
        User requester = userRepository.findById(c.getRequesterId()).orElse(null);
        User receiver = userRepository.findById(c.getReceiverId()).orElse(null);
        
        return ConnectionDto.builder()
                .id(c.getId())
                .requesterId(requester != null ? requester.getId() : null)
                .requesterName(requester != null ? requester.getFullName() : null)
                .requesterRole(requester != null && requester.getUserRole() != null ? requester.getUserRole().name() : null)
                .requesterProfilePicture(requester != null ? requester.getProfilePicture() : null)
                .requesterCollege(requester != null ? requester.getCollege() : null)
                .requesterCompany(requester != null ? requester.getCurrentCompany() : null)
                .receiverId(receiver != null ? receiver.getId() : null)
                .receiverName(receiver != null ? receiver.getFullName() : null)
                .receiverRole(receiver != null && receiver.getUserRole() != null ? receiver.getUserRole().name() : null)
                .receiverProfilePicture(receiver != null ? receiver.getProfilePicture() : null)
                .receiverCollege(receiver != null ? receiver.getCollege() : null)
                .receiverCompany(receiver != null ? receiver.getCurrentCompany() : null)
                .status(c.getStatus())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

    private MessageDto toMessageDto(Message m) {
        // Fetch sender and receiver details
        User sender = userRepository.findById(m.getSenderId()).orElse(null);
        User receiver = userRepository.findById(m.getReceiverId()).orElse(null);
        
        return MessageDto.builder()
                .id(m.getId())
                .senderId(sender != null ? sender.getId() : null)
                .senderName(sender != null ? sender.getFullName() : null)
                .senderProfilePicture(sender != null ? sender.getProfilePicture() : null)
                .receiverId(receiver != null ? receiver.getId() : null)
                .receiverName(receiver != null ? receiver.getFullName() : null)
                .receiverProfilePicture(receiver != null ? receiver.getProfilePicture() : null)
                .content(m.getContent())
                .isRead(m.getIsRead())
                .sentAt(m.getSentAt())
                .readAt(m.getReadAt())
                .build();
    }
}
