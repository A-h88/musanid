package com.musanid.helpdesk.service;

import com.musanid.helpdesk.domain.Role;
import com.musanid.helpdesk.domain.User;
import com.musanid.helpdesk.exception.DuplicateEmailException;
import com.musanid.helpdesk.exception.NotFoundException;
import com.musanid.helpdesk.repository.UserRepository;
import com.musanid.helpdesk.web.dto.RegisterRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Registration and user management.
 * Owner: Ahmed Al-Shareef (authentication and security).
 */
@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    /** New accounts are always EMPLOYEE; only an admin can promote a user. */
    @Transactional
    public User register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(email);
        }
        User user = new User(request.getFullName().trim(), email,
                passwordEncoder.encode(request.getPassword()), Role.EMPLOYEE, request.getDepartment());
        return users.save(user);
    }

    public User getByEmail(String email) {
        return users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("User not found: " + email));
    }

    public List<User> findAll() {
        return users.findAll();
    }

    @Transactional
    public void changeRole(Long userId, Role role, User admin) {
        User user = users.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        if (user.getId().equals(admin.getId()) && role != Role.ADMIN) {
            throw new IllegalArgumentException("Admins cannot remove their own admin role");
        }
        user.setRole(role);
    }
}
