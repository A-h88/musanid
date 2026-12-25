package com.musanid.helpdesk.service;

import com.musanid.helpdesk.ai.ClassificationResult;
import com.musanid.helpdesk.ai.PriorityDecision;
import com.musanid.helpdesk.ai.PriorityEstimator;
import com.musanid.helpdesk.ai.SolutionSuggester;
import com.musanid.helpdesk.ai.SuggestionCandidate;
import com.musanid.helpdesk.ai.TextClassifier;
import com.musanid.helpdesk.domain.Category;
import com.musanid.helpdesk.domain.Comment;
import com.musanid.helpdesk.domain.KnowledgeArticle;
import com.musanid.helpdesk.domain.Role;
import com.musanid.helpdesk.domain.Ticket;
import com.musanid.helpdesk.domain.TicketHistory;
import com.musanid.helpdesk.domain.TicketStatus;
import com.musanid.helpdesk.domain.User;
import com.musanid.helpdesk.exception.InvalidStatusTransitionException;
import com.musanid.helpdesk.exception.NotFoundException;
import com.musanid.helpdesk.repository.CommentRepository;
import com.musanid.helpdesk.repository.KnowledgeArticleRepository;
import com.musanid.helpdesk.repository.TicketHistoryRepository;
import com.musanid.helpdesk.repository.TicketRepository;
import com.musanid.helpdesk.web.dto.StatusUpdateRequest;
import com.musanid.helpdesk.web.dto.TicketRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Business logic for tickets: create, classify, view, assign and change status.
 * Owner: Maher Al-Otaibi (tickets) together with Talal Al-Otaibi (technician workflow).
 */
@Service
@Transactional
public class TicketService {

    private static final Set<TicketStatus> ACTIVE = EnumSet.of(TicketStatus.OPEN, TicketStatus.IN_PROGRESS);

    /**
     * Most urgent first, then oldest first. Sorted in Java because priority is stored as text,
     * and sorting text in SQL would give alphabetical order (CRITICAL, HIGH, LOW, MEDIUM).
     */
    static final Comparator<Ticket> URGENCY = Comparator
            .comparing((Ticket t) -> t.getPriority().ordinal()).reversed()
            .thenComparing(Ticket::getCreatedAt);

    private final TicketRepository tickets;
    private final CommentRepository comments;
    private final TicketHistoryRepository history;
    private final KnowledgeArticleRepository articles;
    private final TextClassifier classifier;
    private final PriorityEstimator priorityEstimator;
    private final SolutionSuggester suggester;

    public TicketService(TicketRepository tickets, CommentRepository comments,
                         TicketHistoryRepository history, KnowledgeArticleRepository articles,
                         TextClassifier classifier, PriorityEstimator priorityEstimator,
                         SolutionSuggester suggester) {
        this.tickets = tickets;
        this.comments = comments;
        this.history = history;
        this.articles = articles;
        this.classifier = classifier;
        this.priorityEstimator = priorityEstimator;
        this.suggester = suggester;
    }

    /** Opens a ticket: the AI picks the category, the rules pick the priority. */
    public Ticket create(TicketRequest request, User employee) {
        Ticket ticket = new Ticket(request.getTitle().trim(), request.getDescription().trim(),
                blankToNull(request.getLocation()), request.getAffectedUsers(), employee);

        ClassificationResult cls = classifier.classify(request.getTitle() + " " + request.getDescription());
        PriorityDecision decision = priorityEstimator.estimate(
                request.getTitle(), request.getDescription(), request.getAffectedUsers(), cls.category());

        ticket.setCategory(cls.category());
        ticket.setAiConfidence(cls.confidence());
        ticket.setPriority(decision.priority());
        ticket.setPriorityReason(decision.reason());

        Ticket saved = tickets.save(ticket);
        log(saved, employee, "CREATED", null, TicketStatus.OPEN,
                "AI category " + cls.category() + " (" + Math.round(cls.confidence() * 100) + "%), priority "
                        + decision.priority());
        return saved;
    }

    @Transactional(readOnly = true)
    public ClassificationResult previewClassification(String text) {
        return classifier.classify(text);
    }

    @Transactional(readOnly = true)
    public PriorityDecision previewPriority(String text, Category category) {
        return priorityEstimator.estimate(text, "", 1, category);
    }

