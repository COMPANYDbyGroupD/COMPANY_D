package com.companyd.feedback.web;

import com.companyd.feedback.config.AppContext;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.Report;
import com.companyd.feedback.model.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;

/**
 * Administrator: feedback sessions and access codes (FR8-FR10).
 * GET  /api/admin/sessions                   list
 * POST /api/admin/sessions                   schedule a new session
 * POST /api/admin/sessions/{id}/codes        count=40, gives back the codes and the student link
 * POST /api/admin/sessions/{id}/questions    questionIds=...
 * POST /api/admin/sessions/{id}/close        close now (the report is made automatically)
 * Branch: feature/d2-admin-management (Sithum)
 */
public class AdminSessionServlet extends StaffServlet {

    private final AppContext app;

    public AdminSessionServlet(AppContext app) {
        this.app = app;
    }

    @Override
    protected Role requiredRole() {
        return Role.ADMIN;
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        JsonArray list = new JsonArray();
        for (FeedbackSession s : app.getSessions().all()) {
            list.addJson(session(s));
        }
        sendJson(resp, list);
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String[] p = pathParts(req, "/api/admin/");
        String actor = currentUser(req).getUsername();
        if (p.length == 1) {
            FeedbackSession s = app.getSessions().create(text(req, "moduleCode"), number(req, "lecturerId"),
                    number(req, "semesterId"), date(req, "openDate"), date(req, "closeDate"),
                    (int) number(req, "enrolment"), numbers(req, "questionIds"), actor);
            sendJson(resp, 201, session(s));
            return;
        }
        if (p.length != 3) {
            throw new NotFoundException("Unknown address.");
        }
        long id = parseId(p[1]);
        String action = p[2];
        if (action.equals("codes")) {
            FeedbackSession s = app.getSessions().find(id);
            ArrayList<String> codes = app.getAccessCodes().generate(id, (int) number(req, "count"));
            app.getAudit().log(actor, "SESSION", String.valueOf(id), "CODES_GENERATED", null, null,
                    codes.size() + " codes"); // the codes themselves are never logged
            JsonArray array = new JsonArray();
            for (String code : codes) {
                array.add(code);
            }
            sendJson(resp, new JsonObject().putJson("codes", array).put("link", app.getSessions().studentLink(s)));
        } else if (action.equals("questions")) {
            app.getSessions().setQuestions(id, numbers(req, "questionIds"), actor);
            sendMessage(resp, 200, "Question set saved.");
        } else if (action.equals("close")) {
            sendMessage(resp, 200, app.getSessions().close(id, actor));
        } else {
            throw new NotFoundException("Unknown address.");
        }
    }

    private JsonObject session(FeedbackSession s) throws Exception {
        Report report = app.getReports().findForSession(s.getId());
        JsonArray questionIds = new JsonArray();
        for (Long id : s.getQuestionIds()) {
            questionIds.add(id);
        }
        return new JsonObject()
                .put("id", s.getId())
                .put("moduleCode", s.getModuleCode())
                .put("lecturerName", app.getModules().lecturer(s.getLecturerId()).getFullName())
                .put("semesterName", app.getModules().semester(s.getSemesterId()).getName())
                .put("openDate", s.getOpenDate().toString())
                .put("closeDate", s.getCloseDate().toString())
                .put("enrolment", s.getEnrolment())
                .put("responses", app.getSessions().responseCount(s.getId()))
                .put("codesIssued", app.getAccessCodes().countIssued(s.getId()))
                .put("codesUsed", app.getAccessCodes().countUsed(s.getId()))
                .put("status", s.getStatus().name())
                .put("link", app.getSessions().studentLink(s))
                .put("reportId", report == null ? 0 : report.getId())
                .put("reportStatus", report == null ? null : report.getStatus().name())
                .putJson("questionIds", questionIds);
    }
}
