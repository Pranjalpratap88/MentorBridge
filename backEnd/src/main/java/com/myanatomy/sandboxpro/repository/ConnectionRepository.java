package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.Connection;
import com.myanatomy.sandboxpro.model.Connection.ConnectionStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConnectionRepository extends MongoRepository<Connection, String> {

    // Find connection between two users (either direction)
    @Query("{ $or: [ { 'requesterId': ?0, 'receiverId': ?1 }, { 'requesterId': ?1, 'receiverId': ?0 } ] }")
    Optional<Connection> findBetween(@Param("a") String userAId, @Param("b") String userBId);

    // All accepted connections for a user
    @Query("{ $or: [ { 'requesterId': ?0 }, { 'receiverId': ?0 } ], 'status': 'ACCEPTED' }")
    List<Connection> findAcceptedConnections(@Param("userId") String userId);

    // Pending requests received by a user
    List<Connection> findByReceiverIdAndStatusOrderByCreatedAtDesc(String receiverId, ConnectionStatus status);

    // Pending requests sent by a user
    List<Connection> findByRequesterIdAndStatusOrderByCreatedAtDesc(String requesterId, ConnectionStatus status);

    // Count accepted connections
    @Query(value = "{ $or: [ { 'requesterId': ?0 }, { 'receiverId': ?0 } ], 'status': 'ACCEPTED' }", count = true)
    long countAcceptedConnections(@Param("userId") String userId);
    
    void deleteByRequesterId(String requesterId);
    void deleteByReceiverId(String receiverId);
}
