package com.companyd.feedback.web;

import com.companyd.feedback.config.AppContext;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.model.AdminAlert;
import com.companyd.feedback.model.AuditEntry;
import com.companyd.feedback.model.DeliveryStatus;
import com.companyd.feedback.model.EmailDelivery;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.Report;
import com.companyd.feedback.model.ReportStatus;
import com.companyd.feedback.model.Role;
import com.companyd.feedback.model.SessionStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;

/**
 * Administrator: dashboard, alerts, reports, emails and the audit log (FR15, FR18, FR19, FR22).
 * GET  /api/admin/{dashboard|alerts|reports|deliveries|audit}
 * POST /api/admin/alerts/{id}/ack
 * POST /api/admin/reports/generate/{sessionId}
 * POST /api/admin/reports/{id}/resubmit
 * POST /api/admin/reports/{id}/email
 * Branch: feature/d2-admin-management (Sithum)
 */
public class AdminReportServlet extends StaffServlet {

    private final AppContext app;

    public AdminReportServlet(AppContext app) {
        this.app = app;
    }

    @Override
    protected Role requiredRole() {
        return Role.ADMIN;
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String[] p = pathParts(req, "/api/admin/");
        String what = p.length > 0 ? p[0] : "";
        if (what.equals("dashboard")) {
            sendJson(resp, dashboard());
        } else if (what.equals("alerts")) {
            JsonArray list = new JsonArray();
            for (AdminAlert a : app.getAlerts().open()) {
                list.addJson(new JsonObject().put("id", a.getId()).put("category", a.getCategory())
                        .put("message", a.getMessage()).put("createdAt", a.getCreatedAt().toString()));
            }
            sendJson(resp, list);
        } else if (what.equals("reports")) {
            sendJson(resp, ReportViews.list(app.getReports().all(), app));
        } else if (what.equals("deliveries")) {
            JsonArray list = new JsonArray();
            for (EmailDelivery d : app.getEmail().all()) {
                Report r = app.getReports().find(d.getReportId());
                FeedbackSession s = app.getSessions().find(r.getSessionId());
                list.addJson(new JsonObject().put("reportId", d.getReportId()).put("moduleCode", s.getModuleCode())
                        .put("recipient", d.getRecipient()).put("status", d.getStatus().name())
                        .put("attempts", d.getAttempts())
                        .put("lastAttemptAt", d.getLastAttemptAt() == null ? null : d.getLastAttemptAt().toString())
                        .put("lastError", d.getLastError()));
            }
            sendJson(resp, list);
        } else if (what.equals("audit")) {
            JsonArray list = new JsonArray();
            for (AuditEntry e : app.getAudit().recent(200)) {
                list.addJson(new JsonObject().put("timestamp", e.getTimestamp().toString())
                        .put("actor", e.getActor()).put("entityType", e.getEntityType())
                        .put("entityId", e.getEntityId()).put("action", e.getAction())
                        .put("oldValue", e.getOldValue()).put("newValue", e.getNewValue())
                        .put("details", e.getDetails()));
            }
            sendJson(resp, list);
        } else {
            throw new NotFoundException("Unknown address.");
        }
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String[] p = pathParts(req, "/api/admin/");
        String actor = currentUser(req).getUsername();
        if (p.length == 3 && p[0].equals("alerts") && p[2].equals("ack")) {
            app.getAlerts().acknowledge(parseId(p[1]));
            sendMessage(resp, 200, "Alert dismissed.");
        } else if (p.length == 3 && p[0].equals("reports") && p[1].equals("generate")) {
            Report r = app.getReports().generateForSession(parseId(p[2]), actor);
            sendJson(resp, 201, ReportViews.one(r, app));
        } else if (p.length == 3 && p[0].equals("reports") && p[2].equals("resubmit")) {
            Report r = app.getReports().resubmit(parseId(p[1]), actor);
            sendJson(resp, ReportViews.one(r, app));
        } else if (p.length == 3 && p[0].equals("reports") && p[2].equals("email")) {
            EmailDelivery d = app.getApprovals().resend(parseId(p[1]), actor);
            sendJson(resp, new JsonObject().put("status", d.getStatus().name()).put("lastError", d.getLastError()));
        } else {
            throw new NotFoundException("Unknown address.");
        }
    }

    private JsonObject dashboard() {
        int open = 0;
        int closed = 0;
        for (FeedbackSession s : app.getSessions().all()) {
            if (s.getStatus() == SessionStatus.CLOSED) {
                closed++;
            } else {
                open++;
            }
        }
        int pending = 0;
        int approved = 0;
        ArrayList<Report> reports = app.getReports().all();
        for (Report r : reports) {
            if (r.getStatus() == ReportStatus.PENDING_APPROVAL) {
                pending++;
            } else if (r.getStatus() == ReportStatus.APPROVED) {
                approved++;
            }
        }
        int failed = 0;
        for (EmailDelivery d : app.getEmail().all()) {
            if (d.getStatus() == DeliveryStatus.FAILED) {
                failed++;
            }
        }
        return new JsonObject()
                .put("modules", app.getModules().modules().size())
                .put("sessionsOpen", open)
                .put("sessionsClosed", closed)
                .put("responses", app.getResponseRepository().countAll())
                .put("pendingReports", pending)
                .put("approvedReports", approved)
                .put("failedEmails", failed)
                .put("alerts", app.getAlerts().open().size());
    }
}
