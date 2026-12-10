package com.spotfacisa.spotfacisa.playlist;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/playlists")
public class PlaylistController {
    private final PlaylistService service;
    public PlaylistController(PlaylistService service) { this.service = service; }

    @GetMapping
    public List<Playlist> list(Authentication authentication) { return service.list(authentication == null ? null : authentication.getName()); }

    @GetMapping("/mine")
    public List<Playlist> mine(Authentication authentication) { return service.listMine(authentication.getName()); }

    @GetMapping("/{id}")
    public Playlist get(@PathVariable String id, Authentication authentication) { return service.get(id, authentication == null ? null : authentication.getName()); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Playlist create(@Valid @RequestBody CreateRequest request, Authentication authentication) {
        Playlist playlist = new Playlist();
        playlist.setTitle(request.title().trim());
        playlist.setContext(request.context().trim());
        playlist.setDescription(request.description());
        playlist.setVisibility(request.visibility() == null ? "PRIVATE" : request.visibility());
        return service.create(playlist, authentication.getName());
    }

    @PatchMapping("/{id}")
    public Playlist update(@PathVariable String id, @RequestBody PlaylistService.PlaylistUpdate update, Authentication authentication) {
        return service.update(id, update, authentication.getName());
    }

    @PostMapping("/{id}/tracks")
    public Playlist addTrack(@PathVariable String id, @Valid @RequestBody TrackRequest request, Authentication authentication) {
        return service.addTrack(id, new Playlist.ExternalTrack(request.title(), request.artist(), request.provider(), request.externalUrl()), authentication.getName());
    }

    public record CreateRequest(@NotBlank @Size(max=120) String title, @NotBlank @Size(max=80) String context,
                                @Size(max=1000) String description, String visibility) {}
    public record TrackRequest(@NotBlank @Size(max=160) String title, @Size(max=160) String artist,
                              @Size(max=80) String provider, @NotBlank @Size(max=1000) String externalUrl) {}
}
