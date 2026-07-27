package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    private String password;

    @Indexed(unique = true)
    private String email;

    private String fullName;

    // Role-based fields
    @Indexed
    private UserRole userRole; // STUDENT, SENIOR_STUDENT, ALUMNI, MENTOR

    // Student/Senior Student fields
    @Indexed
    private String college;
    private String graduationYear;
    private String degree;
    private String branch;

    // Alumni specific fields
    private String currentCompany;
    private String currentPosition;
    private String workExperience; // in years
    private String industry;
    private String linkedinProfile;
    private String achievements;

    // Common fields - embedded as list
    private Set<Role> roles; // System roles (ADMIN, USER, etc.)

    // Reputation system (DEPRECATED - kept for backward compatibility, will be removed in future)
    @Builder.Default
    private Integer reputationPoints = 0;
    
    // Mentor Level System (Phase 2) - Only for SENIOR_STUDENT and ALUMNI
    @Builder.Default
    private Integer mentorPoints = 0; // Current mentor points
    
    @Builder.Default
    private Integer mentorLevel = 1; // Current mentor level (1-15)
    
    private LocalDateTime lastActiveDate; // For daily active bonus tracking
    
    private String profilePicture;
    private String bio;
    private String oauthProvider; // "google", "github", or null for local

    // Account verification
    @Builder.Default
    private Boolean emailVerified = false;
    private String emailVerificationToken;
    private LocalDateTime emailVerificationExpiry;

    // Password reset
    private String passwordResetToken;
    private LocalDateTime passwordResetExpiry;

    // Account status
    @Builder.Default
    private Boolean accountEnabled = true;
    @Builder.Default
    private Boolean accountLocked = false;

    // Timestamps
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;
}