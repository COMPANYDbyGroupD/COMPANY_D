package com.companyd.studentfeedback.controller;

import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.model.User;
import com.companyd.studentfeedback.repository.UserRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;

/** Small endpoints used by every staff page: the CSRF token and the logged-in user. */
@RestController
@RequestMapping("/api")
public class AccountController {

    private final UserRepository users;

    /**
     * Creates the controller.
     *
     * @param users user repository
     */
    public AccountController(UserRepository users) {
        this.users = users;
    }

    /**
     * CSRF token for forms and fetch calls.
     *
     * @param token token resolved by Spring Security
     * @return header name, parameter name and value
     */
    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("headerName", token.getHeaderName(), "parameterName", token.getParameterName(),
                "token", token.getToken());
    }

    /**
     * The logged-in staff member.
     *
     * @param principal current user
     * @return username, name and role
     */
    @GetMapping("/me")
    public Map<String, String> me(Principal principal) {
        User u = users.findByUsername(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.getName()));
        return Map.of("username", u.getUsername(), "fullName", u.getFullName(), "role", u.getRole().name());
    }
}
