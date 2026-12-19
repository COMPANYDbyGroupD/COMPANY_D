package com.companyd.feedback.web;

import com.companyd.feedback.model.Role;
import com.companyd.feedback.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * GET /api/me - name and role of the logged-in user (shown in the top bar).
 * Branch: feature/d2-staff-security (Bandara)
 */
public class MeServlet extends StaffServlet {

    @Override
    protected Role requiredRole() {
        return null; // any staff member
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        User user = currentUser(req);
        sendJson(resp, new JsonObject()
                .put("username", user.getUsername())
                .put("fullName", user.getFullName())
                .put("role", user.getRole().name()));
    }
}
