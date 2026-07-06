package com.myanatomy.sandboxpro.controller;

import com.myanatomy.sandboxpro.dto.ApiResponse;
import com.myanatomy.sandboxpro.dto.FeatureUnlockDto;
import com.myanatomy.sandboxpro.dto.MentorActivityDto;
import com.myanatomy.sandboxpro.dto.MentorLevelDto;
import com.myanatomy.sandboxpro.service.MentorLevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mentor-levels")
@RequiredArgsConstructor
public class MentorLevelController {

    private final MentorLevelService mentorLevelService;

    /**
     * Get current mentor level information
     * GET /api/mentor-levels/my-level
     */
    @GetMapping("/my-level")
    public ResponseEntity<ApiResponse<MentorLevelDto>> getMyMentorLevel(Authentication authentication) {
        try {
            MentorLevelDto levelInfo = mentorLevelService.getMentorLevelInfo(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success("Mentor level retrieved successfully", levelInfo));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all unlocked features
     * GET /api/mentor-levels/features
     */
    @GetMapping("/features")
    public ResponseEntity<ApiResponse<List<FeatureUnlockDto>>> getUnlockedFeatures(Authentication authentication) {
        try {
            List<FeatureUnlockDto> features = mentorLevelService.getUnlockedFeatures(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success("Features retrieved successfully", features));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Check if a specific feature is unlocked
     * GET /api/mentor-levels/features/{featureId}/unlocked
     */
    @GetMapping("/features/{featureId}/unlocked")
    public ResponseEntity<ApiResponse<Boolean>> isFeatureUnlocked(
            @PathVariable String featureId,
            Authentication authentication) {
        try {
            Boolean isUnlocked = mentorLevelService.isFeatureUnlocked(authentication.getName(), featureId);
            return ResponseEntity.ok(ApiResponse.success("Feature status retrieved", isUnlocked));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get mentor activity history
     * GET /api/mentor-levels/activity-history
     */
    @GetMapping("/activity-history")
    public ResponseEntity<ApiResponse<List<MentorActivityDto>>> getActivityHistory(Authentication authentication) {
        try {
            List<MentorActivityDto> activities = mentorLevelService.getMentorActivityHistory(authentication.getName());
            return ResponseEntity.ok(ApiResponse.success("Activity history retrieved", activities));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
