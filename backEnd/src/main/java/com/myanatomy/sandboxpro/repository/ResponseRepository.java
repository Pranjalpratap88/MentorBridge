package com.myanatomy.sandboxpro.repository;

import com.myanatomy.sandboxpro.model.Response;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResponseRepository extends MongoRepository<Response, String> {
    List<Response> findByQueryIdOrderByCreatedAtDesc(String queryId);
    List<Response> findByQueryIdOrderByCreatedAtAsc(String queryId);
    List<Response> findByMentorIdOrderByCreatedAtDesc(String mentorId);
    long countByQueryId(String queryId);
    void deleteByQueryId(String queryId);
    void deleteByMentorId(String mentorId);
}
