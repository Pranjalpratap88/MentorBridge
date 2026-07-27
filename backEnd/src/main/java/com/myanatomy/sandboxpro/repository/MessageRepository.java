package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.Message;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends MongoRepository<Message, String> {

    // All messages between two users, ordered by time
    @Query("{ $or: [ { 'senderId': ?0, 'receiverId': ?1 }, { 'senderId': ?1, 'receiverId': ?0 } ] }")
    List<Message> findConversation(@Param("a") String userAId, @Param("b") String userBId);

    // Note: Complex aggregation query for latest per conversation needs to be implemented in service layer
    // using MongoTemplate or by fetching all messages and filtering in code
    
    // Unread count from a specific sender
    long countBySenderIdAndReceiverIdAndIsReadFalse(String senderId, String receiverId);

    // Total unread for a user
    long countByReceiverIdAndIsReadFalse(String receiverId);

    // Find messages by sender and receiver
    List<Message> findBySenderIdAndReceiverIdAndIsReadFalse(String senderId, String receiverId);
    
    void deleteBySenderId(String senderId);
    void deleteByReceiverId(String receiverId);
}
