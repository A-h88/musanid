package com.musanid.helpdesk.web.api;

import com.musanid.helpdesk.ai.ClassificationResult;
import com.musanid.helpdesk.ai.PriorityDecision;
import com.musanid.helpdesk.domain.KnowledgeArticle;
import com.musanid.helpdesk.domain.Ticket;
import com.musanid.helpdesk.domain.User;
import com.musanid.helpdesk.service.DashboardService;
import com.musanid.helpdesk.service.DashboardStats;
import com.musanid.helpdesk.service.TicketService;
import com.musanid.helpdesk.web.CurrentUser;
import com.musanid.helpdesk.web.dto.ClassifyRequest;
import com.musanid.helpdesk.web.dto.ClassifyResponse;
import com.musanid.helpdesk.web.dto.CommentRequest;
import com.musanid.helpdesk.web.dto.StatusUpdateRequest;
import com.musanid.helpdesk.web.dto.TicketRequest;
import com.musanid.helpdesk.web.dto.TicketResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * RESTful API (JSON). Authentication: HTTP Basic.
 *
 * GET    /api/tickets              list tickets visible to the caller
 * GET    /api/tickets/{id}         one ticket
 * POST   /api/tickets              create a ticket (201 + Location header)
 * PATCH  /api/tickets/{id}/status  change status
 * POST   /api/tickets/{id}/comments add a comment
 * POST   /api/classify             preview the AI category, priority and suggestions
 * GET    /api/stats                dashboard numbers (ADMIN only)
 *
 * Owner: Talal Al-Otaibi (REST API).
 */
@RestController
@RequestMapping("/api")
public class TicketApiController {

    private final TicketService ticketService;
    private final DashboardService dashboardService;
    private final CurrentUser currentUser;

    public TicketApiController(TicketService ticketService, DashboardService dashboardService,
                               CurrentUser currentUser) {
        this.ticketService = ticketService;
        this.dashboardService = dashboardService;
        this.currentUser = currentUser;
    }

    @GetMapping("/tickets")
    public List<TicketResponse> list(Authentication auth) {
        return ticketService.listFor(currentUser.from(auth)).stream().map(TicketResponse::from).toList();
    }

    @GetMapping("/tickets/{id}")
    public TicketResponse get(@PathVariable Long id, Authentication auth) {
        return TicketResponse.from(ticketService.getVisible(id, currentUser.from(auth)));
    }

    @PostMapping("/tickets")
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody TicketRequest request, Authentication auth) {
        Ticket t = ticketService.create(request, currentUser.from(auth));
        return ResponseEntity.created(URI.create("/api/tickets/" + t.getId())).body(TicketResponse.from(t));
    }

    @PatchMapping("/tickets/{id}/status")
    public TicketResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request,
                                       Authentication auth) {
        return TicketResponse.from(ticketService.changeStatus(id, request, currentUser.from(auth)));
    }

    @PostMapping("/tickets/{id}/comments")
    public ResponseEntity<Map<String, Object>> comment(@PathVariable Long id,
                                                       @Valid @RequestBody CommentRequest request,
                                                       Authentication auth) {
        User user = currentUser.from(auth);
        var c = ticketService.addComment(id, request.getBody(), user);
        return ResponseEntity.status(201).body(Map.of("id", c.getId(), "body", c.getBody()));
    }

    @PostMapping("/classify")
    public ClassifyResponse classify(@Valid @RequestBody ClassifyRequest request) {
        ClassificationResult cls = ticketService.previewClassification(request.text());
        PriorityDecision p = ticketService.previewPriority(request.text(), cls.category());
        List<String> titles = ticketService.suggestionsFor(request.text(), cls).stream()
                .map(KnowledgeArticle::getTitle).toList();
        return new ClassifyResponse(cls.category().name(), Math.round(cls.confidence() * 100) / 100.0,
                p.priority().name(), p.reason(), titles);
    }

    @GetMapping("/stats")
    public DashboardStats stats() {
        return dashboardService.stats();
    }
}
