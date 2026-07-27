package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tracks mentor activities for point calculation
 * Used for daily active bonus and activity history
 */
@Document(collection = "mentor_activities")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorActivity {
    
    @Id
    private String id;
    
    @Indexed
    private String mentorId;  // Reference to User
    
    @Indexed
    private ActivityType activityType;
    
    private Integer pointsEarned;
    
    @Indexed
    private LocalDate activityDate;
    
    // Reference to related entity (query, resume, etc.)
    private String relatedEntityId;
    
    private String description;
    
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    public enum ActivityType {
        QUERY_ANSWERED,         // +5 points
        RESPONSE_LIKED,         // +5 points
        BEST_ANSWER,            // +10 points
        RESUME_REVIEWED,        // +10 points
        HELPFUL_FEEDBACK,       // +5 points
        DAILY_ACTIVE_BONUS      // +2 points
    }
}
