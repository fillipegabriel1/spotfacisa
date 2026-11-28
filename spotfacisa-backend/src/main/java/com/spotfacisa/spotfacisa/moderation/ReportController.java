package com.spotfacisa.spotfacisa.moderation;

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
public class ReportController {
    private final ReportService service;
    public ReportController(ReportService service) { this.service = service; }

    @PostMapping("/api/v1/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public Report create(@Valid @RequestBody CreateRequest request, Authentication authentication) {
        return service.create(authentication.getName(), request.targetType(), request.targetId(), request.reason(), request.details());
    }

    @GetMapping("/api/v1/moderation/reports")
    public List<Report> queue() { return service.queue(); }

    @PatchMapping("/api/v1/moderation/reports/{id}")
    public Report decide(@PathVariable String id, @Valid @RequestBody DecisionRequest request, Authentication authentication) {
        return service.decide(id, authentication.getName(), request.decision(), request.justification());
    }

    public record CreateRequest(@NotBlank String targetType, @NotBlank @Size(max=100) String targetId,
                                @NotBlank String reason, @Size(max=1000) String details) {}
    public record DecisionRequest(@NotBlank String decision, @NotBlank @Size(max=1000) String justification) {}
}
