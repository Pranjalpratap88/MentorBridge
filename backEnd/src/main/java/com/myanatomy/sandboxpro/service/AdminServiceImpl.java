package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.UserDto;
import com.myanatomy.sandboxpro.exception.AppException;
import com.myanatomy.sandboxpro.model.User;
import com.myanatomy.sandboxpro.model.UserRole;
import com.myanatomy.sandboxpro.repository.UserRepository;
import com.myanatomy.sandboxpro.repository.QueryRepository;
import com.myanatomy.sandboxpro.repository.ResponseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    
    @Autowired
    private QueryRepository queryRepository;
    
    @Autowired
    private ResponseRepository responseRepository;
    
    @Autowired
    private DataSource dataSource;

    @Override
    public List<UserDto> getAllUsers() {
        log.info("Admin fetching all users");
        return userRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> getUsersByRole(UserRole role) {
        log.info("Admin fetching users by role: {}", role);
        return userRepository.findByUserRoleInAndEmailVerifiedTrueOrderByFullNameAsc(List.of(role)).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public UserDto getUserById(Long userId) {
        log.info("Admin fetching user by ID: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found with ID: " + userId, HttpStatus.NOT_FOUND));
        return convertToDto(user);
    }

    @Override
    public UserDto getUserByUsername(String username) {
        log.info("Admin fetching user by username: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException("User not found with username: " + username, HttpStatus.NOT_FOUND));
        return convertToDto(user);
    }

    @Override
    public UserDto getUserByEmail(String email) {
        log.info("Admin fetching user by email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException("User not found with email: " + email, HttpStatus.NOT_FOUND));
        return convertToDto(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found with ID: " + userId, HttpStatus.NOT_FOUND));
        
        // Prevent deleting admin account
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new AppException("Cannot delete admin account", HttpStatus.FORBIDDEN);
        }
        
        log.warn("Admin FORCE DELETE initiated for user: {} (ID: {})", user.getUsername(), userId);
        
        // Handle FORCE cascade deletion to avoid foreign key constraints
        forceDeleteUserData(userId, user.getEmail());
        
        log.warn("Admin successfully force-deleted user: {} (ID: {})", user.getUsername(), userId);
    }
    
    /**
     * FORCE DELETE - Aggressively deletes all user data using raw JDBC
     * This method will succeed even if some tables don't exist or have different structures
     * Uses SET FOREIGN_KEY_CHECKS = 0 to bypass all constraints
     */
    @Transactional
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
        
        // Step 12: FORCE DELETE the user record - disable FK checks temporarily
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

    @Override
    @Transactional
    public void lockAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found with ID: " + userId, HttpStatus.NOT_FOUND));
        
        // Prevent locking admin account
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new AppException("Cannot lock admin account", HttpStatus.FORBIDDEN);
        }
        
        user.setAccountLocked(true);
        userRepository.save(user);
        log.warn("Admin locked account: {} (ID: {})", user.getUsername(), userId);
    }

    @Override
    @Transactional
    public void unlockAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found with ID: " + userId, HttpStatus.NOT_FOUND));
        
        user.setAccountLocked(false);
        userRepository.save(user);
        log.info("Admin unlocked account: {} (ID: {})", user.getUsername(), userId);
    }

    @Override
    @Transactional
    public void verifyUserEmail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found with ID: " + userId, HttpStatus.NOT_FOUND));
        
        user.setEmailVerified(true);
        user.setAccountEnabled(true);
        userRepository.save(user);
        log.info("Admin manually verified email for: {} (ID: {})", user.getUsername(), userId);
    }

    @Override
    public long getTotalUsers() {
        return userRepository.count();
    }

    @Override
    public long getTotalUsersByRole(UserRole role) {
        return userRepository.countByUserRole(role);
    }

    @Override
    public long getVerifiedUsers() {
        return userRepository.countByEmailVerifiedTrue();
    }

    @Override
    public long getUnverifiedUsers() {
        return getTotalUsers() - getVerifiedUsers();
    }

    @Override
    public long getLockedUsers() {
        return userRepository.findAll().stream()
                .filter(user -> Boolean.TRUE.equals(user.getAccountLocked()))
                .count();
    }

    // Helper method to convert User to UserDto
    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setUserRole(user.getUserRole());
        dto.setCollege(user.getCollege());
        dto.setGraduationYear(user.getGraduationYear());
        dto.setDegree(user.getDegree());
        dto.setBranch(user.getBranch());
        dto.setCurrentCompany(user.getCurrentCompany());
        dto.setCurrentPosition(user.getCurrentPosition());
        dto.setWorkExperience(user.getWorkExperience());
        dto.setIndustry(user.getIndustry());
        dto.setLinkedinProfile(user.getLinkedinProfile());
        dto.setAchievements(user.getAchievements());
        dto.setBio(user.getBio());
        dto.setProfilePicture(user.getProfilePicture());
        dto.setReputationPoints(user.getReputationPoints());
        dto.setEmailVerified(user.getEmailVerified());
        dto.setAccountEnabled(user.getAccountEnabled());
        dto.setAccountLocked(user.getAccountLocked());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setLastLoginAt(user.getLastLoginAt());
        return dto;
    }
}
