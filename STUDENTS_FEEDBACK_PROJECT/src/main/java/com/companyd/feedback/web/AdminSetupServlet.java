package com.companyd.feedback.web;

import com.companyd.feedback.config.AppContext;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.model.CourseModule;
import com.companyd.feedback.model.LecturerInCharge;
import com.companyd.feedback.model.MultipleChoiceQuestion;
import com.companyd.feedback.model.Question;
import com.companyd.feedback.model.QuestionType;
import com.companyd.feedback.model.Role;
import com.companyd.feedback.model.Semester;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Administrator: modules, lecturers, semesters and questions (FR7, FR8).
 * GET  /api/admin/{modules|lecturers|semesters|questions}       list
 * POST /api/admin/{modules|lecturers|semesters|questions}       add
 * POST /api/admin/{modules|lecturers|questions}/{id}            edit
 * POST /api/admin/questions/{id}/active?active=true|false       activate or deactivate
 * Branch: feature/d2-admin-management (Sithum)
 */
public class AdminSetupServlet extends StaffServlet {

    private final AppContext app;

    public AdminSetupServlet(AppContext app) {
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
        JsonArray list = new JsonArray();
        if (what.equals("modules")) {
            for (CourseModule m : app.getModules().modules()) {
                list.addJson(new JsonObject().put("code", m.getCode()).put("name", m.getName())
                        .put("level", m.getLevel()));
            }
        } else if (what.equals("lecturers")) {
            for (LecturerInCharge l : app.getModules().lecturers()) {
                list.addJson(new JsonObject().put("id", l.getId()).put("fullName", l.getFullName())
                        .put("email", l.getEmail()).put("department", l.getDepartment())
                        .put("username", l.getUsername()).put("portalLogin", l.isActive()));
            }
        } else if (what.equals("semesters")) {
            for (Semester s : app.getModules().semesters()) {
                list.addJson(new JsonObject().put("id", s.getId()).put("name", s.getName())
                        .put("startDate", s.getStartDate().toString()).put("endDate", s.getEndDate().toString()));
            }
        } else if (what.equals("questions")) {
            for (Question q : app.getQuestions().all()) {
                list.addJson(question(q));
            }
        } else {
            throw new NotFoundException("Unknown address.");
        }
        sendJson(resp, list);
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String[] p = pathParts(req, "/api/admin/");
        String actor = currentUser(req).getUsername();
        String what = p.length > 0 ? p[0] : "";

        if (what.equals("modules") && p.length == 1) {
            app.getModules().addModule(text(req, "code"), text(req, "name"), (int) number(req, "level"), actor);
            sendMessage(resp, 201, "Module added.");
        } else if (what.equals("modules") && p.length == 2) {
            app.getModules().updateModule(p[1], text(req, "name"), (int) number(req, "level"), actor);
            sendMessage(resp, 200, "Module saved.");
        } else if (what.equals("lecturers") && p.length == 1) {
            app.getModules().addLecturer(text(req, "username"), text(req, "fullName"), text(req, "email"),
                    text(req, "department"), req.getParameter("password"), actor);
            sendMessage(resp, 201, "Lecturer added.");
        } else if (what.equals("lecturers") && p.length == 2) {
            app.getModules().updateLecturer(parseId(p[1]), text(req, "fullName"), text(req, "email"),
                    text(req, "department"), actor);
            sendMessage(resp, 200, "Lecturer saved.");
        } else if (what.equals("semesters") && p.length == 1) {
            app.getModules().addSemester(text(req, "name"), date(req, "startDate"), date(req, "endDate"), actor);
            sendMessage(resp, 201, "Semester added.");
        } else if (what.equals("questions") && p.length == 1) {
            Question q = app.getQuestions().add(QuestionType.valueOf(text(req, "type")), text(req, "prompt"),
                    text(req, "section"), flag(req, "mandatory"), (int) number(req, "displayOrder"),
                    texts(req, "options"), actor);
            sendJson(resp, 201, question(q));
        } else if (what.equals("questions") && p.length == 2) {
            Question q = app.getQuestions().update(parseId(p[1]), text(req, "prompt"), text(req, "section"),
                    flag(req, "mandatory"), (int) number(req, "displayOrder"), texts(req, "options"), actor);
            sendJson(resp, question(q));
        } else if (what.equals("questions") && p.length == 3 && p[2].equals("active")) {
            app.getQuestions().setActive(parseId(p[1]), flag(req, "active"), actor);
            sendMessage(resp, 200, "Question updated.");
        } else {
            throw new NotFoundException("Unknown address.");
        }
    }

    private JsonObject question(Question q) {
        JsonArray options = new JsonArray();
        if (q instanceof MultipleChoiceQuestion) {
            for (String o : ((MultipleChoiceQuestion) q).getOptions()) {
                options.add(o);
            }
        }
        return new JsonObject().put("id", q.getId()).put("displayOrder", q.getDisplayOrder())
                .put("section", q.getSection()).put("prompt", q.getPrompt()).put("type", q.getType().name())
                .put("mandatory", q.isMandatory()).put("active", q.isActive()).putJson("options", options);
    }
}
