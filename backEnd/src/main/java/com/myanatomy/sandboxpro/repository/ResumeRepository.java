package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.Resume;
import com.myanatomy.sandboxpro.model.Resume.ResumeStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResumeRepository extends MongoRepository<Resume, String> {
    List<Resume> findByOwnerIdAndStatusNotOrderByUploadedAtDesc(String ownerId, ResumeStatus status);
    List<Resume> findByOwnerIdAndStatusOrderByUploadedAtDesc(String ownerId, ResumeStatus status);

    // Find resumes open for review that are visible to a given role
    @Query("{ 'reviewRequestOpen': true, 'status': 'ACTIVE', 'visibleToRoles': { $regex: ?0 } }")
    List<Resume> findOpenForReviewByRole(@Param("role") String role);

    // Find all resumes open for review (for seniors/alumni to browse)
    @Query("{ 'reviewRequestOpen': true, 'status': 'ACTIVE' }")
    List<Resume> findAllOpenForReview();
    
    void deleteByOwnerId(String ownerId);
}
