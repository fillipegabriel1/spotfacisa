package com.spotfacisa.spotfacisa.playlist;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@Service
public class PlaylistService {
    private final PlaylistRepository playlists;
    public PlaylistService(PlaylistRepository playlists) { this.playlists = playlists; }

    public List<Playlist> list(String viewer) {
        return playlists.findAll().stream()
                .filter(p -> "PUBLIC".equals(p.getVisibility()) ||
                        (viewer != null && (p.getOwnerEmail().equals(viewer) || "COMMUNITY".equals(p.getVisibility()))))
                .toList();
    }

    public List<Playlist> listMine(String owner) {
        return playlists.findByOwnerEmailOrderByCreatedAtDesc(owner);
    }

    public Playlist get(String id, String viewer) {
        Playlist playlist = playlists.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist nao encontrada."));
        if (!"PUBLIC".equals(playlist.getVisibility()) &&
                (viewer == null || (!playlist.getOwnerEmail().equals(viewer) && "PRIVATE".equals(playlist.getVisibility())))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist nao encontrada.");
        }
        return playlist;
    }

    public Playlist create(Playlist playlist, String owner) {
        playlist.setOwnerEmail(owner);
        validate(playlist);
        return playlists.save(playlist);
    }

    public Playlist update(String id, PlaylistUpdate update, String owner) {
        Playlist playlist = owned(id, owner);
        if (update.title() != null) playlist.setTitle(update.title().trim());
        if (update.context() != null) playlist.setContext(update.context().trim());
        if (update.description() != null) playlist.setDescription(update.description());
        if (update.visibility() != null) playlist.setVisibility(update.visibility());
        validate(playlist);
        return playlists.save(playlist);
    }

    public Playlist addTrack(String id, Playlist.ExternalTrack track, String owner) {
        Playlist playlist = owned(id, owner);
        validateUrl(track.externalUrl());
        playlist.getTracks().add(track);
        return playlists.save(playlist);
    }

    private Playlist owned(String id, String owner) {
        Playlist playlist = playlists.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Playlist nao encontrada."));
        if (!playlist.getOwnerEmail().equals(owner)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente o criador pode alterar a playlist.");
        return playlist;
    }

    private void validate(Playlist playlist) {
        if (!List.of("PRIVATE", "COMMUNITY", "PUBLIC").contains(playlist.getVisibility())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Visibilidade invalida.");
        }
        playlist.getTracks().forEach(track -> validateUrl(track.externalUrl()));
    }

    private void validateUrl(String value) {
        try {
            URI uri = URI.create(value);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) throw new IllegalArgumentException();
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "As faixas devem usar links HTTPS externos validos.");
        }
    }

    public record PlaylistUpdate(String title, String context, String description, String visibility) {}
}
