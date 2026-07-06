package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.UserDto;
import com.myanatomy.sandboxpro.model.UserRole;

import java.util.List;

public interface AdminService {
    
    // User Management
    List<UserDto> getAllUsers();
    List<UserDto> getUsersByRole(UserRole role);
    UserDto getUserById(Long userId);
    UserDto getUserByUsername(String username);
    UserDto getUserByEmail(String email);
    
    // Account Actions
    void deleteUser(Long userId);
    void lockAccount(Long userId);
    void unlockAccount(Long userId);
    void verifyUserEmail(Long userId);
    
    // Statistics
    long getTotalUsers();
    long getTotalUsersByRole(UserRole role);
    long getVerifiedUsers();
    long getUnverifiedUsers();
    long getLockedUsers();
}
