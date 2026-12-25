package com.musanid.helpdesk.web.controller;

import com.musanid.helpdesk.domain.Category;
import com.musanid.helpdesk.domain.Ticket;
import com.musanid.helpdesk.domain.TicketStatus;
import com.musanid.helpdesk.domain.User;
import com.musanid.helpdesk.exception.InvalidStatusTransitionException;
import com.musanid.helpdesk.service.TicketService;
import com.musanid.helpdesk.web.CurrentUser;
import com.musanid.helpdesk.web.dto.CommentRequest;
import com.musanid.helpdesk.web.dto.StatusUpdateRequest;
import com.musanid.helpdesk.web.dto.TicketRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Pages for employees: my tickets, new ticket, ticket details.
 * Owner: Maher Al-Otaibi (ticket management).
 */
@Controller
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final CurrentUser currentUser;

    public TicketController(TicketService ticketService, CurrentUser currentUser) {
        this.ticketService = ticketService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public String list(Authentication auth, Model model) {
        User user = currentUser.from(auth);
        model.addAttribute("tickets", ticketService.listFor(user));
        model.addAttribute("user", user);
        return "tickets/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new TicketRequest());
        return "tickets/new";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") TicketRequest form, BindingResult errors,
                         Authentication auth, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            return "tickets/new";
        }
        Ticket t = ticketService.create(form, currentUser.from(auth));
        flash.addFlashAttribute("message", "Ticket #" + t.getId() + " created. Category: "
                + t.getCategory().getLabel() + ", priority: " + t.getPriority());
        return "redirect:/tickets/" + t.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Authentication auth, Model model) {
        User user = currentUser.from(auth);
        Ticket t = ticketService.getVisible(id, user);
        model.addAttribute("ticket", t);
        model.addAttribute("user", user);
        model.addAttribute("comments", ticketService.commentsOf(t));
        model.addAttribute("history", ticketService.historyOf(t));
        model.addAttribute("suggestions", ticketService.suggestionsFor(t));
        model.addAttribute("nextStatuses", t.getStatus().allowedNext());
        model.addAttribute("categories", Category.values());
        model.addAttribute("commentForm", new CommentRequest());
        return "tickets/detail";
    }

    @PostMapping("/{id}/comments")
    public String comment(@PathVariable Long id, @Valid @ModelAttribute("commentForm") CommentRequest form,
                          BindingResult errors, Authentication auth, RedirectAttributes flash) {
        if (errors.hasErrors()) {
            flash.addFlashAttribute("error", errors.getAllErrors().get(0).getDefaultMessage());
        } else {
            try {
                ticketService.addComment(id, form.getBody(), currentUser.from(auth));
            } catch (IllegalArgumentException e) {
                flash.addFlashAttribute("error", e.getMessage());
            }
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/status")
    public String status(@PathVariable Long id, @ModelAttribute StatusUpdateRequest form,
                         Authentication auth, RedirectAttributes flash) {
        try {
            if (form.getStatus() == null) {
                throw new IllegalArgumentException("Choose a status");
            }
            ticketService.changeStatus(id, form, currentUser.from(auth));
            flash.addFlashAttribute("message", "Status changed to " + form.getStatus());
        } catch (IllegalArgumentException | InvalidStatusTransitionException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    /** Used by Thymeleaf to show a friendly label for each status. */
    @ModelAttribute("allStatuses")
    public TicketStatus[] allStatuses() {
        return TicketStatus.values();
    }
}
