package com.myanatomy.sandboxpro.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Tracks mentor activities for point calculation
 * Used for daily active bonus and activity history
 */
@Entity
@Table(name = "mentor_activities")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorActivity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentor_id", nullable = false)
    private User mentor;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType activityType;
    
    @Column(nullable = false)
    private Integer pointsEarned;
    
    @Column(nullable = false)
    private LocalDate activityDate;
    
    // Reference to related entity (query, resume, etc.)
    private Long relatedEntityId;
    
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