    /** Knowledge-base articles that may solve the ticket without a technician. */
    @Transactional(readOnly = true)
    public List<KnowledgeArticle> suggestionsFor(String text, ClassificationResult cls) {
        List<KnowledgeArticle> all = articles.findAll();
        List<SuggestionCandidate> candidates = all.stream()
                .map(a -> new SuggestionCandidate(a.getId(), a.getTitle(), a.getContent(), a.getCategory()))
                .toList();
        List<Long> ids = suggester.suggest(text, cls, candidates, 3).stream()
                .map(SuggestionCandidate::id).toList();
        return ids.stream()
                .map(id -> all.stream().filter(a -> a.getId().equals(id)).findFirst().orElseThrow())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<KnowledgeArticle> suggestionsFor(Ticket t) {
        return suggestionsFor(t.getTitle() + " " + t.getDescription(),
                new ClassificationResult(t.getCategory(), t.getAiConfidence()));
    }

    /** Employees may only see their own tickets; technicians and admins see all. */
    @Transactional(readOnly = true)
    public Ticket getVisible(Long id, User viewer) {
        Ticket t = tickets.findById(id).orElseThrow(() -> new NotFoundException("Ticket " + id + " not found"));
        if (viewer.getRole() == Role.EMPLOYEE && !t.getCreatedBy().getId().equals(viewer.getId())) {
            throw new AccessDeniedException("You can only view your own tickets");
        }
        return t;
    }

    @Transactional(readOnly = true)
    public List<Ticket> listFor(User user) {
        if (user.getRole() == Role.EMPLOYEE) {
            return tickets.findByCreatedByOrderByCreatedAtDesc(user);
        }
        return tickets.findAllNewestFirst();
    }

    /** Open and in-progress tickets, most urgent first. */
    @Transactional(readOnly = true)
    public List<Ticket> activeQueue() {
        return tickets.findByStatusIn(ACTIVE).stream().sorted(URGENCY).toList();
    }

    @Transactional(readOnly = true)
    public List<Ticket> assignedTo(User technician) {
        return tickets.findByAssignedToAndStatusIn(technician, ACTIVE).stream().sorted(URGENCY).toList();
    }

    public Ticket assignToMe(Long id, User technician) {
        requireStaff(technician);
        Ticket t = getVisible(id, technician);
        if (t.getStatus() == TicketStatus.CLOSED || t.getStatus() == TicketStatus.RESOLVED) {
            throw new IllegalArgumentException("Only open or in-progress tickets can be assigned");
        }
        TicketStatus old = t.getStatus();
        t.setAssignedTo(technician);
        t.setStatus(TicketStatus.IN_PROGRESS);
        log(t, technician, "ASSIGNED", old, TicketStatus.IN_PROGRESS, "Assigned to " + technician.getFullName());
        return t;
    }

    public Ticket changeStatus(Long id, StatusUpdateRequest request, User actor) {
        Ticket t = getVisible(id, actor);
        TicketStatus from = t.getStatus();
        TicketStatus to = request.getStatus();

        if (!from.canMoveTo(to)) {
            throw new InvalidStatusTransitionException(from, to);
        }
        if (actor.getRole() == Role.EMPLOYEE) {
            // employees may only close their ticket, or reopen it if the fix did not work
            boolean allowed = to == TicketStatus.CLOSED
                    || (from == TicketStatus.RESOLVED && to == TicketStatus.IN_PROGRESS);
            if (!allowed) {
                throw new AccessDeniedException("Employees can only close or reopen their tickets");
            }
        }
        if (to == TicketStatus.RESOLVED) {
            if (request.getNote() == null || request.getNote().isBlank()) {
                throw new IllegalArgumentException("A resolution note is required to resolve a ticket");
            }
            t.setResolutionNote(request.getNote().trim());
            t.setResolvedAt(LocalDateTime.now());
        }
        if (to == TicketStatus.IN_PROGRESS && from == TicketStatus.RESOLVED) {
            t.setResolvedAt(null);
        }
        t.setStatus(to);
        log(t, actor, "STATUS_CHANGED", from, to, request.getNote());
        return t;
    }

    /** A technician can correct the AI when it picked the wrong category. */
    public Ticket overrideCategory(Long id, Category category, User actor) {
        requireStaff(actor);
        Ticket t = getVisible(id, actor);
        Category old = t.getCategory();
        t.setCategory(category);
        t.setAiConfidence(1.0);
        log(t, actor, "RECLASSIFIED", t.getStatus(), t.getStatus(), old + " -> " + category);
        return t;
    }

    public Comment addComment(Long id, String body, User author) {
        Ticket t = getVisible(id, author);
        if (t.getStatus() == TicketStatus.CLOSED) {
            throw new IllegalArgumentException("Closed tickets cannot receive comments");
        }
        return comments.save(new Comment(t, author, body.trim()));
    }

    @Transactional(readOnly = true)
    public List<Comment> commentsOf(Ticket t) {
        return comments.findByTicketOrderByCreatedAtAsc(t);
    }

    @Transactional(readOnly = true)
    public List<TicketHistory> historyOf(Ticket t) {
        return history.findByTicketOrderByCreatedAtAsc(t);
    }

    private void requireStaff(User user) {
        if (user.getRole() == Role.EMPLOYEE) {
            throw new AccessDeniedException("Only technicians and admins can do this");
        }
    }

    private void log(Ticket t, User actor, String action, TicketStatus from, TicketStatus to, String details) {
        String d = details == null ? null : (details.length() > 300 ? details.substring(0, 300) : details);
        history.save(new TicketHistory(t, actor, action, from, to, d));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
