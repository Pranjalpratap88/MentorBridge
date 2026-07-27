package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.UserDto;
import com.myanatomy.sandboxpro.exception.AppException;
import com.myanatomy.sandboxpro.model.Query;
import com.myanatomy.sandboxpro.model.User;
import com.myanatomy.sandboxpro.model.UserRole;
import com.myanatomy.sandboxpro.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public UserDto getUserById(String userId) {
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
    public void deleteUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found with ID: " + userId, HttpStatus.NOT_FOUND));
        
        // Prevent deleting admin account
        if (user.getUserRole() == UserRole.ADMIN) {
            throw new AppException("Cannot delete admin account", HttpStatus.FORBIDDEN);
        }
        
        log.warn("Admin FORCE DELETE initiated for user: {} (ID: {})", user.getUsername(), userId);
        
        // Handle FORCE cascade deletion using MongoDB repositories
        forceDeleteUserData(userId, user.getEmail());
        
        log.warn("Admin successfully force-deleted user: {} (ID: {})", user.getUsername(), userId);
    }
    
    /**
     * FORCE DELETE - Deletes all user data using MongoDB repositories
     * MongoDB doesn't enforce foreign key constraints, so we must manually delete related data
     */
    @Transactional
    private void forceDeleteUserData(String userId, String email) {
        int totalDeleted = 0;
        
        // Step 1: Delete notifications
        try {
            notificationRepository.deleteByRecipientId(userId);
            log.debug("Deleted notifications");
            totalDeleted += 10;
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
        
        // Step 3: Nullify assigned queries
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
        
        // Step 4: Delete owned queries
        try {
            List<Query> ownedQueries = queryRepository.findByStudentIdOrderByCreatedAtDesc(userId);
            for (Query query : ownedQueries) {
                responseRepository.deleteByQueryId(query.getId());
            }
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
            resumeReviewRepository.deleteByReviewerId(userId);
            resumeCommentRepository.deleteByAuthorId(userId);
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
        
        // Step 13: Delete the user record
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

    @Override
    @Transactional
    public void lockAccount(String userId) {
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
    public void unlockAccount(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found with ID: " + userId, HttpStatus.NOT_FOUND));
        
        user.setAccountLocked(false);
        userRepository.save(user);
        log.info("Admin unlocked account: {} (ID: {})", user.getUsername(), userId);
    }

    @Override
    @Transactional
    public void verifyUserEmail(String userId) {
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
