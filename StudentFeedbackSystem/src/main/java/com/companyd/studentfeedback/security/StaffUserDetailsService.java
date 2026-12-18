package com.companyd.studentfeedback.security;

import com.companyd.studentfeedback.model.User;
import com.companyd.studentfeedback.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** Loads staff accounts for Spring Security login (FR17, FR23). */
@Service
public class StaffUserDetailsService implements UserDetailsService {

    private final UserRepository users;

    /**
     * Creates the service.
     *
     * @param users user repository
     */
    public StaffUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        User u = users.findByUsername(username == null ? "" : username.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
        return org.springframework.security.core.userdetails.User.withUsername(u.getUsername())
                .password(u.getPasswordHash() == null ? "!" : u.getPasswordHash())
                .roles(u.getRole().name())
                .disabled(!u.canLogin())
                .build();
    }
}
