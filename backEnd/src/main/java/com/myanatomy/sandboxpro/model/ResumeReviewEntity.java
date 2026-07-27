package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDateTime;

@Document(collection = "resume_reviews")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeReviewEntity {

    @Id
    private String id;

    @Indexed
    private String resumeId;  // Reference to Resume

    @Indexed
    private String reviewerId;  // Reference to User

    private String overallFeedback;

    // Structured feedback sections
    private String strengthsFeedback;

    private String improvementsFeedback;

    private String formattingFeedback;

    private String contentFeedback;

    // Rating 1-5
    private Integer rating;

    @Indexed
    @Builder.Default
    private ReviewStatus status = ReviewStatus.SUBMITTED;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    // Note: comments will be stored in separate collection
    // Use commentIds or query comments separately

    public enum ReviewStatus {
        SUBMITTED, ACKNOWLEDGED
    }
}
