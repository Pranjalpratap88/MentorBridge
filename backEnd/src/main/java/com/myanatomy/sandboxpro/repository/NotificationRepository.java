package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends MongoRepository<Notification, String> {

    List<Notification> findByRecipientIdOrderByCreatedAtDesc(String recipientId);

    List<Notification> findByRecipientIdAndIsReadFalseOrderByCreatedAtDesc(String recipientId);

    long countByRecipientIdAndIsReadFalse(String recipientId);

    // Note: Batch update needs to be implemented in service layer using MongoTemplate
    List<Notification> findByRecipientIdAndIsReadFalse(String recipientId);
    
    void deleteByRecipientId(String recipientId);
}
