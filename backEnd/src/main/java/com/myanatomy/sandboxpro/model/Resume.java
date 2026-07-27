package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDateTime;

@Document(collection = "resumes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resume {

    @Id
    private String id;

    @Indexed
    private String ownerId;  // Reference to User

    private String originalFileName;

    private String storedFileName; // UUID-based name on disk

    private String filePath;

    private Long fileSizeBytes;

    private String title; // user-given label e.g. "Software Engineer Resume v2"

    @Indexed
    @Builder.Default
    private ResumeStatus status = ResumeStatus.ACTIVE;

    // Visibility: who can see this resume for review
    // Stored as comma-separated roles: SENIOR_STUDENT,ALUMNI or PRIVATE
    @Builder.Default
    private String visibleToRoles = "ALUMNI"; // default: alumni only

    // Specific users allowed to review (comma-separated user IDs, optional)
    private String visibleToUserIds;

    @Builder.Default
    private Boolean reviewRequestOpen = false; // true = actively seeking reviews

    private String reviewNote; // message to reviewers

    @Builder.Default
    private LocalDateTime uploadedAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    // Note: reviews will be stored in separate collection
    // Use reviewIds or query reviews separately

    public enum ResumeStatus {
        ACTIVE, ARCHIVED, DELETED
    }
}
