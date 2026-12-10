package com.spotfacisa.spotfacisa.event;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.spotfacisa.spotfacisa.auth.AuthService;
import java.time.Instant;
import java.util.List;

@Service
public class CampusEventService {
    private final CampusEventRepository events;
    private final AuthService authService;
    public CampusEventService(CampusEventRepository events, AuthService authService) { this.events = events; this.authService = authService; }

    public List<CampusEvent> list(String viewer) { return events.findByStatusAndStartsAtAfterOrderByStartsAtAsc("PUBLISHED", Instant.now()).stream()
            .filter(event -> "PUBLIC".equals(event.getVisibility()) || viewer != null).toList(); }
    public List<CampusEvent> listMine(String organizer) { return events.findByOrganizerEmailOrderByStartsAtDesc(organizer); }
    public CampusEvent get(String id, String viewer) { return events.findById(id)
            .filter(e -> "PUBLISHED".equals(e.getStatus()))
            .filter(e -> "PUBLIC".equals(e.getVisibility()) || viewer != null)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento nao encontrado.")); }
    public CampusEvent create(CampusEvent event, String organizer) {
        if (!java.util.Set.of("COMMUNITY", "PUBLIC").contains(event.getVisibility())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Visibilidade do evento invalida.");
        }
        event.setOrganizerEmail(organizer);
        event.setOrganizerDisplayName(authService.findByEmail(organizer).getDisplayName());
        return events.save(event);
    }
    public CampusEvent cancel(String id, String actor) {
        CampusEvent event = events.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento nao encontrado."));
        if (!event.getOrganizerEmail().equals(actor)) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente o organizador pode cancelar o evento.");
        event.setStatus("CANCELLED");
        return events.save(event);
    }
}
