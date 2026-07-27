package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.UserDto;
import com.myanatomy.sandboxpro.model.UserRole;

import java.util.List;
import java.util.Map;

public interface UserService {
    UserDto getProfile(String usernameOrEmail);
    UserDto updateProfile(String usernameOrEmail, UserDto userDto);
    List<UserDto> getLeaderboard();
    List<UserDto> getUsersByRole(UserRole role);
    List<UserDto> getNetworkUsers(String usernameOrEmail);
    List<UserDto> searchExperts(String currentUsername, String role, String industry, String college);
    Map<String, Object> getDashboardStats(String username);
    List<UserDto> searchUsersForQuery(String currentUsername, List<String> roles,
                                      String college, String company,
                                      String industry, Integer minReputation,
                                      int limit);
    List<UserDto> getAllUsers();
    UserDto toggleUserLock(String userId);
    UserDto toggleUserEnable(String userId);
    Map<String, Object> getAdminStats();
    
    // Self account management
    void deleteOwnAccount(String usernameOrEmail);
}
