package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Mentor Level Configuration Entity
 * Defines the points required for each mentor level
 * Configurable by admins in future phases
 */
@Document(collection = "mentor_levels")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorLevel {
    
    @Id
    private String id;
    
    @Indexed(unique = true)
    private Integer levelNumber; // 1 to 15
    
    private Integer minPoints; // Minimum points required for this level
    
    private Integer maxPoints; // Maximum points for this level (null for level 15)
    
    private String levelName; // e.g., "Novice Mentor", "Expert Mentor"
    
    private String description; // Description of what this level represents
    
    private String unlockedFeatures; // Comma-separated list of feature IDs
    
    @Builder.Default
    private Boolean isActive = true;
    
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    private LocalDateTime updatedAt;
}
