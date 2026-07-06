package com.myanatomy.sandboxpro.controller;

import com.myanatomy.sandboxpro.dto.ApiResponse;
import com.myanatomy.sandboxpro.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Email Test Controller
 * 
 * Temporary controller for testing email functionality
 * ⚠️ REMOVE BEFORE PRODUCTION DEPLOYMENT
 */
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@Slf4j
public class EmailTestController {

    private final EmailService emailService;

    /**
     * Test endpoint to verify email sending works
     * 
     * Usage: POST http://localhost:8080/api/test/send-email?email=YOUR_EMAIL@gmail.com
     */
    @PostMapping("/send-email")
    public ResponseEntity<ApiResponse<String>> testEmail(@RequestParam String email) {
        try {
            log.info("Testing email send to: {}", email);
            
            // Send test OTP email
            String testOtp = "123456";
            emailService.sendOtpEmail(email, testOtp, "verification");
            
            log.info("Test email sent successfully to: {}", email);
            return ResponseEntity.ok(ApiResponse.success(
                "Test email sent successfully! Check your inbox for OTP: " + testOtp, 
                email));
                
        } catch (Exception e) {
            log.error("Failed to send test email to {}: {}", email, e.getMessage(), e);
            return ResponseEntity.internalServerError().body(
                ApiResponse.error("Failed to send email: " + e.getMessage()));
        }
    }
}
