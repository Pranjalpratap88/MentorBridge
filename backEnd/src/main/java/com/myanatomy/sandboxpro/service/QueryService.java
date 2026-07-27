package com.myanatomy.sandboxpro.service;

import com.myanatomy.sandboxpro.dto.QueryDto;
import com.myanatomy.sandboxpro.dto.ResponseDto;
import com.myanatomy.sandboxpro.model.UserRole;

import java.util.List;

public interface QueryService {
    
    // ═══════════════════════════════════════════════════════════════
    // COLLEGE-BASED QUERY OPERATIONS (Primary - Microservice Pattern)
    // ═══════════════════════════════════════════════════════════════
    
    // Get all queries from current user's college
    List<QueryDto> getCollegeQueries(String username);
    
    // Search queries within college by keyword
    List<QueryDto> searchCollegeQueries(String username, String keyword);
    
    // Get popular queries from college
    List<QueryDto> getPopularCollegeQueries(String username);
    
    // Get college queries by status
    List<QueryDto> getCollegeQueriesByStatus(String username, String status);
    
    // ═══════════════════════════════════════════════════════════════
    // QUERY CRUD OPERATIONS
    // ═══════════════════════════════════════════════════════════════
    
    QueryDto createQuery(QueryDto queryDto, String username);
    QueryDto getQueryById(String id, String username); // Added username for college verification
    List<QueryDto> getMyQueries(String username);
    List<QueryDto> getAssignedQueries(String username);
    QueryDto toggleUpvote(String queryId, String username);
    
    // ═══════════════════════════════════════════════════════════════
    // RESPONSE OPERATIONS
    // ═══════════════════════════════════════════════════════════════
    
    ResponseDto submitResponse(String queryId, ResponseDto responseDto, String mentorUsername);
    void markAsBestAnswer(String responseId, String studentUsername);
    void rateResponse(String responseId, Integer rating);
    void markSatisfiedWithCommunityAnswer(String queryId, String studentUsername);
    void resendQueryToExpert(String queryId, String expertId, String studentUsername);
    
    // ═══════════════════════════════════════════════════════════════
    // LEGACY/ADMIN METHODS (Global, not college-filtered)
    // ═══════════════════════════════════════════════════════════════
    
    List<QueryDto> getAllQueries(); // Admin only
    List<QueryDto> getPopularQueries(); // Admin only
    List<QueryDto> getQueriesByTag(String tag); // Legacy
    List<QueryDto> getQueriesForRole(UserRole role); // Legacy
    List<QueryDto> getUnresolvedQueries(); // Admin only
}

