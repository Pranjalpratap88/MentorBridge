package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "queries")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Query {
    @Id
    private String id;

    @Indexed
    private String title;

    private String content;

    private String tags;

    // College field - auto-populated from student's college
    @Indexed
    private String college;

    @Indexed
    @Builder.Default
    private QueryStatus status = QueryStatus.OPEN;

    @Indexed
    private String studentId;  // Reference to User

    // Who the query is directed to (optional)
    private String assignedToId;  // Reference to User

    // Target role filter
    private UserRole targetRole;

    // Target roles (for multi-select)
    private String targetRoles;

    @Builder.Default
    private Integer popularCount = 1;

    @Builder.Default
    private Boolean isPopular = false;

    @Builder.Default
    private Integer upvoteCount = 0;

    private String upvotedByIds;

    @Builder.Default
    private Boolean satisfiedWithCommunityAnswer = false;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    // Note: responses will be stored in separate collection
    // Use responseIds or query responses separately
}
