package com.spotfacisa.spotfacisa.studysession;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/study-sessions")
public class StudySessionController {
    private final StudySessionService service;
    public StudySessionController(StudySessionService service) { this.service = service; }

    @GetMapping
    public List<SessionView> list(Authentication authentication) { return service.list().stream().map(session -> view(session, authentication.getName())).toList(); }

    @GetMapping("/mine")
    public List<SessionView> mine(Authentication authentication) {
        return service.listCreatedBy(authentication.getName()).stream()
                .map(session -> view(session, authentication.getName())).toList();
    }

    @GetMapping("/{id}")
    public SessionView get(@PathVariable String id, Authentication authentication) { return view(service.get(id), authentication.getName()); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionView create(@Valid @RequestBody CreateRequest request, Authentication authentication) {
        StudySession session = new StudySession();
        session.setTitle(request.title().trim());
        session.setDescription(request.description());
        session.setStartsAt(request.startsAt());
        session.setDurationMinutes(request.durationMinutes());
        session.setModality(request.modality());
        session.setLocationOrLink(request.locationOrLink());
        session.setCapacity(request.capacity());
        return view(service.create(session, authentication.getName()), authentication.getName());
    }

    @PostMapping("/{id}/participants/me")
    public SessionView join(@PathVariable String id, Authentication authentication) {
        return view(service.join(id, authentication.getName()), authentication.getName());
    }

    @DeleteMapping("/{id}/participants/me")
    public SessionView leave(@PathVariable String id, Authentication authentication) {
        return view(service.leave(id, authentication.getName()), authentication.getName());
    }

    @DeleteMapping("/{id}")
    public SessionView cancel(@PathVariable String id, Authentication authentication) {
        return view(service.cancel(id, authentication.getName()), authentication.getName());
    }

    private SessionView view(StudySession session, String email) {
        return new SessionView(session.getId(), session.getTitle(), session.getDescription(), session.getStartsAt(),
                session.getDurationMinutes(), session.getModality(), session.getLocationOrLink(), session.getCapacity(),
                session.getParticipantCount(), session.getStatus(), session.getParticipantEmails().contains(email),
                session.getCreatorEmail().equals(email));
    }

    public record SessionView(String id, String title, String description, Instant startsAt, int durationMinutes,
                              String modality, String locationOrLink, int capacity, int participantCount,
                              String status, boolean isParticipant, boolean isCreator) {}

    public record CreateRequest(
            @NotBlank @Size(max = 120) String title,
            @Size(max = 1000) String description,
            @NotNull @Future Instant startsAt,
            @Min(15) @Max(600) int durationMinutes,
            @NotBlank String modality,
            @Size(max = 500) String locationOrLink,
            @Min(1) @Max(100) int capacity) {
        public CreateRequest {
            if (modality == null || !Set.of("IN_PERSON", "ONLINE").contains(modality)) {
                throw new IllegalArgumentException("Modalidade deve ser IN_PERSON ou ONLINE.");
            }
            if ("IN_PERSON".equals(modality) && (locationOrLink == null || locationOrLink.isBlank())) {
                throw new IllegalArgumentException("Informe o local da sessao presencial.");
            }
            if ("ONLINE".equals(modality) && locationOrLink != null && !locationOrLink.isBlank() && !locationOrLink.startsWith("https://")) {
                throw new IllegalArgumentException("O link online deve utilizar HTTPS.");
            }
        }
    }
}
