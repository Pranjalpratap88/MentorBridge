package com.myanatomy.sandboxpro.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Mentor Level Configuration Entity
 * Defines the points required for each mentor level
 * Configurable by admins in future phases
 */
@Entity
@Table(name = "mentor_levels")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MentorLevel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private Integer levelNumber; // 1 to 15
    
    @Column(nullable = false)
    private Integer minPoints; // Minimum points required for this level
    
    @Column(nullable = false)
    private Integer maxPoints; // Maximum points for this level (null for level 15)
    
    @Column(nullable = false)
    private String levelName; // e.g., "Novice Mentor", "Expert Mentor"
    
    @Column(columnDefinition = "TEXT")
    private String description; // Description of what this level represents
    
    @Column(columnDefinition = "TEXT")
    private String unlockedFeatures; // Comma-separated list of feature IDs
    
    @Builder.Default
    private Boolean isActive = true;
    
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    
    private LocalDateTime updatedAt;
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
