package com.spotfacisa.spotfacisa.studysession;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface StudySessionRepository extends MongoRepository<StudySession, String> {
    List<StudySession> findByStatusAndStartsAtAfterOrderByStartsAtAsc(String status, Instant after);
    List<StudySession> findByCreatorEmailOrderByStartsAtAsc(String email);
}
