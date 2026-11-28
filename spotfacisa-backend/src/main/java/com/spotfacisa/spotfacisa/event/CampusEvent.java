package com.spotfacisa.spotfacisa.event;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;

@Document(collection = "campus_events")
public class CampusEvent {
    @Id private String id;
    @JsonIgnore private String organizerEmail;
    private String title;
    private String description;
    private Instant startsAt;
    private String location;
    private String rules;
    private String status = "PUBLISHED";
    private String visibility = "COMMUNITY";
    private String organizerDisplayName;
    public CampusEvent() {}
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOrganizerEmail() { return organizerEmail; }
    public void setOrganizerEmail(String organizerEmail) { this.organizerEmail = organizerEmail; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Instant getStartsAt() { return startsAt; }
    public void setStartsAt(Instant startsAt) { this.startsAt = startsAt; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getRules() { return rules; }
    public void setRules(String rules) { this.rules = rules; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }
    public String getOrganizerDisplayName() { return organizerDisplayName; }
    public void setOrganizerDisplayName(String organizerDisplayName) { this.organizerDisplayName = organizerDisplayName; }
}
