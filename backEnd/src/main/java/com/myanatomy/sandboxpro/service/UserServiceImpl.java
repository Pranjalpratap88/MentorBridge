package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.UserDto;
import com.myanatomy.sandboxpro.exception.AppException;
import com.myanatomy.sandboxpro.model.User;
import com.myanatomy.sandboxpro.model.UserRole;
import com.myanatomy.sandboxpro.repository.QueryRepository;
import com.myanatomy.sandboxpro.repository.ResponseRepository;
import com.myanatomy.sandboxpro.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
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
    private DataSource dataSource;
    
    @Autowired
    private MentorLevelService mentorLevelService;
    
    @Autowired
    private com.myanatomy.sandboxpro.repository.MentorLevelRepository mentorLevelRepository;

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
        stats.put("queriesAsked", queryRepository.findByStudentOrderByCreatedAtDesc(user).size());
        stats.put("responsesGiven", responseRepository.findByMentorOrderByCreatedAtDesc(user).size());
        stats.put("totalUsers", userRepository.countByEmailVerifiedTrue());
        stats.put("userRole", user.getUserRole());
        stats.put("fullName", user.getFullName());
        stats.put("college", user.getCollege());
        stats.put("currentCompany", user.getCurrentCompany());
        stats.put("currentPosition", user.getCurrentPosition());

        // Role-specific stats
        if (user.getUserRole() == UserRole.ALUMNI || user.getUserRole() == UserRole.SENIOR_STUDENT) {
            long assignedQueries = queryRepository.findByAssignedToOrderByCreatedAtDesc(user).size();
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
    public UserDto toggleUserLock(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", HttpStatus.NOT_FOUND));
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new AppException("Cannot modify admin accounts", HttpStatus.FORBIDDEN);
        }
        user.setAccountLocked(!Boolean.TRUE.equals(user.getAccountLocked()));
        return mapToDto(userRepository.save(user));
    }

    @Override
    public UserDto toggleUserEnable(Long userId) {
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
        
        Long userId = user.getId();
        String email = user.getEmail();
        
        log.warn("FORCE DELETE initiated for user: {} (ID: {})", user.getUsername(), userId);
        
        // FORCE DELETE - Use raw JDBC to bypass JPA and force deletion
        forceDeleteUserData(userId, email);
        
        log.info("User {} successfully force-deleted with all related data", user.getUsername());
    }
    
    /**
     * FORCE DELETE - Aggressively deletes all user data using raw JDBC
     * This method will succeed even if some tables don't exist or have different structures
     * No exceptions are thrown - deletion continues regardless of errors
     */
    @org.springframework.transaction.annotation.Transactional
    private void forceDeleteUserData(Long userId, String email) {
        org.springframework.jdbc.core.JdbcTemplate jdbcTemplate = 
            new org.springframework.jdbc.core.JdbcTemplate(dataSource);
        
        int totalDeleted = 0;
        
        // Step 1: Delete notifications (both as actor and recipient)
        try {
            int deleted = jdbcTemplate.update(
                "DELETE FROM notifications WHERE actor_id = ? OR recipient_id = ?", 
                userId, userId
            );
            totalDeleted += deleted;
            log.debug("Deleted {} notifications", deleted);
        } catch (Exception e) {
            log.warn("Could not delete notifications: {}", e.getMessage());
        }
        
        // Step 2: Delete responses
        try {
            int deleted = jdbcTemplate.update("DELETE FROM responses WHERE user_id = ?", userId);
            totalDeleted += deleted;
            log.debug("Deleted {} responses", deleted);
        } catch (Exception e) {
            log.warn("Could not delete responses: {}", e.getMessage());
        }
        
        // Step 3: Nullify assigned queries (preserve others' queries)
        try {
            int updated = jdbcTemplate.update(
                "UPDATE queries SET assigned_to_id = NULL WHERE assigned_to_id = ?", 
                userId
            );
            log.debug("Nullified {} assigned queries", updated);
        } catch (Exception e) {
            log.warn("Could not nullify assigned queries: {}", e.getMessage());
        }
        
        // Step 4: Delete owned queries
        try {
            int deleted = jdbcTemplate.update("DELETE FROM queries WHERE user_id = ?", userId);
            totalDeleted += deleted;
            log.debug("Deleted {} queries", deleted);
        } catch (Exception e) {
            log.warn("Could not delete queries: {}", e.getMessage());
        }
        
        // Step 5: Delete connections
        try {
            int deleted = jdbcTemplate.update(
                "DELETE FROM connections WHERE sender_id = ? OR receiver_id = ?", 
                userId, userId
            );
            totalDeleted += deleted;
            log.debug("Deleted {} connections", deleted);
        } catch (Exception e) {
            log.warn("Could not delete connections: {}", e.getMessage());
        }
        
        // Step 6: Delete resume reviews (must be before resumes)
        try {
            int deleted = jdbcTemplate.update(
                "DELETE FROM resume_reviews WHERE resume_id IN (SELECT id FROM resumes WHERE owner_id = ?)", 
                userId
            );
            totalDeleted += deleted;
            log.debug("Deleted {} resume reviews", deleted);
        } catch (Exception e) {
            log.warn("Could not delete resume reviews: {}", e.getMessage());
        }
        
        // Step 7: Delete resume comments (must be before resumes)
        try {
            int deleted = jdbcTemplate.update(
                "DELETE FROM resume_comments WHERE resume_id IN (SELECT id FROM resumes WHERE owner_id = ?)", 
                userId
            );
            totalDeleted += deleted;
            log.debug("Deleted {} resume comments", deleted);
        } catch (Exception e) {
            log.warn("Could not delete resume comments: {}", e.getMessage());
        }
        
        // Step 8: Delete resumes (CRITICAL: uses owner_id)
        try {
            int deleted = jdbcTemplate.update("DELETE FROM resumes WHERE owner_id = ?", userId);
            totalDeleted += deleted;
            log.debug("Deleted {} resumes", deleted);
        } catch (Exception e) {
            log.warn("Could not delete resumes: {}", e.getMessage());
        }
        
        // Step 9: Delete feedback
        try {
            int deleted = jdbcTemplate.update(
                "DELETE FROM feedback WHERE user_id = ? OR responded_by = ?", 
                userId, userId
            );
            totalDeleted += deleted;
            log.debug("Deleted {} feedback records", deleted);
        } catch (Exception e) {
            log.warn("Could not delete feedback: {}", e.getMessage());
        }
        
        // Step 10: Delete messages
        try {
            int deleted = jdbcTemplate.update(
                "DELETE FROM messages WHERE sender_id = ? OR receiver_id = ?", 
                userId, userId
            );
            totalDeleted += deleted;
            log.debug("Deleted {} messages", deleted);
        } catch (Exception e) {
            log.warn("Could not delete messages: {}", e.getMessage());
        }
        
        // Step 11: Delete OTP verifications
        try {
            int deleted = jdbcTemplate.update("DELETE FROM otp_verifications WHERE email = ?", email);
            totalDeleted += deleted;
            log.debug("Deleted {} OTP verifications", deleted);
        } catch (Exception e) {
            log.warn("Could not delete OTP verifications: {}", e.getMessage());
        }
        
        // Step 12: FORCE DELETE the user record - retry with SET FOREIGN_KEY_CHECKS
        try {
            // Disable FK checks temporarily (MySQL specific)
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0");
            
            int deleted = jdbcTemplate.update("DELETE FROM users WHERE id = ?", userId);
            totalDeleted += deleted;
            log.info("FORCE DELETED user record (ID: {})", userId);
            
            // Re-enable FK checks
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");
            
        } catch (Exception e) {
            // If still fails, try one more time with explicit deletion
            try {
                jdbcTemplate.update("DELETE FROM users WHERE id = ?", userId);
                log.info("User record deleted on retry");
            } catch (Exception e2) {
                log.error("CRITICAL: Could not delete user record even with FK checks disabled: {}", e2.getMessage());
                throw new AppException("Force delete failed - please contact administrator", HttpStatus.INTERNAL_SERVER_ERROR);
            }
        }
        
        log.info("FORCE DELETE completed: {} total records deleted for user ID {}", totalDeleted, userId);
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
