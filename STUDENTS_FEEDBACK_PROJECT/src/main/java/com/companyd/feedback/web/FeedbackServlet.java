package com.companyd.feedback.web;

import com.companyd.feedback.config.AppContext;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.model.Answer;
import com.companyd.feedback.model.CourseModule;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.MultipleChoiceQuestion;
import com.companyd.feedback.model.Question;
import com.companyd.feedback.model.QuestionType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.HashMap;

/**
 * The student side. No login.
 * GET  /api/feedback/sessions/{token} - the form (module, lecturer and questions)
 * POST /api/feedback/sessions/{token} - submit: accessCode and one field q{questionId} per answer
 * Nothing about the student (IP address, browser, time) is saved.
 * Branch: feature/d1-student-controller (Senarathna)
 */
public class FeedbackServlet extends BaseServlet {

    private final AppContext app;

    public FeedbackServlet(AppContext app) {
        this.app = app;
    }

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        FeedbackSession session = app.getFeedback().findSession(token(req));
        CourseModule module = app.getModules().module(session.getModuleCode());
        JsonArray questions = new JsonArray();
        for (Question q : app.getQuestions().forSession(session)) {
            JsonArray options = new JsonArray();
            if (q instanceof MultipleChoiceQuestion) {
                for (String option : ((MultipleChoiceQuestion) q).getOptions()) {
                    options.add(option);
                }
            }
            questions.addJson(new JsonObject()
                    .put("id", q.getId())
                    .put("section", q.getSection())
                    .put("prompt", q.getPrompt())
                    .put("type", q.getType().name())
                    .put("mandatory", q.isMandatory())
                    .putJson("options", options));
        }
        sendJson(resp, new JsonObject()
                .put("open", app.getFeedback().isOpen(session))
                .put("moduleCode", module.getCode())
                .put("moduleName", module.getName())
                .put("lecturerName", app.getModules().lecturer(session.getLecturerId()).getFullName())
                .put("semesterName", app.getModules().semester(session.getSemesterId()).getName())
                .put("closeDate", session.getCloseDate().toString())
                .putJson("questions", questions));
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        String token = token(req);
        FeedbackSession session = app.getFeedback().findSession(token);
        HashMap<Long, Answer> answers = new HashMap<Long, Answer>();
        for (Question q : app.getQuestions().forSession(session)) {
            String value = text(req, "q" + q.getId());
            if (value.isEmpty()) {
                continue;
            }
            if (q.getType() == QuestionType.RATING) {
                answers.put(q.getId(), new Answer(q.getId(), toRating(value), null, null));
            } else if (q.getType() == QuestionType.MULTIPLE_CHOICE) {
                answers.put(q.getId(), new Answer(q.getId(), null, value, null));
            } else {
                answers.put(q.getId(), new Answer(q.getId(), null, null, value));
            }
        }
        app.getFeedback().submit(token, text(req, "accessCode"), answers);
        sendMessage(resp, 201, "Thank you. Your feedback has been submitted anonymously.");
    }

    /** Wrong numbers become 0, which the RatingQuestion then rejects with a clear message. */
    private Integer toRating(String value) {
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String token(HttpServletRequest req) throws NotFoundException {
        String[] parts = pathParts(req, "/api/feedback/");
        if (parts.length != 2 || !parts[0].equals("sessions")) {
            throw new NotFoundException("This feedback link is not valid.");
        }
        return parts[1];
    }
}
