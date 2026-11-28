package com.spotfacisa.spotfacisa.playlist;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "playlists")
public class Playlist {
    @Id private String id;
    @JsonIgnore private String ownerEmail;
    private String title;
    private String context;
    private String description;
    private String visibility = "PRIVATE";
    private List<ExternalTrack> tracks = new ArrayList<>();
    private Instant createdAt = Instant.now();

    public Playlist() {}
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContext() { return context; }
    public void setContext(String context) { this.context = context; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }
    public List<ExternalTrack> getTracks() { return tracks; }
    public void setTracks(List<ExternalTrack> tracks) { this.tracks = tracks; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public record ExternalTrack(String title, String artist, String provider, String externalUrl) {}
}
