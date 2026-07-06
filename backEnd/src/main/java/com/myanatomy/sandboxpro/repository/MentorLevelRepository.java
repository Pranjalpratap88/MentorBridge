package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.MentorLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MentorLevelRepository extends JpaRepository<MentorLevel, Long> {
    
    Optional<MentorLevel> findByLevelNumber(Integer levelNumber);
    
    List<MentorLevel> findAllByIsActiveTrueOrderByLevelNumberAsc();
    
    @Query("SELECT ml FROM MentorLevel ml WHERE :points >= ml.minPoints AND :points <= ml.maxPoints AND ml.isActive = true")
    Optional<MentorLevel> findLevelByPoints(@Param("points") Integer points);
    
    @Query("SELECT ml FROM MentorLevel ml WHERE ml.levelNumber = :level AND ml.isActive = true")
    Optional<MentorLevel> findActiveLevelByNumber(@Param("level") Integer level);
}
