package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.Query;
import com.myanatomy.sandboxpro.model.QueryStatus;
import com.myanatomy.sandboxpro.model.User;
import com.myanatomy.sandboxpro.model.UserRole;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QueryRepository extends MongoRepository<Query, String> {
    
    // ═══════════════════════════════════════════════════════════════
    // COLLEGE-SPECIFIC QUERY METHODS (Primary - Microservice Pattern)
    // ═══════════════════════════════════════════════════════════════
    
    // Get all queries from a specific college
    List<Query> findByCollegeOrderByCreatedAtDesc(String college);
    
    // Get queries by college and status
    List<Query> findByCollegeAndStatusOrderByCreatedAtDesc(String college, QueryStatus status);
    
    // Search queries within college by keyword (title or content)
    @org.springframework.data.mongodb.repository.Query("{ 'college': ?0, $or: [ { 'title': { $regex: ?1, $options: 'i' } }, { 'content': { $regex: ?1, $options: 'i' } } ] }")
    List<Query> searchByCollegeAndKeyword(@Param("college") String college, 
                                          @Param("keyword") String keyword);
    
    // Get popular queries within college
    List<Query> findByCollegeAndIsPopularTrueOrderByPopularCountDesc(String college);
    
    // Get queries by college and tags
    List<Query> findByCollegeAndTagsContainingOrderByCreatedAtDesc(String college, String tag);
    
    // Count queries in a college
    long countByCollege(String college);
    
    // ═══════════════════════════════════════════════════════════════
    // USER-SPECIFIC METHODS
    // ═══════════════════════════════════════════════════════════════
    
    List<Query> findByStudentIdOrderByCreatedAtDesc(String studentId);
    List<Query> findByAssignedToIdOrderByCreatedAtDesc(String assignedToId);
    
    // ═══════════════════════════════════════════════════════════════
    // ADMIN/GLOBAL METHODS (Not filtered by college)
    // ═══════════════════════════════════════════════════════════════
    
    List<Query> findByStatusOrderByCreatedAtDesc(QueryStatus status);
    List<Query> findByIsPopularTrueOrderByPopularCountDesc();
    long countByTagsContaining(String tag);
    
    // Legacy methods (kept for backwards compatibility)
    List<Query> findByTagsContainingOrderByCreatedAtDesc(String tag);
    List<Query> findByTargetRoleOrderByCreatedAtDesc(UserRole targetRole);
    List<Query> findByAssignedToIdIsNullOrderByCreatedAtDesc();
}
