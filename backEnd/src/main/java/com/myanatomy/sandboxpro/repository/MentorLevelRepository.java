package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.MentorLevel;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MentorLevelRepository extends MongoRepository<MentorLevel, String> {
    
    Optional<MentorLevel> findByLevelNumber(Integer levelNumber);
    
    List<MentorLevel> findAllByIsActiveTrueOrderByLevelNumberAsc();
    
    @Query("{ 'minPoints': { $lte: ?0 }, 'maxPoints': { $gte: ?0 }, 'isActive': true }")
    Optional<MentorLevel> findLevelByPoints(@Param("points") Integer points);
    
    @Query("{ 'levelNumber': ?0, 'isActive': true }")
    Optional<MentorLevel> findActiveLevelByNumber(@Param("level") Integer level);
}
