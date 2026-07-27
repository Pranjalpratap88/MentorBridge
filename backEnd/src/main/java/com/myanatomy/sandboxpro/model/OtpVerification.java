package com.myanatomy.sandboxpro.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.*;
import java.time.LocalDateTime;

@Document(collection = "otp_verifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpVerification {
    @Id
    private String id;

    @Indexed
    private String email;

    private String otp;

    @Indexed
    private OtpType type; // EMAIL_VERIFICATION, PASSWORD_RESET

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime expiryTime;

    @Builder.Default
    private Boolean used = false;

    @Builder.Default
    private Integer attempts = 0;

    public enum OtpType {
        EMAIL_VERIFICATION,
        PASSWORD_RESET
    }
}