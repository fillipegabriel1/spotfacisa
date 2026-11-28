package com.spotfacisa.spotfacisa.studysession;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Document(collection = "study_sessions")
public class StudySession {
    @Id private String id;
    @JsonIgnore private String creatorEmail;
    private String title;
    private String description;
    private Instant startsAt;
    private int durationMinutes;
    private String modality;
    private String locationOrLink;
    private int capacity;
    private int participantCount;
    private Set<String> participantEmails = new HashSet<>();
    private String status = "OPEN";

    public StudySession() {}
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCreatorEmail() { return creatorEmail; }
    public void setCreatorEmail(String creatorEmail) { this.creatorEmail = creatorEmail; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Instant getStartsAt() { return startsAt; }
    public void setStartsAt(Instant startsAt) { this.startsAt = startsAt; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getModality() { return modality; }
    public void setModality(String modality) { this.modality = modality; }
    public String getLocationOrLink() { return locationOrLink; }
    public void setLocationOrLink(String locationOrLink) { this.locationOrLink = locationOrLink; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public int getParticipantCount() { return participantCount; }
    public void setParticipantCount(int participantCount) { this.participantCount = participantCount; }
    public Set<String> getParticipantEmails() { return participantEmails; }
    public void setParticipantEmails(Set<String> participantEmails) { this.participantEmails = participantEmails; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
