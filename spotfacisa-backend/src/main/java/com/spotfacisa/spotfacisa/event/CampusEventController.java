package com.spotfacisa.spotfacisa.event;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
public class CampusEventController {
    private final CampusEventService service;
    public CampusEventController(CampusEventService service) { this.service = service; }
    @GetMapping public List<CampusEvent> list(Authentication authentication) { return service.list(authentication == null ? null : authentication.getName()); }
    @GetMapping("/mine") public List<CampusEvent> mine(Authentication authentication) { return service.listMine(authentication.getName()); }
    @GetMapping("/{id}") public CampusEvent get(@PathVariable String id, Authentication authentication) { return service.get(id, authentication == null ? null : authentication.getName()); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CampusEvent create(@Valid @RequestBody CreateRequest request, Authentication authentication) {
        CampusEvent event = new CampusEvent(); event.setTitle(request.title().trim()); event.setDescription(request.description()); event.setStartsAt(request.startsAt()); event.setLocation(request.location().trim()); event.setRules(request.rules());
        event.setVisibility(request.visibility() == null ? "COMMUNITY" : request.visibility());
        return service.create(event, authentication.getName());
    }
    @DeleteMapping("/{id}") public CampusEvent cancel(@PathVariable String id, Authentication authentication) { return service.cancel(id, authentication.getName()); }
    public record CreateRequest(@NotBlank @Size(max=160) String title, @Size(max=1500) String description,
                                @NotNull @Future Instant startsAt, @NotBlank @Size(max=240) String location,
                                @Size(max=1000) String rules, String visibility) {}
}
