package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.OtpVerification;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends MongoRepository<OtpVerification, String> {
    
    Optional<OtpVerification> findByEmailAndOtpAndTypeAndUsedFalse(
        String email, String otp, OtpVerification.OtpType type);
    
    Optional<OtpVerification> findFirstByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(
        String email, OtpVerification.OtpType type);
    
    // Note: Batch operations need to be implemented in service layer using MongoTemplate
    @Query("{ 'expiryTime': { $lt: ?0 } }")
    List<OtpVerification> findExpiredOtps(LocalDateTime now);
    
    List<OtpVerification> findByEmailAndType(String email, OtpVerification.OtpType type);
}