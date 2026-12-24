package com.musanid.helpdesk.web.controller;

import com.musanid.helpdesk.domain.Role;
import com.musanid.helpdesk.service.DashboardService;
import com.musanid.helpdesk.service.UserService;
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
 * Admin pages: dashboard and user roles.
 * Owner: Talal Al-Otaibi (dashboard) and Ahmed Al-Shareef (user roles).
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final DashboardService dashboardService;
    private final UserService userService;
    private final CurrentUser currentUser;

    public AdminController(DashboardService dashboardService, UserService userService, CurrentUser currentUser) {
        this.dashboardService = dashboardService;
        this.userService = userService;
        this.currentUser = currentUser;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        model.addAttribute("user", currentUser.from(auth));
        model.addAttribute("stats", dashboardService.stats());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Authentication auth, Model model) {
        model.addAttribute("user", currentUser.from(auth));
        model.addAttribute("users", userService.findAll());
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam Role role,
                             Authentication auth, RedirectAttributes flash) {
        try {
            userService.changeRole(id, role, currentUser.from(auth));
            flash.addFlashAttribute("message", "Role updated");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
