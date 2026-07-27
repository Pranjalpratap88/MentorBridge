package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.Feedback;
import com.myanatomy.sandboxpro.model.Feedback.FeedbackCategory;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeedbackRepository extends MongoRepository<Feedback, String> {
    List<Feedback> findByOrderByCreatedAtDesc();
    List<Feedback> findByIsReviewedFalseOrderByCreatedAtDesc();
    List<Feedback> findByIsReviewedTrueOrderByCreatedAtDesc();
    List<Feedback> findByCategoryOrderByCreatedAtDesc(FeedbackCategory category);
    List<Feedback> findByRatingOrderByCreatedAtDesc(Integer rating);
    long countByIsReviewedFalse();
    long countByRating(Integer rating);
    
    @Aggregation(pipeline = { "{ $group: { _id: null, avgRating: { $avg: '$rating' } } }" })
    Double getAverageRating();
    
    List<Feedback> findByUserIdOrderByCreatedAtDesc(String userId);
    
    void deleteByUserId(String userId);
}
