package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.FeatureUnlockDto;
import com.myanatomy.sandboxpro.dto.MentorActivityDto;
import com.myanatomy.sandboxpro.dto.MentorLevelDto;
import com.myanatomy.sandboxpro.exception.AppException;
import com.myanatomy.sandboxpro.model.*;
import com.myanatomy.sandboxpro.repository.MentorActivityRepository;
import com.myanatomy.sandboxpro.repository.MentorLevelRepository;
import com.myanatomy.sandboxpro.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MentorLevelServiceImpl implements MentorLevelService {

    private final MentorLevelRepository mentorLevelRepository;
    private final MentorActivityRepository mentorActivityRepository;
    private final UserRepository userRepository;

    // Feature definitions mapped to levels
    private static final Map<Integer, List<String>> LEVEL_FEATURES = new HashMap<>() {{
        put(1, Arrays.asList("ANSWER_PLACEMENT_QUERIES", "VIEW_QUERY_FEED", "COMPLETE_PROFILE"));
        put(2, Arrays.asList("PRIORITY_QUERY_RECOMMENDATIONS", "MENTOR_BADGE"));
        put(3, Arrays.asList("RESUME_REVIEW_REQUESTS"));
        put(4, Arrays.asList("FEATURED_MENTOR_PROFILE", "COMPANY_SPECIFIC_MENTOR_TAG"));
        put(5, Arrays.asList("NETWORKING", "CREATE_MENTOR_GROUPS", "CONNECT_WITH_MENTORS"));
        put(6, Arrays.asList("HOST_AMA_SESSIONS"));
        put(7, Arrays.asList("WEEKLY_MENTORSHIP_SESSIONS"));
        put(8, Arrays.asList("CREATE_MENTOR_COMMUNITIES", "MENTOR_RECOMMENDATION_FEATURES"));
        put(9, Arrays.asList("REFERRAL_REQUEST_ELIGIBILITY"));
        put(10, Arrays.asList("VERIFIED_MENTOR_BADGE"));
        put(11, Arrays.asList("STARTUP_HUB_ACCESS"));
        put(12, Arrays.asList("CAREER_COMMUNITIES"));
        put(13, Arrays.asList("MENTOR_EVENTS"));
        put(14, Arrays.asList("PREMIUM_RECOGNITION"));
        put(15, Arrays.asList("ELITE_MENTOR_STATUS", "ALL_FEATURES_UNLOCKED"));
    }};

    private static final Map<String, String> FEATURE_NAMES = new HashMap<>() {{
        put("ANSWER_PLACEMENT_QUERIES", "Answer Placement Queries");
        put("VIEW_QUERY_FEED", "View Query Feed");
        put("COMPLETE_PROFILE", "Complete Profile");
        put("PRIORITY_QUERY_RECOMMENDATIONS", "Priority Query Recommendations");
        put("MENTOR_BADGE", "Mentor Badge");
        put("RESUME_REVIEW_REQUESTS", "Resume Review Requests");
        put("FEATURED_MENTOR_PROFILE", "Featured Mentor Profile");
        put("COMPANY_SPECIFIC_MENTOR_TAG", "Company-Specific Mentor Tag");
        put("NETWORKING", "Networking");
        put("CREATE_MENTOR_GROUPS", "Create Mentor Groups");
        put("CONNECT_WITH_MENTORS", "Connect with Other Mentors");
        put("HOST_AMA_SESSIONS", "Host AMA Sessions");
        put("WEEKLY_MENTORSHIP_SESSIONS", "Weekly Mentorship Sessions");
        put("CREATE_MENTOR_COMMUNITIES", "Create Mentor Communities");
        put("MENTOR_RECOMMENDATION_FEATURES", "Mentor Recommendation Features");
        put("REFERRAL_REQUEST_ELIGIBILITY", "Referral Request Eligibility");
        put("VERIFIED_MENTOR_BADGE", "Verified Mentor Badge");
        put("STARTUP_HUB_ACCESS", "Startup Hub Access");
        put("CAREER_COMMUNITIES", "Career Communities");
        put("MENTOR_EVENTS", "Mentor Events");
        put("PREMIUM_RECOGNITION", "Premium Recognition");
        put("ELITE_MENTOR_STATUS", "Elite Mentor Status");
        put("ALL_FEATURES_UNLOCKED", "All Features Unlocked");
    }};

    @Override
    @Transactional
    public void initializeMentorLevels() {
        if (mentorLevelRepository.count() > 0) {
            log.info("Mentor levels already initialized");
            return;
        }

        log.info("Initializing 15 mentor levels...");

        // Define level ranges (configurable)
        List<MentorLevel> levels = Arrays.asList(
            createLevel(1, 0, 49, "Novice Mentor", "Starting your mentorship journey"),
            createLevel(2, 50, 99, "Aspiring Mentor", "Building mentorship experience"),
            createLevel(3, 100, 199, "Active Mentor", "Regular contributor"),
            createLevel(4, 200, 349, "Dedicated Mentor", "Committed to helping students"),
            createLevel(5, 350, 549, "Senior Mentor", "Experienced guide"),
            createLevel(6, 550, 799, "Expert Mentor", "Deep knowledge and expertise"),
            createLevel(7, 800, 1099, "Master Mentor", "Mastery in mentorship"),
            createLevel(8, 1100, 1449, "Distinguished Mentor", "Outstanding contributions"),
            createLevel(9, 1450, 1849, "Renowned Mentor", "Recognized leader"),
            createLevel(10, 1850, 2299, "Verified Mentor", "Verified and trusted"),
            createLevel(11, 2300, 2799, "Premium Mentor", "Premium tier mentor"),
            createLevel(12, 2800, 3349, "Elite Mentor", "Elite status achieved"),
            createLevel(13, 3350, 3949, "Legendary Mentor", "Legendary contributions"),
            createLevel(14, 3950, 4599, "Supreme Mentor", "Supreme level mentor"),
            createLevel(15, 4600, Integer.MAX_VALUE, "Grand Master Mentor", "Highest achievement")
        );

        mentorLevelRepository.saveAll(levels);
        log.info("Successfully initialized {} mentor levels", levels.size());
    }

    private MentorLevel createLevel(Integer levelNum, Integer min, Integer max, String name, String desc) {
        return MentorLevel.builder()
            .levelNumber(levelNum)
            .minPoints(min)
            .maxPoints(max)
            .levelName(name)
            .description(desc)
            .unlockedFeatures(String.join(",", LEVEL_FEATURES.getOrDefault(levelNum, Collections.emptyList())))
            .isActive(true)
            .build();
    }

    @Override
    @Transactional
    public MentorLevelDto awardMentorPoints(User mentor, MentorActivity.ActivityType activityType,
                                           Integer points, String relatedEntityId, String description) {
        // Validate user is a mentor (SENIOR_STUDENT or ALUMNI)
        if (mentor.getUserRole() != UserRole.SENIOR_STUDENT && mentor.getUserRole() != UserRole.ALUMNI) {
            throw new AppException("Only Senior Students and Alumni can earn mentor points", HttpStatus.BAD_REQUEST);
        }

        // Check max points per query constraint (20 points)
        if (relatedEntityId != null && activityType != MentorActivity.ActivityType.DAILY_ACTIVE_BONUS) {
            if (!canAwardPointsForQuery(mentor, relatedEntityId, points)) {
                log.warn("Cannot award {} points to mentor {}. Max query limit (20) reached for query {}",
                    points, mentor.getUsername(), relatedEntityId);
                return getMentorLevelInfo(mentor.getUsername());
            }
        }

        // Create activity record
        MentorActivity activity = MentorActivity.builder()
            .mentorId(mentor.getId())
            .activityType(activityType)
            .pointsEarned(points)
            .activityDate(LocalDate.now())
            .relatedEntityId(relatedEntityId)
            .description(description)
            .build();
        mentorActivityRepository.save(activity);

        // Update mentor points
        mentor.setMentorPoints(mentor.getMentorPoints() + points);

        // Update mentor level based on new points
        updateMentorLevel(mentor);

        // Update last active date
        mentor.setLastActiveDate(LocalDateTime.now());
        userRepository.save(mentor);

        log.info("Awarded {} points to mentor {} for {}. Total: {} points, Level: {}",
            points, mentor.getUsername(), activityType, mentor.getMentorPoints(), mentor.getMentorLevel());

        return getMentorLevelInfo(mentor.getUsername());
    }

    private void updateMentorLevel(User mentor) {
        Integer currentPoints = mentor.getMentorPoints();
        Optional<MentorLevel> levelOpt = mentorLevelRepository.findLevelByPoints(currentPoints);

        if (levelOpt.isPresent()) {
            Integer newLevel = levelOpt.get().getLevelNumber();
            if (!newLevel.equals(mentor.getMentorLevel())) {
                Integer oldLevel = mentor.getMentorLevel();
                mentor.setMentorLevel(newLevel);
                log.info("Mentor {} leveled up from {} to {}!", mentor.getUsername(), oldLevel, newLevel);
            }
        }
    }

    @Override
    public MentorLevelDto getMentorLevelInfo(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        // Students don't have mentor levels
        if (user.getUserRole() == UserRole.STUDENT) {
            return null;
        }

        MentorLevel currentLevel = mentorLevelRepository.findActiveLevelByNumber(user.getMentorLevel())
            .orElseThrow(() -> new AppException("Mentor level configuration not found", HttpStatus.INTERNAL_SERVER_ERROR));

        // Get next level info
        MentorLevel nextLevel = mentorLevelRepository.findActiveLevelByNumber(user.getMentorLevel() + 1).orElse(null);

        Integer pointsToNext = nextLevel != null ? nextLevel.getMinPoints() - user.getMentorPoints() : 0;
        Double progress = 0.0;
        
        if (nextLevel != null) {
            int rangeCurrent = nextLevel.getMinPoints() - currentLevel.getMinPoints();
            int currentProgress = user.getMentorPoints() - currentLevel.getMinPoints();
            progress = (currentProgress * 100.0) / rangeCurrent;
            progress = Math.min(100.0, Math.max(0.0, progress));
        }

        List<String> unlockedFeatures = Arrays.asList(currentLevel.getUnlockedFeatures().split(","));
        List<String> nextLevelFeatures = nextLevel != null && nextLevel.getUnlockedFeatures() != null
            ? Arrays.asList(nextLevel.getUnlockedFeatures().split(","))
            : Collections.emptyList();

        return MentorLevelDto.builder()
            .currentLevel(user.getMentorLevel())
            .currentLevelName(currentLevel.getLevelName())
            .currentPoints(user.getMentorPoints())
            .pointsToNextLevel(pointsToNext)
            .nextLevelMinPoints(nextLevel != null ? nextLevel.getMinPoints() : null)
            .progressPercentage(progress)
            .unlockedFeatures(unlockedFeatures)
            .nextLevelFeatures(nextLevelFeatures)
            .levelDescription(currentLevel.getDescription())
            .isMaxLevel(user.getMentorLevel() == 15)
            .build();
    }

    @Override
    public List<FeatureUnlockDto> getUnlockedFeatures(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        if (user.getUserRole() == UserRole.STUDENT) {
            return Collections.emptyList();
        }

        List<FeatureUnlockDto> features = new ArrayList<>();
        
        // Get all features up to current level
        for (int level = 1; level <= 15; level++) {
            List<String> levelFeatures = LEVEL_FEATURES.getOrDefault(level, Collections.emptyList());
            boolean isUnlocked = level <= user.getMentorLevel();
            
            for (String featureId : levelFeatures) {
                features.add(FeatureUnlockDto.builder()
                    .featureId(featureId)
                    .featureName(FEATURE_NAMES.getOrDefault(featureId, featureId))
                    .requiredLevel(level)
                    .isUnlocked(isUnlocked)
                    .build());
            }
        }

        return features;
    }

    @Override
    public Boolean isFeatureUnlocked(String username, String featureId) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        if (user.getUserRole() == UserRole.STUDENT) {
            return false;
        }

        // Find which level unlocks this feature
        for (int level = 1; level <= user.getMentorLevel(); level++) {
            List<String> levelFeatures = LEVEL_FEATURES.getOrDefault(level, Collections.emptyList());
            if (levelFeatures.contains(featureId)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public List<MentorActivityDto> getMentorActivityHistory(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        if (user.getUserRole() == UserRole.STUDENT) {
            return Collections.emptyList();
        }

        List<MentorActivity> activities = mentorActivityRepository.findByMentorIdOrderByCreatedAtDesc(user.getId());
        
        return activities.stream()
            .map(activity -> MentorActivityDto.builder()
                .id(activity.getId())
                .activityType(activity.getActivityType().name())
                .pointsEarned(activity.getPointsEarned())
                .activityDate(activity.getActivityDate())
                .description(activity.getDescription())
                .createdAt(activity.getCreatedAt())
                .build())
            .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void awardDailyActiveBonus(User mentor) {
        LocalDate today = LocalDate.now();
        
        // Check if already awarded today
        Optional<MentorActivity> existingBonus = mentorActivityRepository.findByMentorIdAndActivityTypeAndActivityDate(
            mentor.getId(), MentorActivity.ActivityType.DAILY_ACTIVE_BONUS, today);

        if (existingBonus.isEmpty()) {
            awardMentorPoints(mentor, MentorActivity.ActivityType.DAILY_ACTIVE_BONUS, 2, null,
                "Daily active bonus for " + today);
        }
    }

    @Override
    public Boolean canAwardPointsForQuery(User mentor, String queryId, Integer newPoints) {
        Integer currentTotal = mentorActivityRepository.getTotalPointsFromQuery(mentor.getId(), queryId);
        if (currentTotal == null) currentTotal = 0;
        
        return (currentTotal + newPoints) <= 20;
    }
}
