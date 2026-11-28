package com.spotfacisa.spotfacisa.moderation;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import com.spotfacisa.spotfacisa.auth.UserRepository;
import com.spotfacisa.spotfacisa.event.CampusEventRepository;
import com.spotfacisa.spotfacisa.playlist.PlaylistRepository;
import com.spotfacisa.spotfacisa.studysession.StudySessionRepository;

@Service
public class ReportService {
    private static final Set<String> TARGETS = Set.of("PROFILE", "SESSION", "EVENT", "PLAYLIST", "SPOTCAST");
    private static final Set<String> REASONS = Set.of("COPYRIGHT", "PRIVACY", "HARASSMENT", "SPAM", "HARMFUL", "OTHER");
    private static final Set<String> DECISIONS = Set.of("NO_ACTION", "HIDE_TEMPORARILY", "REMOVE", "WARN", "OTHER");
    private final ReportRepository reports;
    private final UserRepository users;
    private final StudySessionRepository sessions;
    private final CampusEventRepository events;
    private final PlaylistRepository playlists;
    public ReportService(ReportRepository reports, UserRepository users, StudySessionRepository sessions,
                         CampusEventRepository events, PlaylistRepository playlists) {
        this.reports = reports; this.users = users; this.sessions = sessions; this.events = events; this.playlists = playlists;
    }

    public Report create(String reporter, String targetType, String targetId, String reason, String details) {
        if (!TARGETS.contains(targetType) || !REASONS.contains(reason)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo ou motivo da denuncia invalido.");
        if (!targetExists(targetType, targetId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Conteudo denunciado nao encontrado.");
        if (reports.existsByReporterEmailAndTargetTypeAndTargetIdAndStatus(reporter, targetType, targetId, "OPEN")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ja existe uma denuncia aberta sua para este conteudo.");
        }
        Report report = new Report(); report.setReporterEmail(reporter); report.setTargetType(targetType); report.setTargetId(targetId); report.setReason(reason); report.setDetails(details);
        return reports.save(report);
    }

    private boolean targetExists(String type, String id) {
        return switch (type) {
            case "PROFILE" -> users.existsById(id);
            case "SESSION" -> sessions.existsById(id);
            case "EVENT" -> events.existsById(id);
            case "PLAYLIST" -> playlists.existsById(id);
            // Spotcast permanece fora do escopo desta implementacao.
            case "SPOTCAST" -> false;
            default -> false;
        };
    }

    public List<Report> queue() { return reports.findByStatusOrderByCreatedAtAsc("OPEN"); }

    public Report decide(String id, String moderator, String decision, String justification) {
        if (!DECISIONS.contains(decision)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Decisao de moderacao invalida.");
        if (justification == null || justification.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A justificativa e obrigatoria.");
        Report report = reports.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Denuncia nao encontrada."));
        if (!"OPEN".equals(report.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta denuncia ja foi analisada.");
        report.setDecision(decision); report.setJustification(justification.trim()); report.setReviewedBy(moderator); report.setStatus("RESOLVED"); report.setResolvedAt(Instant.now());
        // Denunciar nunca remove o conteudo automaticamente; a decisao fica registrada para a acao humana prevista na politica.
        return reports.save(report);
    }
}
