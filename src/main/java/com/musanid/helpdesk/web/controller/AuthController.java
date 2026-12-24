package com.musanid.helpdesk.web.controller;

import com.musanid.helpdesk.exception.DuplicateEmailException;
import com.musanid.helpdesk.service.UserService;
import com.musanid.helpdesk.web.dto.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Login and sign-up pages.
 * Owner: Ahmed Al-Shareef (authentication and security).
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterRequest form, BindingResult errors) {
        if (errors.hasErrors()) {
            return "register";
        }
        try {
            userService.register(form);
        } catch (DuplicateEmailException e) {
            errors.rejectValue("email", "duplicate", "This email already has an account");
            return "register";
        }
        return "redirect:/login?registered";
    }
}
