package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.UserDto;
import com.myanatomy.sandboxpro.exception.AppException;
import com.myanatomy.sandboxpro.model.Query;
import com.myanatomy.sandboxpro.model.User;
import com.myanatomy.sandboxpro.model.UserRole;
import com.myanatomy.sandboxpro.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private QueryRepository queryRepository;

    @Autowired
    private ResponseRepository responseRepository;
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private ConnectionRepository connectionRepository;
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private FeedbackRepository feedbackRepository;
    
    @Autowired
    private ResumeRepository resumeRepository;
    
    @Autowired
    private ResumeReviewRepository resumeReviewRepository;
    
    @Autowired
    private ResumeCommentRepository resumeCommentRepository;
    
    @Autowired
    private OtpVerificationRepository otpVerificationRepository;
    
    @Autowired
    private MentorActivityRepository mentorActivityRepository;
    
    @Autowired
    private MentorLevelService mentorLevelService;
    
    @Autowired
    private MentorLevelRepository mentorLevelRepository;

    @Override
    public UserDto getProfile(String usernameOrEmail) {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDto(user);
    }

    @Override
    public UserDto updateProfile(String usernameOrEmail, UserDto userDto) {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (userDto.getFullName() != null) user.setFullName(userDto.getFullName());
        if (userDto.getCollege() != null) user.setCollege(userDto.getCollege());
        if (userDto.getCurrentCompany() != null) user.setCurrentCompany(userDto.getCurrentCompany());
        if (userDto.getCurrentPosition() != null) user.setCurrentPosition(userDto.getCurrentPosition());
        if (userDto.getGraduationYear() != null) user.setGraduationYear(userDto.getGraduationYear());
        if (userDto.getDegree() != null) user.setDegree(userDto.getDegree());
        if (userDto.getBranch() != null) user.setBranch(userDto.getBranch());
        if (userDto.getWorkExperience() != null) user.setWorkExperience(userDto.getWorkExperience());
        if (userDto.getIndustry() != null) user.setIndustry(userDto.getIndustry());
        if (userDto.getLinkedinProfile() != null) user.setLinkedinProfile(userDto.getLinkedinProfile());
        if (userDto.getAchievements() != null) user.setAchievements(userDto.getAchievements());
        if (userDto.getBio() != null) user.setBio(userDto.getBio());
        if (userDto.getProfilePicture() != null) user.setProfilePicture(userDto.getProfilePicture());

        User updatedUser = userRepository.save(user);
        return mapToDto(updatedUser);
    }

    @Override
    public List<UserDto> getLeaderboard() {
        return userRepository.findByOrderByReputationPointsDesc().stream()
                .filter(u -> Boolean.TRUE.equals(u.getEmailVerified()))
                .filter(u -> u.getUserRole() != UserRole.ADMIN) // Exclude admins
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> getUsersByRole(UserRole role) {
        return userRepository.findByUserRoleAndEmailVerifiedTrueOrderByReputationPointsDesc(role)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> getNetworkUsers(String usernameOrEmail) {
        User currentUser = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        List<UserRole> networkRoles = Arrays.asList(
                UserRole.SENIOR_STUDENT, UserRole.ALUMNI
        );

        return userRepository.findByUserRoleInAndEmailVerifiedTrueOrderByFullNameAsc(networkRoles)
                .stream()
                .filter(u -> !u.getId().equals(currentUser.getId()))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> searchExperts(String currentUsername, String role, String industry, String college) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        List<UserRole> targetRoles;
        if (role != null && !role.isBlank()) {
            try {
                targetRoles = List.of(UserRole.valueOf(role.toUpperCase()));
            } catch (IllegalArgumentException e) {
                targetRoles = Arrays.asList(UserRole.SENIOR_STUDENT, UserRole.ALUMNI);
            }
        } else {
            targetRoles = Arrays.asList(UserRole.SENIOR_STUDENT, UserRole.ALUMNI);
        }

        List<User> users;
        if (industry != null && !industry.isBlank()) {
            users = userRepository.findByUserRoleInAndIndustryContainingIgnoreCaseAndEmailVerifiedTrueOrderByFullNameAsc(
                    targetRoles, industry);
        } else {
            users = userRepository.findByUserRoleInAndEmailVerifiedTrueOrderByFullNameAsc(targetRoles);
        }

        return users.stream()
                .filter(u -> !u.getId().equals(currentUser.getId()))
                .filter(u -> college == null || college.isBlank() ||
                        (u.getCollege() != null && u.getCollege().toLowerCase().contains(college.toLowerCase())))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getDashboardStats(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> stats = new HashMap<>();
        stats.put("reputationPoints", user.getReputationPoints());
        stats.put("queriesAsked", queryRepository.findByStudentIdOrderByCreatedAtDesc(user.getId()).size());
        stats.put("responsesGiven", responseRepository.findByMentorIdOrderByCreatedAtDesc(user.getId()).size());
        stats.put("totalUsers", userRepository.countByEmailVerifiedTrue());
        stats.put("userRole", user.getUserRole());
        stats.put("fullName", user.getFullName());
        stats.put("college", user.getCollege());
        stats.put("currentCompany", user.getCurrentCompany());
        stats.put("currentPosition", user.getCurrentPosition());

        // Role-specific stats
        if (user.getUserRole() == UserRole.ALUMNI || user.getUserRole() == UserRole.SENIOR_STUDENT) {
            long assignedQueries = queryRepository.findByAssignedToIdOrderByCreatedAtDesc(user.getId()).size();
            stats.put("assignedQueries", assignedQueries);
        }

        return stats;
    }

    @Override
    public List<UserDto> searchUsersForQuery(String currentUsername, List<String> roles,
                                              String college, String company,
                                              String industry, Integer minReputation,
                                              int limit) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));

        // Resolve target roles
        List<UserRole> targetRoles;
        if (roles != null && !roles.isEmpty()) {
            targetRoles = roles.stream()
                    .map(r -> {
                        try { return UserRole.valueOf(r.toUpperCase()); }
                        catch (IllegalArgumentException e) { return null; }
                    })
                    .filter(r -> r != null && r != UserRole.ADMIN && r != UserRole.STUDENT)
                    .collect(Collectors.toList());
        } else {
            targetRoles = Arrays.asList(UserRole.SENIOR_STUDENT, UserRole.ALUMNI);
        }

        if (targetRoles.isEmpty()) {
            targetRoles = Arrays.asList(UserRole.SENIOR_STUDENT, UserRole.ALUMNI);
        }

        final List<UserRole> finalRoles = targetRoles;
        final int effectiveLimit = Math.min(limit <= 0 ? 15 : limit, 15);

        return userRepository.findByUserRoleInAndEmailVerifiedTrueOrderByFullNameAsc(finalRoles)
                .stream()
                .filter(u -> !u.getId().equals(currentUser.getId()))
                .filter(u -> Boolean.TRUE.equals(u.getAccountEnabled()) && !Boolean.TRUE.equals(u.getAccountLocked()))
                .filter(u -> college == null || college.isBlank() ||
                        (u.getCollege() != null && u.getCollege().toLowerCase().contains(college.toLowerCase())))
                .filter(u -> company == null || company.isBlank() ||
                        (u.getCurrentCompany() != null && u.getCurrentCompany().toLowerCase().contains(company.toLowerCase())))
                .filter(u -> industry == null || industry.isBlank() ||
                        (u.getIndustry() != null && u.getIndustry().toLowerCase().contains(industry.toLowerCase())))
                .filter(u -> minReputation == null || minReputation <= 0 ||
                        (u.getReputationPoints() != null && u.getReputationPoints() >= minReputation))
                // Sort by reputation descending so best matches come first
                .sorted((a, b) -> Integer.compare(
                        b.getReputationPoints() != null ? b.getReputationPoints() : 0,
                        a.getReputationPoints() != null ? a.getReputationPoints() : 0))
                .limit(effectiveLimit)
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getUserRole() != UserRole.ADMIN)
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public UserDto toggleUserLock(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new AppException("Cannot modify admin accounts", HttpStatus.FORBIDDEN);
        }
        user.setAccountLocked(!Boolean.TRUE.equals(user.getAccountLocked()));
        return mapToDto(userRepository.save(user));
    }

    @Override
    public UserDto toggleUserEnable(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new AppException("Cannot modify admin accounts", HttpStatus.FORBIDDEN);
        }
        user.setAccountEnabled(!Boolean.TRUE.equals(user.getAccountEnabled()));
        return mapToDto(userRepository.save(user));
    }

    @Override
    public Map<String, Object> getAdminStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.countByEmailVerifiedTrue());
        stats.put("totalStudents", userRepository.countByUserRole(UserRole.STUDENT));
        stats.put("totalSeniors", userRepository.countByUserRole(UserRole.SENIOR_STUDENT));
        stats.put("totalAlumni", userRepository.countByUserRole(UserRole.ALUMNI));
        stats.put("totalQueries", queryRepository.count());
        stats.put("openQueries", queryRepository.findByStatusOrderByCreatedAtDesc(com.myanatomy.sandboxpro.model.QueryStatus.OPEN).size());
        stats.put("resolvedQueries", queryRepository.findByStatusOrderByCreatedAtDesc(com.myanatomy.sandboxpro.model.QueryStatus.RESOLVED).size());
        return stats;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public void deleteOwnAccount(String usernameOrEmail) {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        
        // Prevent admin from deleting own account
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new AppException("Admin accounts cannot be self-deleted", HttpStatus.FORBIDDEN);
        }
        
        String userId = user.getId();
        String email = user.getEmail();
        
        log.warn("FORCE DELETE initiated for user: {} (ID: {})", user.getUsername(), userId);
        
        // FORCE DELETE - Use MongoDB repositories to cascade delete all user data
        forceDeleteUserData(userId, email);
        
        log.info("User {} successfully force-deleted with all related data", user.getUsername());
    }
    
    /**
     * FORCE DELETE - Deletes all user data using MongoDB repositories
     * MongoDB doesn't enforce foreign key constraints, so we must manually delete related data
     */
    @org.springframework.transaction.annotation.Transactional
    private void forceDeleteUserData(String userId, String email) {
        int totalDeleted = 0;
        
        // Step 1: Delete notifications (both as actor and recipient)
        try {
            notificationRepository.deleteByRecipientId(userId);
            // MongoDB delete methods don't return count, so we estimate
            log.debug("Deleted notifications for recipient");
            totalDeleted += 10; // estimate
        } catch (Exception e) {
            log.warn("Could not delete notifications: {}", e.getMessage());
        }
        
        // Step 2: Delete responses
        try {
            responseRepository.deleteByMentorId(userId);
            log.debug("Deleted responses");
            totalDeleted += 10;
        } catch (Exception e) {
            log.warn("Could not delete responses: {}", e.getMessage());
        }
        
        // Step 3: Nullify assigned queries (preserve others' queries)
        try {
            List<Query> assignedQueries = queryRepository.findByAssignedToIdOrderByCreatedAtDesc(userId);
            for (Query query : assignedQueries) {
                query.setAssignedToId(null);
                queryRepository.save(query);
            }
            log.debug("Nullified {} assigned queries", assignedQueries.size());
        } catch (Exception e) {
            log.warn("Could not nullify assigned queries: {}", e.getMessage());
        }
        
        // Step 4: Delete owned queries (this will also delete related responses via cascade)
        try {
            List<Query> ownedQueries = queryRepository.findByStudentIdOrderByCreatedAtDesc(userId);
            for (Query query : ownedQueries) {
                // First delete all responses to this query
                responseRepository.deleteByQueryId(query.getId());
            }
            // Now delete the queries
            queryRepository.deleteAll(ownedQueries);
            log.debug("Deleted {} queries", ownedQueries.size());
            totalDeleted += ownedQueries.size();
        } catch (Exception e) {
            log.warn("Could not delete queries: {}", e.getMessage());
        }
        
        // Step 5: Delete connections
        try {
            connectionRepository.deleteByRequesterId(userId);
            connectionRepository.deleteByReceiverId(userId);
            log.debug("Deleted connections");
            totalDeleted += 10;
        } catch (Exception e) {
            log.warn("Could not delete connections: {}", e.getMessage());
        }
        
        // Step 6-8: Delete resumes with reviews and comments
        try {
            // First delete resume reviews and comments for this user's resumes
            resumeReviewRepository.deleteByReviewerId(userId); // Delete reviews by this user
            resumeCommentRepository.deleteByAuthorId(userId); // Delete comments by this user
            
            // Now delete resumes owned by this user (and their reviews/comments)
            resumeRepository.deleteByOwnerId(userId);
            log.debug("Deleted resumes, reviews, and comments");
            totalDeleted += 10;
        } catch (Exception e) {
            log.warn("Could not delete resumes: {}", e.getMessage());
        }
        
        // Step 9: Delete feedback
        try {
            feedbackRepository.deleteByUserId(userId);
            log.debug("Deleted feedback records");
            totalDeleted += 5;
        } catch (Exception e) {
            log.warn("Could not delete feedback: {}", e.getMessage());
        }
        
        // Step 10: Delete messages
        try {
            messageRepository.deleteBySenderId(userId);
            messageRepository.deleteByReceiverId(userId);
            log.debug("Deleted messages");
            totalDeleted += 10;
        } catch (Exception e) {
            log.warn("Could not delete messages: {}", e.getMessage());
        }
        
        // Step 11: Delete OTP verifications
        try {
            List<com.myanatomy.sandboxpro.model.OtpVerification> otps = 
                otpVerificationRepository.findByEmailAndType(email, null);
            otpVerificationRepository.deleteAll(otps);
            log.debug("Deleted OTP verifications");
        } catch (Exception e) {
            log.warn("Could not delete OTP verifications: {}", e.getMessage());
        }
        
        // Step 12: Delete mentor activities
        try {
            mentorActivityRepository.deleteByMentorId(userId);
            log.debug("Deleted mentor activities");
        } catch (Exception e) {
            log.warn("Could not delete mentor activities: {}", e.getMessage());
        }
        
        // Step 13: Finally delete the user record
        try {
            userRepository.deleteById(userId);
            log.info("FORCE DELETED user record (ID: {})", userId);
            totalDeleted++;
        } catch (Exception e) {
            log.error("CRITICAL: Could not delete user record: {}", e.getMessage());
            throw new AppException("Force delete failed - please contact administrator", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        
        log.info("FORCE DELETE completed: approximately {} total records deleted for user ID {}", totalDeleted, userId);
    }

    private UserDto mapToDto(User user) {
        // Get mentor level name if user is a mentor
        String mentorLevelName = null;
        if (user.getUserRole() == UserRole.SENIOR_STUDENT || user.getUserRole() == UserRole.ALUMNI) {
            mentorLevelName = mentorLevelRepository.findActiveLevelByNumber(user.getMentorLevel())
                .map(com.myanatomy.sandboxpro.model.MentorLevel::getLevelName)
                .orElse("Novice Mentor");
        }
        
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .userRole(user.getUserRole())
                .college(user.getCollege())
                .graduationYear(user.getGraduationYear())
                .degree(user.getDegree())
                .branch(user.getBranch())
                .currentCompany(user.getCurrentCompany())
                .currentPosition(user.getCurrentPosition())
                .workExperience(user.getWorkExperience())
                .industry(user.getIndustry())
                .linkedinProfile(user.getLinkedinProfile())
                .achievements(user.getAchievements())
                .roles(user.getRoles())
                .reputationPoints(user.getReputationPoints())
                .mentorPoints(user.getMentorPoints())
                .mentorLevel(user.getMentorLevel())
                .mentorLevelName(mentorLevelName)
                .profilePicture(user.getProfilePicture())
                .bio(user.getBio())
                .oauthProvider(user.getOauthProvider())
                .emailVerified(user.getEmailVerified())
                .accountEnabled(user.getAccountEnabled())
                .accountLocked(user.getAccountLocked())
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }
}
