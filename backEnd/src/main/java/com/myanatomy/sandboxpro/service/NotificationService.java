package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.NotificationDto;
import com.myanatomy.sandboxpro.exception.AppException;
import com.myanatomy.sandboxpro.model.Notification;
import com.myanatomy.sandboxpro.model.Notification.NotificationType;
import com.myanatomy.sandboxpro.model.User;
import com.myanatomy.sandboxpro.repository.NotificationRepository;
import com.myanatomy.sandboxpro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    // ── Create helpers (called from QueryServiceImpl) ─────────────────────────

    @Transactional
    public void createPrivateQueryNotification(String recipientId, String actorId, String queryId, String queryTitle) {
        User actor = userRepository.findById(actorId).orElse(null);
        String actorName = actor != null ? actor.getFullName() : "Someone";
        
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .actorId(actorId)
                .type(NotificationType.PRIVATE_QUERY_RECEIVED)
                .title("New private query from " + actorName)
                .message(actorName + " sent you a private query: \"" + truncate(queryTitle, 80) + "\"")
                .actionUrl("/query/" + queryId)
                .relatedQueryId(queryId)
                .build();
        notificationRepository.save(n);
        log.info("Private query notification created for user {}", recipientId);
    }

    @Transactional
    public void createResponseNotification(String recipientId, String actorId, String queryId, String queryTitle) {
        User actor = userRepository.findById(actorId).orElse(null);
        String actorName = actor != null ? actor.getFullName() : "Someone";
        
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .actorId(actorId)
                .type(NotificationType.QUERY_RESPONSE_RECEIVED)
                .title(actorName + " responded to your query")
                .message("\"" + truncate(queryTitle, 80) + "\" received a new response.")
                .actionUrl("/query/" + queryId)
                .relatedQueryId(queryId)
                .build();
        notificationRepository.save(n);
    }

    @Transactional
    public void createBestAnswerNotification(String recipientId, String actorId, String queryId, String queryTitle) {
        User actor = userRepository.findById(actorId).orElse(null);
        String actorName = actor != null ? actor.getFullName() : "Someone";
        
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .actorId(actorId)
                .type(NotificationType.BEST_ANSWER_MARKED)
                .title("Your answer was marked as best!")
                .message(actorName + " marked your response as the best answer for \"" + truncate(queryTitle, 80) + "\"")
                .actionUrl("/query/" + queryId)
                .relatedQueryId(queryId)
                .build();
        notificationRepository.save(n);
    }

    @Transactional
    public void createQueryAssignedNotification(String recipientId, String actorId, String queryId, String queryTitle) {
        User actor = userRepository.findById(actorId).orElse(null);
        String actorName = actor != null ? actor.getFullName() : "Someone";
        
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .actorId(actorId)
                .type(NotificationType.QUERY_ASSIGNED)
                .title("A query was assigned to you")
                .message(actorName + " assigned a query to you: \"" + truncate(queryTitle, 80) + "\"")
                .actionUrl("/query/" + queryId)
                .relatedQueryId(queryId)
                .build();
        notificationRepository.save(n);
    }

    @Transactional
    public void createResumeReviewNotification(String recipientId, String actorId, String resumeId, String resumeTitle) {
        User actor = userRepository.findById(actorId).orElse(null);
        String actorName = actor != null ? actor.getFullName() : "Someone";
        
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .actorId(actorId)
                .type(NotificationType.QUERY_RESPONSE_RECEIVED) // reuse type for now
                .title(actorName + " reviewed your resume")
                .message("\"" + truncate(resumeTitle, 80) + "\" received a new review from " + actorName)
                .actionUrl("/resume")
                .relatedQueryId(resumeId)
                .build();
        notificationRepository.save(n);
    }

    @Transactional
    public void createConnectionRequestNotification(String recipientId, String actorId) {
        User actor = userRepository.findById(actorId).orElse(null);
        String actorName = actor != null ? actor.getFullName() : "Someone";
        
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .actorId(actorId)
                .type(NotificationType.QUERY_ASSIGNED)
                .title(actorName + " wants to connect")
                .message(actorName + " sent you a connection request")
                .actionUrl("/connections")
                .build();
        notificationRepository.save(n);
    }

    @Transactional
    public void createConnectionAcceptedNotification(String recipientId, String actorId) {
        User actor = userRepository.findById(actorId).orElse(null);
        String actorName = actor != null ? actor.getFullName() : "Someone";
        
        Notification n = Notification.builder()
                .recipientId(recipientId)
                .actorId(actorId)
                .type(NotificationType.QUERY_ASSIGNED)
                .title(actorName + " accepted your request")
                .message("You are now connected with " + actorName + ". You can now message each other.")
                .actionUrl("/messages")
                .build();
        notificationRepository.save(n);
    }

    // ── Read operations ───────────────────────────────────────────────────────

    public List<NotificationDto> getNotificationsForUser(String username) {
        User user = findUser(username);
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<NotificationDto> getUnreadNotifications(String username) {
        User user = findUser(username);
        return notificationRepository.findByRecipientIdAndIsReadFalseOrderByCreatedAtDesc(user.getId())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public long getUnreadCount(String username) {
        User user = findUser(username);
        return notificationRepository.countByRecipientIdAndIsReadFalse(user.getId());
    }

    @Transactional
    public void markAsRead(String notificationId, String username) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new AppException("Notification not found", HttpStatus.NOT_FOUND));
        
        User user = findUser(username);
        if (!n.getRecipientId().equals(user.getId())) {
            throw new AppException("Access denied", HttpStatus.FORBIDDEN);
        }
        n.setIsRead(true);
        notificationRepository.save(n);
    }

    @Transactional
    public void markAllAsRead(String username) {
        User user = findUser(username);
        List<Notification> unreadNotifications = notificationRepository.findByRecipientIdAndIsReadFalse(user.getId());
        for (Notification n : unreadNotifications) {
            n.setIsRead(true);
            notificationRepository.save(n);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
    }

    private NotificationDto toDto(Notification n) {
        // Fetch actor details if actor ID exists
        User actor = null;
        if (n.getActorId() != null) {
            actor = userRepository.findById(n.getActorId()).orElse(null);
        }
        
        return NotificationDto.builder()
                .id(n.getId())
                .type(n.getType())
                .title(n.getTitle())
                .message(n.getMessage())
                .actionUrl(n.getActionUrl())
                .relatedQueryId(n.getRelatedQueryId())
                .isRead(n.getIsRead())
                .createdAt(n.getCreatedAt())
                .actorId(n.getActorId())
                .actorName(actor != null ? actor.getFullName() : null)
                .actorProfilePicture(actor != null ? actor.getProfilePicture() : null)
                .build();
    }
}
