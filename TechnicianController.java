package com.musanid.helpdesk.web.controller;

import com.musanid.helpdesk.domain.Category;
import com.musanid.helpdesk.domain.User;
import com.musanid.helpdesk.service.TicketService;
import com.musanid.helpdesk.web.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Technician queue: take a ticket, correct the AI category.
 * Owner: Talal Al-Otaibi (technician workflow).
 */
@Controller
@RequestMapping("/tech")
public class TechnicianController {

    private final TicketService ticketService;
    private final CurrentUser currentUser;

    public TechnicianController(TicketService ticketService, CurrentUser currentUser) {
        this.ticketService = ticketService;
        this.currentUser = currentUser;
    }

    @GetMapping("/queue")
    public String queue(Authentication auth, Model model) {
        User tech = currentUser.from(auth);
        model.addAttribute("user", tech);
        model.addAttribute("queue", ticketService.activeQueue());
        model.addAttribute("mine", ticketService.assignedTo(tech));
        return "tech/queue";
    }

    @PostMapping("/tickets/{id}/assign")
    public String assign(@PathVariable Long id, Authentication auth, RedirectAttributes flash) {
        try {
            ticketService.assignToMe(id, currentUser.from(auth));
            flash.addFlashAttribute("message", "Ticket #" + id + " is now assigned to you");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/tickets/{id}/category")
    public String recategorize(@PathVariable Long id, @RequestParam Category category,
                               Authentication auth, RedirectAttributes flash) {
        ticketService.overrideCategory(id, category, currentUser.from(auth));
        flash.addFlashAttribute("message", "Category corrected to " + category.getLabel());
        return "redirect:/tickets/" + id;
    }
}
