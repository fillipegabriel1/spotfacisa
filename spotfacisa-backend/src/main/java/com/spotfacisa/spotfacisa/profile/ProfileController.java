package com.spotfacisa.spotfacisa.profile;

import com.spotfacisa.spotfacisa.auth.AuthService;
import com.spotfacisa.spotfacisa.auth.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/profiles")
public class ProfileController {
    private static final Set<String> OPTIONAL_FIELDS = Set.of("course", "period", "musicInterests", "subjects", "studyAvailability");
    private final AuthService authService;
    private final com.spotfacisa.spotfacisa.auth.UserRepository users;

    public ProfileController(AuthService authService, com.spotfacisa.spotfacisa.auth.UserRepository users) {
        this.authService = authService;
        this.users = users;
    }

    @GetMapping("/me")
    public ProfileView me(Authentication authentication) {
        return view(authService.findByEmail(authentication.getName()), true);
    }

    @PatchMapping("/me")
    public ProfileView update(Authentication authentication, @Valid @RequestBody ProfileUpdate update) {
        User user = authService.findByEmail(authentication.getName());
        if (update.displayName() != null) user.setDisplayName(update.displayName().trim());
        if (update.course() != null) user.setCourse(update.course().trim());
        if (update.period() != null) user.setPeriod(update.period().trim());
        if (update.musicInterests() != null) user.setMusicInterests(update.musicInterests().trim());
        if (update.subjects() != null) user.setSubjects(update.subjects().trim());
        if (update.studyAvailability() != null) user.setStudyAvailability(update.studyAvailability().trim());
        if (update.visibility() != null) {
            if (!OPTIONAL_FIELDS.containsAll(update.visibility().keySet()) ||
                    update.visibility().values().stream().anyMatch(value -> value == null || !Set.of("PRIVATE", "COMMUNITY", "PUBLIC").contains(value))) {
                throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Configuracao de visibilidade invalida.");
            }
            user.getVisibility().putAll(update.visibility());
        }
        return view(users.save(user), true);
    }

    @GetMapping("/{id}")
    public ProfileView get(@PathVariable String id, Authentication authentication) {
        User viewer = authService.findByEmail(authentication.getName());
        User subject = users.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Perfil nao encontrado."));
        return view(subject, viewer.getId().equals(subject.getId()));
    }

    private ProfileView view(User user, boolean owner) {
        Map<String, String> visibility = user.getVisibility();
        return new ProfileView(user.getId(), user.getDisplayName(),
                allowed("course", visibility, owner) ? user.getCourse() : null,
                allowed("period", visibility, owner) ? user.getPeriod() : null,
                allowed("musicInterests", visibility, owner) ? user.getMusicInterests() : null,
                allowed("subjects", visibility, owner) ? user.getSubjects() : null,
                allowed("studyAvailability", visibility, owner) ? user.getStudyAvailability() : null,
                owner ? visibility : Map.of());
    }

    private boolean allowed(String field, Map<String, String> visibility, boolean owner) {
        return owner || "COMMUNITY".equals(visibility.get(field)) || "PUBLIC".equals(visibility.get(field));
    }

    public record ProfileUpdate(
            @Size(min = 2, max = 80) String displayName,
            @Size(max = 120) String course,
            @Size(max = 40) String period,
            @Size(max = 500) String musicInterests,
            @Size(max = 500) String subjects,
            @Size(max = 300) String studyAvailability,
            Map<String, String> visibility) {}

    public record ProfileView(String id, String displayName, String course, String period,
                              String musicInterests, String subjects, String studyAvailability,
                              Map<String, String> visibility) {}
}
