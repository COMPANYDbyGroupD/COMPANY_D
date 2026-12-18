package com.companyd.studentfeedback.integration;

import com.companyd.studentfeedback.model.Administrator;
import com.companyd.studentfeedback.notification.NotificationService;
import com.companyd.studentfeedback.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-SEC-01 to TC-SEC-06: role-based access and hashed passwords (FR17, FR23, FR24). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder encoder;

    @MockitoBean
    private NotificationService notifications;

    @Test
    @DisplayName("TC-SEC-01 staff APIs need a login (401), student pages do not")
    void anonymous() throws Exception {
        mvc.perform(get("/api/admin/modules")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/dean/reports")).andExpect(status().isUnauthorized());
        mvc.perform(get("/student.html")).andExpect(status().isOk());
        mvc.perform(get("/login.html")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("TC-SEC-02 a Dean cannot use the admin API and an Admin cannot approve reports")
    void roleSeparation() throws Exception {
        mvc.perform(get("/api/admin/modules").with(user("dean").roles("DEAN"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/dean/reports").with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/lic/reports").with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("TC-SEC-03 passwords are stored as salted BCrypt hashes (FR24)")
    void hashed() {
        String h1 = encoder.encode("Admin@2026");
        String h2 = encoder.encode("Admin@2026");
        assertThat(h1).startsWith("$2a$").isNotEqualTo("Admin@2026").isNotEqualTo(h2);
        assertThat(encoder.matches("Admin@2026", h1)).isTrue();
    }

    @Test
    @DisplayName("TC-SEC-04 correct login redirects the Administrator to the admin panel")
    void loginRedirect() throws Exception {
        Administrator a = new Administrator("admin2", "Admin Two", "admin2@eng.sliit.lk");
        a.setPasswordHash(encoder.encode("Secret#123"));
        users.save(a);
        mvc.perform(formLogin("/login").user("admin2").password("Secret#123"))
                .andExpect(authenticated().withRoles("ADMIN"))
                .andExpect(redirectedUrl("/admin.html"));
    }

    @Test
    @DisplayName("TC-SEC-05 wrong password is refused")
    void badLogin() throws Exception {
        mvc.perform(formLogin("/login").user("nobody").password("wrong"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login.html?error"));
    }

    @Test
    @DisplayName("TC-SEC-06 state-changing staff requests without a CSRF token are refused")
    void csrfRequired() throws Exception {
        mvc.perform(post("/api/admin/modules").with(user("admin").roles("ADMIN"))
                .contentType("application/json").content("{}")).andExpect(status().isForbidden());
    }
}
