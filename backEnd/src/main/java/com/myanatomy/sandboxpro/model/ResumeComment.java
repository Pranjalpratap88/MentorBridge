package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDateTime;

@Document(collection = "resume_comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeComment {

    @Id
    private String id;

    @Indexed
    private String reviewId;  // Reference to ResumeReviewEntity

    @Indexed
    private String authorId;  // Reference to User

    private String content;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
