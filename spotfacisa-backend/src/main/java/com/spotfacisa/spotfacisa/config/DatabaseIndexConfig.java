package com.spotfacisa.spotfacisa.config;

import com.spotfacisa.spotfacisa.auth.User;
import com.spotfacisa.spotfacisa.moderation.BlockedUser;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@Configuration
public class DatabaseIndexConfig {
    @Bean
    ApplicationRunner createRequiredIndexes(MongoTemplate mongo) {
        return args -> {
            mongo.indexOps(User.class).createIndex(new Index().on("email", Sort.Direction.ASC).unique().named("users_email_unique"));
            mongo.indexOps(BlockedUser.class).createIndex(new Index()
                    .on("blockerEmail", Sort.Direction.ASC)
                    .on("blockedEmail", Sort.Direction.ASC)
                    .unique().named("blocked_users_pair_unique"));
        };
    }
}
