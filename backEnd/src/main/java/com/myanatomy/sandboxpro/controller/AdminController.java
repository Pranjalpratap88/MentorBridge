package com.myanatomy.sandboxpro.controller;

import com.myanatomy.sandboxpro.dto.ApiResponse;
import com.myanatomy.sandboxpro.dto.UserDto;
import com.myanatomy.sandboxpro.model.UserRole;
import com.myanatomy.sandboxpro.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    // ═══════════════════════════════════════════════════════════════
    // USER MANAGEMENT
    // ═══════════════════════════════════════════════════════════════

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        log.info("Admin requesting all users");
        List<UserDto> users = adminService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success(
                "Fetched " + users.size() + " users successfully", users));
    }

    @GetMapping("/users/role/{role}")
    public ResponseEntity<ApiResponse<List<UserDto>>> getUsersByRole(@PathVariable UserRole role) {
        log.info("Admin requesting users by role: {}", role);
        List<UserDto> users = adminService.getUsersByRole(role);
        return ResponseEntity.ok(ApiResponse.success(
                "Fetched " + users.size() + " " + role + " users successfully", users));
    }

    @GetMapping("/users/id/{userId}")
    public ResponseEntity<ApiResponse<UserDto>> getUserById(@PathVariable String userId) {
        log.info("Admin requesting user by ID: {}", userId);
        UserDto user = adminService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success("User fetched successfully", user));
    }

    @GetMapping("/users/username/{username}")
    public ResponseEntity<ApiResponse<UserDto>> getUserByUsername(@PathVariable String username) {
        log.info("Admin requesting user by username: {}", username);
        UserDto user = adminService.getUserByUsername(username);
        return ResponseEntity.ok(ApiResponse.success("User fetched successfully", user));
    }

    @GetMapping("/users/email/{email}")
    public ResponseEntity<ApiResponse<UserDto>> getUserByEmail(@PathVariable String email) {
        log.info("Admin requesting user by email: {}", email);
        UserDto user = adminService.getUserByEmail(email);
        return ResponseEntity.ok(ApiResponse.success("User fetched successfully", user));
    }

    // ═══════════════════════════════════════════════════════════════
    // ACCOUNT ACTIONS
    // ═══════════════════════════════════════════════════════════════

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable String userId) {
        log.warn("Admin attempting to delete user: {}", userId);
        adminService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    @PutMapping("/users/{userId}/lock")
    public ResponseEntity<ApiResponse<Void>> lockAccount(@PathVariable String userId) {
        log.warn("Admin attempting to lock user account: {}", userId);
        adminService.lockAccount(userId);
        return ResponseEntity.ok(ApiResponse.success("Account locked successfully", null));
    }

    @PutMapping("/users/{userId}/unlock")
    public ResponseEntity<ApiResponse<Void>> unlockAccount(@PathVariable String userId) {
        log.info("Admin attempting to unlock user account: {}", userId);
        adminService.unlockAccount(userId);
        return ResponseEntity.ok(ApiResponse.success("Account unlocked successfully", null));
    }

    @PutMapping("/users/{userId}/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyUserEmail(@PathVariable String userId) {
        log.info("Admin manually verifying email for user: {}", userId);
        adminService.verifyUserEmail(userId);
        return ResponseEntity.ok(ApiResponse.success("Email verified and account enabled successfully", null));
    }

    // ═══════════════════════════════════════════════════════════════
    // STATISTICS & ANALYTICS
    // ═══════════════════════════════════════════════════════════════

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        log.info("Admin requesting system statistics");
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", adminService.getTotalUsers());
        stats.put("verifiedUsers", adminService.getVerifiedUsers());
        stats.put("unverifiedUsers", adminService.getUnverifiedUsers());
        stats.put("lockedUsers", adminService.getLockedUsers());
        
        // By role
        Map<String, Long> byRole = new HashMap<>();
        byRole.put("students", adminService.getTotalUsersByRole(UserRole.STUDENT));
        byRole.put("seniorStudents", adminService.getTotalUsersByRole(UserRole.SENIOR_STUDENT));
        byRole.put("alumni", adminService.getTotalUsersByRole(UserRole.ALUMNI));
        byRole.put("admins", adminService.getTotalUsersByRole(UserRole.ADMIN));
        stats.put("usersByRole", byRole);
        
        return ResponseEntity.ok(ApiResponse.success("Statistics fetched successfully", stats));
    }

    @GetMapping("/stats/total")
    public ResponseEntity<ApiResponse<Long>> getTotalUsers() {
        long total = adminService.getTotalUsers();
        return ResponseEntity.ok(ApiResponse.success("Total users: " + total, total));
    }

    @GetMapping("/stats/verified")
    public ResponseEntity<ApiResponse<Long>> getVerifiedUsers() {
        long verified = adminService.getVerifiedUsers();
        return ResponseEntity.ok(ApiResponse.success("Verified users: " + verified, verified));
    }

    @GetMapping("/stats/unverified")
    public ResponseEntity<ApiResponse<Long>> getUnverifiedUsers() {
        long unverified = adminService.getUnverifiedUsers();
        return ResponseEntity.ok(ApiResponse.success("Unverified users: " + unverified, unverified));
    }

    @GetMapping("/stats/locked")
    public ResponseEntity<ApiResponse<Long>> getLockedUsers() {
        long locked = adminService.getLockedUsers();
        return ResponseEntity.ok(ApiResponse.success("Locked users: " + locked, locked));
    }

    // ═══════════════════════════════════════════════════════════════
    // HEALTH CHECK
    // ═══════════════════════════════════════════════════════════════

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "operational");
        health.put("message", "Admin panel is running");
        health.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(ApiResponse.success("Admin panel operational", health));
    }
}
