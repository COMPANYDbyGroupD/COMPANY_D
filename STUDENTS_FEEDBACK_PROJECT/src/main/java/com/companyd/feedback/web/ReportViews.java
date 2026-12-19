package com.companyd.feedback.web;

import com.companyd.feedback.config.AppContext;
import com.companyd.feedback.exception.FeedbackException;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.Report;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Turns reports into JSON for the admin, dean and lecturer pages.
 * Branch: feature/d2-approval-workflow (Nayanananda)
 */
public final class ReportViews {

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ReportViews() {
    }

    public static JsonArray list(ArrayList<Report> reports, AppContext app) throws FeedbackException {
        JsonArray array = new JsonArray();
        for (Report r : reports) {
            array.addJson(one(r, app));
        }
        return array;
    }

    public static JsonObject one(Report r, AppContext app) throws FeedbackException {
        FeedbackSession s = app.getSessions().find(r.getSessionId());
        return new JsonObject()
                .put("id", r.getId())
                .put("sessionId", s.getId())
                .put("moduleCode", s.getModuleCode())
                .put("moduleName", app.getModules().module(s.getModuleCode()).getName())
                .put("lecturerName", app.getModules().lecturer(s.getLecturerId()).getFullName())
                .put("semesterName", app.getModules().semester(s.getSemesterId()).getName())
                .put("responses", r.getResponseCount())
                .put("enrolment", s.getEnrolment())
                .put("overallScore", r.getOverallScore())
                .put("status", r.getStatus().name())
                .put("decidedBy", r.getDecidedBy())
                .put("decisionDate", r.getDecisionDate() == null ? null : r.getDecisionDate().format(WHEN))
                .put("deanComment", r.getDeanComment());
    }
}
