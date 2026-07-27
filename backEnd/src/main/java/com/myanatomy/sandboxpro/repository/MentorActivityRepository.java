package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.MentorActivity;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MentorActivityRepository extends MongoRepository<MentorActivity, String> {
    
    List<MentorActivity> findByMentorIdOrderByCreatedAtDesc(String mentorId);
    
    List<MentorActivity> findByMentorIdAndActivityDateOrderByCreatedAtDesc(String mentorId, LocalDate date);
    
    Optional<MentorActivity> findByMentorIdAndActivityTypeAndActivityDate(
        String mentorId, 
        MentorActivity.ActivityType type,
        LocalDate date);
    
    @Aggregation(pipeline = {
        "{ $match: { 'mentorId': ?0, 'relatedEntityId': ?1 } }",
        "{ $group: { _id: null, total: { $sum: '$pointsEarned' } } }"
    })
    Integer getTotalPointsFromQuery(@Param("mentorId") String mentorId, @Param("queryId") String queryId);
    
    void deleteByMentorId(String mentorId);
}
