package com.companyd.feedback.service;

import com.companyd.feedback.exception.FeedbackException;
import com.companyd.feedback.exception.InsufficientResponsesException;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.exception.ValidationException;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.SessionStatus;
import com.companyd.feedback.repository.ResponseRepository;
import com.companyd.feedback.repository.SessionRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.logging.Logger;

/**
 * Schedules and closes feedback sessions (FR7-FR10).
 * Closing a session starts its report automatically.
 * Branch: feature/d2-admin-management (Sithum)
 */
public class SessionService {

    private static final Logger LOG = Logger.getLogger(SessionService.class.getName());
    private static final SecureRandom RANDOM = new SecureRandom();

    private final SessionRepository sessions;
    private final ResponseRepository responses;
    private final ModuleService modules;
    private final QuestionService questions;
    private final ReportService reports;
    private final AuditService audit;
    private final Clock clock;
    private final String baseUrl;

    public SessionService(SessionRepository sessions, ResponseRepository responses, ModuleService modules,
                          QuestionService questions, ReportService reports, AuditService audit, Clock clock,
                          String baseUrl) {
        this.sessions = sessions;
        this.responses = responses;
        this.modules = modules;
        this.questions = questions;
        this.reports = reports;
        this.audit = audit;
        this.clock = clock;
        this.baseUrl = baseUrl;
    }

    public ArrayList<FeedbackSession> all() {
        return sessions.findAll();
    }

    public FeedbackSession find(long id) throws NotFoundException {
        FeedbackSession s = sessions.findById(id);
        if (s == null) {
            throw new NotFoundException("Session " + id + " was not found.");
        }
        return s;
    }

    public int responseCount(long sessionId) {
        return responses.countBySession(sessionId);
    }

    /** The link students open (the QR code holds the same link). */
    public String studentLink(FeedbackSession s) {
        return baseUrl + "/student.html?s=" + s.getPublicToken();
    }

    /** Schedules a new session. With no question ids, all active questions are used. */
    public FeedbackSession create(String moduleCode, long lecturerId, long semesterId, LocalDate open,
                                  LocalDate close, int enrolment, ArrayList<Long> questionIds, String actor)
            throws FeedbackException {
        modules.module(moduleCode);      // these three throw NotFoundException
        modules.lecturer(lecturerId);
        modules.semester(semesterId);
        FeedbackSession s;
        try {
            s = new FeedbackSession(moduleCode.trim().toUpperCase(), lecturerId, semesterId, open, close, enrolment);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        ArrayList<Long> ids = questionIds.isEmpty() ? questions.activeIds() : questionIds;
        if (ids.isEmpty()) {
            throw new ValidationException("Add at least one active question first.");
        }
        s.setQuestionIds(ids);
        s.setPublicToken(randomToken());
        sessions.save(s);
        audit.log(actor, "SESSION", String.valueOf(s.getId()), "CREATED", null, "SCHEDULED",
                s.getModuleCode() + " " + s.getOpenDate() + " to " + s.getCloseDate());
        return s;
    }

    /** Changes the questions of a session. Not allowed after students have started answering. */
    public void setQuestions(long sessionId, ArrayList<Long> questionIds, String actor) throws FeedbackException {
        FeedbackSession s = find(sessionId);
        if (responseCount(sessionId) > 0) {
            throw new ValidationException("Students have already answered. The questions can no longer change.");
        }
        if (questionIds.isEmpty()) {
            throw new ValidationException("Choose at least one question.");
        }
        for (Long id : questionIds) {
            questions.find(id);
        }
        s.setQuestionIds(questionIds);
        sessions.save(s);
        audit.log(actor, "SESSION", String.valueOf(sessionId), "QUESTIONS_CHANGED", null, null,
                questionIds.size() + " questions");
    }

    /**
     * Closes a session and makes its report.
     * @return a message for the Administrator
     */
    public String close(long sessionId, String actor) throws FeedbackException {
        FeedbackSession s = find(sessionId);
        if (s.getStatus() == SessionStatus.CLOSED) {
            throw new ValidationException("This session is already closed.");
        }
        s.close();
        sessions.save(s);
        audit.log(actor, "SESSION", String.valueOf(sessionId), "STATUS_CHANGED", "SCHEDULED", "CLOSED", null);
        try {
            reports.generateForSession(sessionId, actor);
            return "Session closed. The report was sent to the Dean for approval.";
        } catch (InsufficientResponsesException e) {
            return "Session closed. " + e.getMessage() + " No report was made and an alert was raised.";
        }
    }

    /** Closes every session whose close date has passed. Called by SessionCloser. */
    public void closeExpiredSessions() {
        LocalDate today = LocalDate.now(clock);
        for (FeedbackSession s : sessions.findAll()) {
            if (s.getStatus() == SessionStatus.SCHEDULED && s.getCloseDate().isBefore(today)) {
                try {
                    LOG.info("Closing session " + s.getId() + ": " + close(s.getId(), "system"));
                } catch (FeedbackException | RuntimeException e) {
                    LOG.warning("Could not close session " + s.getId() + ": " + e.getMessage());
                }
            }
        }
    }

    /** 24 random hex characters, so links cannot be guessed. */
    private String randomToken() {
        StringBuilder token = new StringBuilder();
        for (int i = 0; i < 24; i++) {
            token.append(Integer.toHexString(RANDOM.nextInt(16)));
        }
        return token.toString();
    }
}
