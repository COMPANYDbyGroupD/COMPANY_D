package com.companyd.feedback.web;

import com.companyd.feedback.config.AppContext;
import com.companyd.feedback.model.User;
import com.companyd.feedback.security.PasswordHasher;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * POST /login with username and password (from login.html).
 * On success the user goes to their own page (admin, dean or lecturer).
 * Branch: feature/d2-staff-security (Bandara)
 */
public class LoginServlet extends HttpServlet {

    private final AppContext app;

    public LoginServlet(AppContext app) {
        this.app = app;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        User user = username == null ? null : app.getUsers().findByUsername(username.trim());

        if (user == null || !user.isActive() || !PasswordHasher.matches(password, user.getPasswordHash())) {
            // Same message for a wrong name or a wrong password, so attackers learn nothing.
            resp.sendRedirect("/login.html?error");
            return;
        }
        req.getSession(true);
        req.changeSessionId(); // new session id after login (stops session fixation)
        req.getSession().setAttribute(StaffServlet.USER, user);
        app.getAudit().log(user.getUsername(), "USER", String.valueOf(user.getId()), "LOGIN", null, null, null);
        resp.sendRedirect(user.getHomePage());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect("/login.html");
    }
}
