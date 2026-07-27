package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.ResumeReviewEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeReviewRepository extends MongoRepository<ResumeReviewEntity, String> {
    List<ResumeReviewEntity> findByResumeIdOrderByCreatedAtDesc(String resumeId);
    List<ResumeReviewEntity> findByReviewerIdOrderByCreatedAtDesc(String reviewerId);
    Optional<ResumeReviewEntity> findByResumeIdAndReviewerId(String resumeId, String reviewerId);
    long countByResumeId(String resumeId);
    void deleteByResumeId(String resumeId);
    void deleteByReviewerId(String reviewerId);
}
