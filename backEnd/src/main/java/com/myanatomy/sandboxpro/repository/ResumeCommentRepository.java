package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.ResumeComment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResumeCommentRepository extends MongoRepository<ResumeComment, String> {
    List<ResumeComment> findByReviewIdOrderByCreatedAtAsc(String reviewId);
    void deleteByReviewId(String reviewId);
    void deleteByAuthorId(String authorId);
}
