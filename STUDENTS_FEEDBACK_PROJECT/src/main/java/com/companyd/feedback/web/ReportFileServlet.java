package com.companyd.feedback.web;

import com.companyd.feedback.config.AppContext;
import com.companyd.feedback.exception.AccessDeniedException;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.Report;
import com.companyd.feedback.model.ReportStatus;
import com.companyd.feedback.model.Role;
import com.companyd.feedback.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.nio.file.Files;

/**
 * GET /api/reports/{id}/pdf or /api/reports/{id}/html - opens a report file.
 * Admin and Dean can open every report; a lecturer only their own APPROVED reports.
 * Branch: feature/d2-approval-workflow (Nayanananda)
 */
public class ReportFileServlet extends StaffServlet {

    private final AppContext app;

    public ReportFileServlet(AppContext app) {
        this.app = app;
    }

    @Override
    protected Role requiredRole() {
        return null; // checked below, because it depends on the report
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String[] p = pathParts(req, "/api/reports/");
        if (p.length != 2 || !(p[1].equals("pdf") || p[1].equals("html"))) {
            throw new NotFoundException("Unknown address.");
        }
        Report report = app.getReports().find(parseId(p[0]));
        User user = currentUser(req);
        if (user.getRole() == Role.LIC) {
            FeedbackSession session = app.getSessions().find(report.getSessionId());
            if (session.getLecturerId() != user.getId() || report.getStatus() != ReportStatus.APPROVED) {
                throw new AccessDeniedException("You can only open your own approved reports.");
            }
        }
        String path = p[1].equals("pdf") ? report.getPdfPath() : report.getHtmlPath();
        File file = path == null ? null : new File(path);
        if (file == null || !file.exists()) {
            throw new NotFoundException("The report file is missing. Regenerate the report.");
        }
        resp.setContentType(p[1].equals("pdf") ? "application/pdf" : "text/html;charset=UTF-8");
        resp.setHeader("Content-Disposition", "inline; filename=\"" + file.getName() + "\"");
        resp.setHeader("Cache-Control", "no-store");
        Files.copy(file.toPath(), resp.getOutputStream());
    }
}
