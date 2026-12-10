package com.spotfacisa.spotfacisa.event;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.Instant;
import java.util.List;

public interface CampusEventRepository extends MongoRepository<CampusEvent, String> {
    List<CampusEvent> findByStatusAndStartsAtAfterOrderByStartsAtAsc(String status, Instant after);
    List<CampusEvent> findByOrganizerEmailOrderByStartsAtDesc(String organizerEmail);
}
