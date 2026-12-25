package com.musanid.helpdesk.service;

import com.musanid.helpdesk.ai.ClassificationResult;
import com.musanid.helpdesk.ai.PriorityEstimator;
import com.musanid.helpdesk.ai.SolutionSuggester;
import com.musanid.helpdesk.ai.TextClassifier;
import com.musanid.helpdesk.domain.Category;
import com.musanid.helpdesk.domain.Priority;
import com.musanid.helpdesk.domain.Role;
import com.musanid.helpdesk.domain.Ticket;
import com.musanid.helpdesk.domain.TicketStatus;
import com.musanid.helpdesk.domain.User;
import com.musanid.helpdesk.exception.InvalidStatusTransitionException;
import com.musanid.helpdesk.repository.CommentRepository;
import com.musanid.helpdesk.repository.KnowledgeArticleRepository;
import com.musanid.helpdesk.repository.TicketHistoryRepository;
import com.musanid.helpdesk.repository.TicketRepository;
import com.musanid.helpdesk.web.dto.StatusUpdateRequest;
import com.musanid.helpdesk.web.dto.TicketRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for TicketService with mocked repositories (Mockito). Owner: Maher Al-Otaibi. */
class TicketServiceTest {

    private TicketRepository tickets;
    private TicketHistoryRepository history;
    private TextClassifier classifier;
    private TicketService service;
    private User employee;
    private User otherEmployee;
    private User technician;

    @BeforeEach
    void setUp() {
        tickets = mock(TicketRepository.class);
        history = mock(TicketHistoryRepository.class);
        classifier = mock(TextClassifier.class);
        service = new TicketService(tickets, mock(CommentRepository.class), history,
                mock(KnowledgeArticleRepository.class), classifier, new PriorityEstimator(),
                new SolutionSuggester());
        employee = user(1L, Role.EMPLOYEE);
        otherEmployee = user(2L, Role.EMPLOYEE);
        technician = user(3L, Role.TECHNICIAN);
        when(tickets.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static User user(Long id, Role role) {
        User u = new User("User " + id, "u" + id + "@test.local", "hash", role, "IT");
        ReflectionTestUtils.setField(u, "id", id);
        return u;
    }

    private Ticket ticketOwnedBy(User owner, TicketStatus status) {
        Ticket t = new Ticket("Printer broken", "The printer does not print", null, 1, owner);
        t.setCategory(Category.PRINTER);
        t.setPriority(Priority.MEDIUM);
        t.setStatus(status);
        ReflectionTestUtils.setField(t, "id", 10L);
        when(tickets.findById(10L)).thenReturn(Optional.of(t));
        return t;
    }

    @Test
    void createUsesClassifierAndPriorityRules() {
        when(classifier.classify(anyString())).thenReturn(new ClassificationResult(Category.NETWORK, 0.9));

        Ticket t = service.create(new TicketRequest("Internet down", "The whole floor has no internet", "B2", 30),
                employee);

        assertThat(t.getCategory()).isEqualTo(Category.NETWORK);
        assertThat(t.getPriority()).isEqualTo(Priority.CRITICAL);
        assertThat(t.getStatus()).isEqualTo(TicketStatus.OPEN);
        verify(history).save(any());
    }

    @Test
    void employeeCannotSeeSomeoneElsesTicket() {
        ticketOwnedBy(employee, TicketStatus.OPEN);
        assertThatThrownBy(() -> service.getVisible(10L, otherEmployee))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void technicianCanSeeAnyTicket() {
        ticketOwnedBy(employee, TicketStatus.OPEN);
        assertThat(service.getVisible(10L, technician)).isNotNull();
    }

    @Test
    void resolvingNeedsANote() {
        ticketOwnedBy(employee, TicketStatus.IN_PROGRESS);
        assertThatThrownBy(() -> service.changeStatus(10L,
                new StatusUpdateRequest(TicketStatus.RESOLVED, " "), technician))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void illegalTransitionIsRejected() {
        ticketOwnedBy(employee, TicketStatus.OPEN);
        assertThatThrownBy(() -> service.changeStatus(10L,
                new StatusUpdateRequest(TicketStatus.RESOLVED, "fixed"), technician))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void employeeCannotResolveOwnTicket() {
        ticketOwnedBy(employee, TicketStatus.IN_PROGRESS);
        assertThatThrownBy(() -> service.changeStatus(10L,
                new StatusUpdateRequest(TicketStatus.RESOLVED, "done"), employee))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void queueShowsMostUrgentFirst() {
        Ticket low = new Ticket("Question about excel", "How to add a chart", null, 1, employee);
        low.setPriority(Priority.LOW);
        Ticket critical = new Ticket("Server down", "Outage for all users", null, 40, employee);
        critical.setPriority(Priority.CRITICAL);
        Ticket medium = new Ticket("Printer jam", "Paper jam on floor 2", null, 1, employee);
        medium.setPriority(Priority.MEDIUM);
        when(tickets.findByStatusIn(any())).thenReturn(java.util.List.of(low, critical, medium));

        assertThat(service.activeQueue()).extracting(Ticket::getPriority)
                .containsExactly(Priority.CRITICAL, Priority.MEDIUM, Priority.LOW);
    }

    @Test
    void assignMovesTicketToInProgress() {
        Ticket t = ticketOwnedBy(employee, TicketStatus.OPEN);
        service.assignToMe(10L, technician);
        assertThat(t.getStatus()).isEqualTo(TicketStatus.IN_PROGRESS);
        assertThat(t.getAssignedTo()).isEqualTo(technician);
    }
}
