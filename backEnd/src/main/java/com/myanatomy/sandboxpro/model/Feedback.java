package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDateTime;

@Document(collection = "feedback")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Feedback {
    @Id
    private String id;

    @Indexed
    private String userId;  // Reference to User (optional)

    private String name;

    @Indexed
    private String email;

    private String message;

    private Integer rating; // 1-5 stars

    @Indexed
    private FeedbackCategory category;

    @Builder.Default
    private Boolean isReviewed = false;

    private String adminNotes;

    private String adminResponse; // Public response sent back to user

    private String respondedById;  // Reference to User (admin)

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime reviewedAt;
    private LocalDateTime respondedAt;

    public enum FeedbackCategory {
        GENERAL,
        BUG_REPORT,
        FEATURE_REQUEST,
        UI_UX,
        PERFORMANCE,
        CONTENT,
        OTHER
    }
}
