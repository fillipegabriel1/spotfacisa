package com.spotfacisa.spotfacisa.moderation;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface ReportRepository extends MongoRepository<Report, String> {
    boolean existsByReporterEmailAndTargetTypeAndTargetIdAndStatus(String email, String type, String targetId, String status);
    List<Report> findByStatusOrderByCreatedAtAsc(String status);
}
