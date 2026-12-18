package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.config.AppProperties;
import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.exception.ValidationException;
import com.companyd.studentfeedback.model.CourseModule;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.LecturerInCharge;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.Report;
import com.companyd.studentfeedback.model.Semester;
import com.companyd.studentfeedback.repository.QuestionRepository;
import com.companyd.studentfeedback.repository.ResponseRepository;
import com.companyd.studentfeedback.repository.SessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Creates, schedules and closes feedback sessions (FR7 to FR10). */
@Service
public class SessionService {

    private final SessionRepository sessions;
    private final QuestionRepository questions;
    private final ResponseRepository responses;
    private final ModuleService modules;
    private final LecturerService lecturers;
    private final SemesterService semesters;
    private final ReportService reports;
    private final AuditLogService audit;
    private final AppProperties props;

    /**
     * Creates the service.
     *
     * @param sessions  session repository
     * @param questions question repository
     * @param responses response repository
     * @param modules   module service
     * @param lecturers lecturer service
     * @param semesters semester service
     * @param reports   report service
     * @param audit     audit log
     * @param props     settings (base URL)
     */
    public SessionService(SessionRepository sessions, QuestionRepository questions, ResponseRepository responses,
                          ModuleService modules, LecturerService lecturers, SemesterService semesters,
                          ReportService reports, AuditLogService audit, AppProperties props) {
        this.sessions = sessions;
        this.questions = questions;
        this.responses = responses;
        this.modules = modules;
        this.lecturers = lecturers;
        this.semesters = semesters;
        this.reports = reports;
        this.audit = audit;
        this.props = props;
    }

    /**
     * Schedules a session. With no question IDs, all active questions are assigned.
     *
     * @param moduleCode  module code
     * @param lecturerId  LIC ID
     * @param semesterId  semester ID
     * @param open        open date
     * @param close       close date
     * @param enrolment   enrolled students
     * @param questionIds questions in display order, or null/empty for all active
     * @param actor       staff username
     * @return saved session
     */
    @Transactional
    public FeedbackSession create(String moduleCode, Long lecturerId, Long semesterId, LocalDate open,
                                  LocalDate close, int enrolment, List<Long> questionIds, String actor) {
        CourseModule module = modules.get(moduleCode);
        LecturerInCharge lic = lecturers.get(lecturerId);
        Semester semester = semesters.get(semesterId);
        FeedbackSession session = new FeedbackSession(module, lic, semester, open, close, enrolment);
        session.assignQuestions(resolveQuestions(questionIds));
        FeedbackSession saved = sessions.save(session);
        audit.record("SESSION", saved.getId(), "CREATED", null, "SCHEDULED", actor,
                module.getCode() + " " + open + " to " + close);
        return saved;
    }

    /**
     * Changes the question set. Not allowed once responses exist.
     *
     * @param sessionId   session ID
     * @param questionIds questions in display order
     * @param actor       staff username
     * @return updated session
     */
    @Transactional
    public FeedbackSession assignQuestions(Long sessionId, List<Long> questionIds, String actor) {
        FeedbackSession session = get(sessionId);
        if (responses.countBySessionId(sessionId) > 0) {
            throw new ValidationException("Questions cannot change after students have responded.");
        }
        session.assignQuestions(resolveQuestions(questionIds));
        audit.record("SESSION", sessionId, "QUESTIONS_ASSIGNED", null, null, actor,
                session.getQuestions().size() + " questions");
        return session;
    }

    /**
     * Changes the dates and enrolment of a session that is not closed.
     *
     * @param sessionId session ID
     * @param open      open date
     * @param close     close date
     * @param enrolment enrolled students
     * @param actor     staff username
     * @return updated session
     */
    @Transactional
    public FeedbackSession reschedule(Long sessionId, LocalDate open, LocalDate close, int enrolment, String actor) {
        FeedbackSession session = get(sessionId);
        session.setDates(open, close);
        session.setEnrolment(enrolment);
        audit.record("SESSION", sessionId, "RESCHEDULED", null, null, actor, open + " to " + close);
        return session;
    }

    /**
     * Closes a session manually and produces its report if enough responses (FR9).
     *
     * @param sessionId session ID
     * @param actor     staff username
     * @return the report, or empty when below the threshold
     */
    @Transactional
    public Optional<Report> close(Long sessionId, String actor) {
        return reports.closeAndReport(sessionId, actor);
    }

    /**
     * Finds a session.
     *
     * @param id session ID
     * @return session
     */
    @Transactional(readOnly = true)
    public FeedbackSession get(Long id) {
        return sessions.findById(id).orElseThrow(() -> new ResourceNotFoundException("Session", id));
    }

    /**
     * All sessions, newest first.
     *
     * @return sessions
     */
    @Transactional(readOnly = true)
    public List<FeedbackSession> all() {
        return sessions.findAll().stream().sorted(Comparator.comparing(FeedbackSession::getId).reversed()).toList();
    }

    /**
     * The link students open (also encoded in the QR code).
     *
     * @param session the session
     * @return absolute URL
     */
    public String studentLink(FeedbackSession session) {
        return props.baseUrl() + "/student.html?s=" + session.getPublicToken();
    }

    /**
     * Number of responses so far.
     *
     * @param sessionId session ID
     * @return count
     */
    @Transactional(readOnly = true)
    public long responseCount(Long sessionId) {
        return responses.countBySessionId(sessionId);
    }

    private List<Question> resolveQuestions(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return questions.findByActiveTrueOrderByDisplayOrderAsc();
        }
        return ids.stream()
                .map(id -> questions.findById(id).orElseThrow(() -> new ResourceNotFoundException("Question", id)))
                .toList();
    }
}
