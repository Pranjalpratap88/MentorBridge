package com.myanatomy.sandboxpro.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ResumeCommentDto {
    private String id;
    private String reviewId;
    private String authorId;
    private String authorName;
    private String authorRole;
    private String authorProfilePicture;
    private String content;
    private LocalDateTime createdAt;
}
