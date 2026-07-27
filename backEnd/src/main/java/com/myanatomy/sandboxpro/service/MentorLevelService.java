package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.FeatureUnlockDto;
import com.myanatomy.sandboxpro.dto.MentorActivityDto;
import com.myanatomy.sandboxpro.dto.MentorLevelDto;
import com.myanatomy.sandboxpro.model.MentorActivity;
import com.myanatomy.sandboxpro.model.User;

import java.util.List;

public interface MentorLevelService {
    
    /**
     * Initialize default mentor level configuration (15 levels)
     * Called on application startup
     */
    void initializeMentorLevels();
    
    /**
     * Award mentor points and update level
     * @param mentor The mentor user
     * @param activityType Type of activity
     * @param points Points to award
     * @param relatedEntityId Related entity (query, resume, etc.)
     * @param description Activity description
     * @return Updated mentor level info
     */
    MentorLevelDto awardMentorPoints(User mentor, MentorActivity.ActivityType activityType, 
                                     Integer points, String relatedEntityId, String description);
    
    /**
     * Get mentor level information for a user
     */
    MentorLevelDto getMentorLevelInfo(String username);
    
    /**
     * Get all unlocked features for a mentor
     */
    List<FeatureUnlockDto> getUnlockedFeatures(String username);
    
    /**
     * Check if a feature is unlocked for a mentor
     */
    Boolean isFeatureUnlocked(String username, String featureId);
    
    /**
     * Get mentor activity history
     */
    List<MentorActivityDto> getMentorActivityHistory(String username);
    
    /**
     * Award daily active bonus (max once per day)
     */
    void awardDailyActiveBonus(User mentor);
    
    /**
     * Check and enforce maximum points per query (20 points)
     */
    Boolean canAwardPointsForQuery(User mentor, String queryId, Integer newPoints);
}
