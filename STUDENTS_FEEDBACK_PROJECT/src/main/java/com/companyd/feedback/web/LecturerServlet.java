package com.companyd.feedback.web;

import com.companyd.feedback.config.AppContext;
import com.companyd.feedback.model.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * GET /api/lic/reports - the logged-in lecturer's approved reports only (FR23, read-only).
 * Branch: feature/d2-approval-workflow (Nayanananda)
 */
public class LecturerServlet extends StaffServlet {

    private final AppContext app;

    public LecturerServlet(AppContext app) {
        this.app = app;
    }

    @Override
    protected Role requiredRole() {
        return Role.LIC;
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        long lecturerId = currentUser(req).getId();
        sendJson(resp, ReportViews.list(app.getApprovals().approvedFor(lecturerId), app));
    }
}
