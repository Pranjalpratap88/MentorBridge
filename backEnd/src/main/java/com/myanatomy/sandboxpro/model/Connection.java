package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import lombok.*;
import java.time.LocalDateTime;

@Document(collection = "connections")
@CompoundIndex(name = "requester_receiver_idx", def = "{'requesterId': 1, 'receiverId': 1}", unique = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Connection {

    @Id
    private String id;

    @Indexed
    private String requesterId;  // Reference to User ID

    @Indexed
    private String receiverId;   // Reference to User ID

    @Indexed
    @Builder.Default
    private ConnectionStatus status = ConnectionStatus.PENDING;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;

    public enum ConnectionStatus {
        PENDING,    // Request sent, not yet accepted
        ACCEPTED,   // Both users are connected
        REJECTED,   // Receiver rejected the request
        WITHDRAWN   // Requester withdrew the request
    }
}
