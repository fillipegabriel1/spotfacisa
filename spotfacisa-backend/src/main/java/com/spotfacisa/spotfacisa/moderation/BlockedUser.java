package com.spotfacisa.spotfacisa.moderation;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.Instant;

@Document(collection = "blocked_users")
@CompoundIndex(name = "blocker_blocked_unique", def = "{'blockerEmail': 1, 'blockedEmail': 1}", unique = true)
public class BlockedUser {
    @Id private String id;
    @JsonIgnore private String blockerEmail;
    @JsonIgnore private String blockedEmail;
    private Instant createdAt = Instant.now();
    public BlockedUser() {}
    public String getId() { return id; }
    public String getBlockerEmail() { return blockerEmail; }
    public void setBlockerEmail(String blockerEmail) { this.blockerEmail = blockerEmail; }
    public String getBlockedEmail() { return blockedEmail; }
    public void setBlockedEmail(String blockedEmail) { this.blockedEmail = blockedEmail; }
    public Instant getCreatedAt() { return createdAt; }
}
