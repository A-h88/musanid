package com.musanid.helpdesk.web.controller;

import com.musanid.helpdesk.domain.User;
import com.musanid.helpdesk.web.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Sends each role to its own start page after login. */
@Controller
public class HomeController {

    private final CurrentUser currentUser;

    public HomeController(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    @GetMapping("/")
    public String home(Authentication auth) {
        User user = currentUser.from(auth);
        return switch (user.getRole()) {
            case EMPLOYEE -> "redirect:/tickets";
            case TECHNICIAN -> "redirect:/tech/queue";
            case ADMIN -> "redirect:/admin/dashboard";
        };
    }
}
