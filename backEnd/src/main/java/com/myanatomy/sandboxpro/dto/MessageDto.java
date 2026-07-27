package com.myanatomy.sandboxpro.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class MessageDto {
    private String id;
    private String senderId;
    private String senderName;
    private String senderProfilePicture;
    private String receiverId;
    private String receiverName;
    private String receiverProfilePicture;
    private String content;
    private Boolean isRead;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;
}
