package com.companyd.studentfeedback.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

/**
 * Role-based access (FR17, FR23) and salted BCrypt password hashing (FR24).
 *
 * <p>Students use only the public pages and {@code /api/feedback/**}; they never
 * log in and no HTTP session is needed for them. Staff pages and APIs are split
 * by role.</p>
 */
@Configuration
public class SecurityConfig {

    /**
     * BCrypt with a random salt per password.
     *
     * @return password encoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * After login, sends each role to its own dashboard.
     *
     * @return success handler
     */
    @Bean
    public AuthenticationSuccessHandler roleRedirect() {
        return (request, response, auth) -> {
            String target = "/login.html";
            if (has(auth, "ROLE_ADMIN")) {
                target = "/admin.html";
            } else if (has(auth, "ROLE_DEAN")) {
                target = "/dean.html";
            } else if (has(auth, "ROLE_LIC")) {
                target = "/lecturer.html";
            }
            response.sendRedirect(target);
        };
    }

    /**
     * HTTP security rules.
     *
     * @param http         security builder
     * @param roleRedirect success handler
     * @return the filter chain
     * @throws Exception on configuration error
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, AuthenticationSuccessHandler roleRedirect)
            throws Exception {
        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                .ignoringRequestMatchers("/api/feedback/**"))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index.html", "/student.html", "/confirmation.html", "/login.html",
                        "/css/**", "/js/**", "/img/**", "/favicon.ico", "/api/feedback/**", "/api/csrf",
                        "/error").permitAll()
                .requestMatchers("/admin.html", "/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/dean.html", "/api/dean/**").hasRole("DEAN")
                .requestMatchers("/lecturer.html", "/api/lic/**").hasRole("LIC")
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .successHandler(roleRedirect)
                .failureUrl("/login.html?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login.html?logout"))
            .exceptionHandling(ex -> ex.defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                request -> request.getRequestURI().startsWith("/api/")))
            .headers(h -> h.frameOptions(f -> f.sameOrigin()));
        return http.build();
    }

    private static boolean has(org.springframework.security.core.Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(role));
    }
}
