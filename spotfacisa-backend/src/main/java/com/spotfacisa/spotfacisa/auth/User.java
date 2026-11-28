package com.spotfacisa.spotfacisa.auth;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashMap;
import java.util.Map;

@Document(collection = "users")
public class User {
    @Id
    private String id;

    @Indexed(unique = true)
    private String email;

    private String passwordHash;
    private String role = "STUDENT";
    private String displayName;
    private String course;
    private String period;
    private String musicInterests;
    private String subjects;
    private String studyAvailability;
    private Map<String, String> visibility = new HashMap<>(Map.of(
            "course", "PRIVATE",
            "period", "PRIVATE",
            "musicInterests", "PRIVATE",
            "subjects", "PRIVATE",
            "studyAvailability", "PRIVATE"
    ));

    public User() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public String getMusicInterests() { return musicInterests; }
    public void setMusicInterests(String musicInterests) { this.musicInterests = musicInterests; }
    public String getSubjects() { return subjects; }
    public void setSubjects(String subjects) { this.subjects = subjects; }
    public String getStudyAvailability() { return studyAvailability; }
    public void setStudyAvailability(String studyAvailability) { this.studyAvailability = studyAvailability; }
    public Map<String, String> getVisibility() { return visibility; }
    public void setVisibility(Map<String, String> visibility) { this.visibility = visibility; }
}
