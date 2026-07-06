package com.myanatomy.sandboxpro.config;

import com.myanatomy.sandboxpro.service.MentorLevelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Initializes mentor level configuration on application startup
 */
@Component
@Order(2) // Run after AdminInitializer
@RequiredArgsConstructor
@Slf4j
public class MentorLevelInitializer implements CommandLineRunner {

    private final MentorLevelService mentorLevelService;

    @Override
    public void run(String... args) {
        log.info("==============================================");
        log.info("Initializing Mentor Level System...");
        log.info("==============================================");
        
        try {
            mentorLevelService.initializeMentorLevels();
            log.info("Mentor Level System initialized successfully!");
            log.info("Total Levels: 15");
            log.info("==============================================");
        } catch (Exception e) {
            log.error("Failed to initialize Mentor Level System: {}", e.getMessage(), e);
        }
    }
}
