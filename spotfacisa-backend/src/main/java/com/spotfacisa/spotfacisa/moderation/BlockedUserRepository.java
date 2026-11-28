package com.spotfacisa.spotfacisa.moderation;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface BlockedUserRepository extends MongoRepository<BlockedUser, String> {
    boolean existsByBlockerEmailAndBlockedEmail(String blocker, String blocked);
    Optional<BlockedUser> findByBlockerEmailAndBlockedEmail(String blocker, String blocked);
}
