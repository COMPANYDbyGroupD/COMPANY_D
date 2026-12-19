package com.companyd.feedback.web;

import com.companyd.feedback.config.AppContext;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.model.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * The Dean's API (FR17). Only the DEAN role can use it.
 * GET  /api/dean/reports?status=PENDING_APPROVAL
 * POST /api/dean/reports/approve       reportIds=1&reportIds=2
 * POST /api/dean/reports/{id}/reject   comment=...
 * Branch: feature/d2-approval-workflow (Nayanananda)
 */
public class DeanServlet extends StaffServlet {

    private final AppContext app;

    public DeanServlet(AppContext app) {
        this.app = app;
    }

    @Override
    protected Role requiredRole() {
        return Role.DEAN;
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String status = text(req, "status");
        if (status.isEmpty()) {
            status = "PENDING_APPROVAL";
        }
        sendJson(resp, ReportViews.list(app.getApprovals().list(status), app));
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String[] p = pathParts(req, "/api/dean/");
        if (p.length == 2 && p[0].equals("reports") && p[1].equals("approve")) {
            int count = app.getApprovals().approve(numbers(req, "reportIds"), currentUser(req));
            sendMessage(resp, 200, count + " report(s) approved. Emails are being sent.");
        } else if (p.length == 3 && p[0].equals("reports") && p[2].equals("reject")) {
            app.getApprovals().reject(parseId(p[1]), text(req, "comment"), currentUser(req));
            sendMessage(resp, 200, "Report rejected and returned to the Administrator.");
        } else {
            throw new NotFoundException("Unknown address.");
        }
    }
}
