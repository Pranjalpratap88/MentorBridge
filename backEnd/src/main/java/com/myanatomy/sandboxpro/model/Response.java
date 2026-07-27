package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDateTime;

@Document(collection = "responses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Response {
    @Id
    private String id;

    private String content;

    @Indexed
    private String queryId;  // Reference to Query

    @Indexed
    private String mentorId;  // Reference to User (mentor)

    @Builder.Default
    private Boolean isBestAnswer = false;
    @Builder.Default
    private Integer rating = 0;
    // True if this response was auto-served from the community/popular query pool
    @Builder.Default
    private Boolean isCommunityResponse = false;
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
