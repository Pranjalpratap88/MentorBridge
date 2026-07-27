package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDateTime;

@Document(collection = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    private String id;

    // The user who receives this notification
    @Indexed
    private String recipientId;  // Reference to User

    // The user who triggered the action (nullable for system notifications)
    private String actorId;  // Reference to User

    @Indexed
    private NotificationType type;

    private String title;

    private String message;

    // Optional link to the related entity (e.g. /query/42)
    private String actionUrl;

    // Related query id (if applicable)
    private String relatedQueryId;

    @Builder.Default
    private Boolean isRead = false;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    public enum NotificationType {
        PRIVATE_QUERY_RECEIVED,   // Someone sent you a private query
        QUERY_RESPONSE_RECEIVED,  // Your query got a response
        BEST_ANSWER_MARKED,       // Your response was marked best answer
        QUERY_ASSIGNED,           // A query was assigned/resent to you
        SYSTEM                    // Generic system notification
    }
}
