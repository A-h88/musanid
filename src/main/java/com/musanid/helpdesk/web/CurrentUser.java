package com.musanid.helpdesk.web;

import com.musanid.helpdesk.domain.User;
import com.musanid.helpdesk.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Finds the logged-in user's database record from the Spring Security principal. */
@Component
public class CurrentUser {

    private final UserService userService;

    public CurrentUser(UserService userService) {
        this.userService = userService;
    }

    public User from(Authentication auth) {
        return userService.getByEmail(auth.getName());
    }
}
