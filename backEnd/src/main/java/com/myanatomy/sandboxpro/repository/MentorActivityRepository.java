package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.MentorActivity;
import com.myanatomy.sandboxpro.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MentorActivityRepository extends JpaRepository<MentorActivity, Long> {
    
    List<MentorActivity> findByMentorOrderByCreatedAtDesc(User mentor);
    
    List<MentorActivity> findByMentorAndActivityDateOrderByCreatedAtDesc(User mentor, LocalDate date);
    
    @Query("SELECT ma FROM MentorActivity ma WHERE ma.mentor = :mentor AND ma.activityType = :type AND ma.activityDate = :date")
    Optional<MentorActivity> findDailyActivityBonus(@Param("mentor") User mentor, 
                                                     @Param("type") MentorActivity.ActivityType type,
                                                     @Param("date") LocalDate date);
    
    @Query("SELECT SUM(ma.pointsEarned) FROM MentorActivity ma WHERE ma.mentor = :mentor AND ma.relatedEntityId = :queryId")
    Integer getTotalPointsFromQuery(@Param("mentor") User mentor, @Param("queryId") Long queryId);
}
