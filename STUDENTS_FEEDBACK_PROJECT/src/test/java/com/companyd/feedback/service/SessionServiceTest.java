package com.companyd.feedback.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.companyd.feedback.exception.DuplicateRecordException;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.exception.ValidationException;
import com.companyd.feedback.fakes.TestWorld;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.SessionStatus;
import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

/**
 * Tests for SessionService, ModuleService and QuestionService (TC-SS-01 to TC-SS-06, FR7-FR10).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class SessionServiceTest {

    @Test
    public void newSessionUsesActiveQuestionsAndRandomToken() throws Exception { // TC-SS-01
        TestWorld w = new TestWorld();
        assertEquals(5, w.session.getQuestionIds().size());
        assertTrue(w.session.getPublicToken().matches("[0-9a-f]{24}"));
        assertTrue(w.sessions.studentLink(w.session).startsWith("http://test/student.html?s="));
    }

    @Test
    public void sessionNeedsRealModuleAndLecturer() throws Exception { // TC-SS-02 (FR10)
        TestWorld w = new TestWorld();
        assertThrows(NotFoundException.class, () -> w.sessions.create("EC9999", w.lecturerId, w.semesterId,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2), 10, new ArrayList<Long>(), "a"));
        assertThrows(ValidationException.class, () -> w.sessions.create("EC2493", w.lecturerId, w.semesterId,
                LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 2), 10, new ArrayList<Long>(), "a"));
    }

    @Test
    public void questionsLockedAfterFirstAnswer() throws Exception { // TC-SS-03 (FR8)
        TestWorld w = new TestWorld();
        ArrayList<Long> two = new ArrayList<Long>();
        two.add(w.rating1);
        two.add(w.rating2);
        w.sessions.setQuestions(w.session.getId(), two, "admin");
        assertEquals(2, w.session.getQuestionIds().size());
        w.sessions.setQuestions(w.session.getId(), w.questions.activeIds(), "admin");
        w.submitResponses(1);
        assertThrows(ValidationException.class, () -> w.sessions.setQuestions(w.session.getId(), two, "admin"));
    }

    @Test
    public void expiredSessionsCloseAutomatically() throws Exception { // TC-SS-04 (background thread)
        TestWorld w = new TestWorld();
        FeedbackSession old = w.sessions.create("EC2493", w.lecturerId, w.semesterId, LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 30), 10, new ArrayList<Long>(), "admin");
        w.sessions.closeExpiredSessions();
        assertEquals(SessionStatus.CLOSED, old.getStatus());
        assertEquals(SessionStatus.SCHEDULED, w.session.getStatus());
    }

    @Test
    public void duplicateModuleAndUsernameRefused() throws Exception { // TC-SS-05 (FR7)
        TestWorld w = new TestWorld();
        assertThrows(DuplicateRecordException.class, () -> w.modules.addModule("EC2493", "Again", 2, "a"));
        assertThrows(DuplicateRecordException.class,
                () -> w.modules.addLecturer("lic.perera", "Other", "o@x.lk", "ECE", "", "a"));
        assertThrows(ValidationException.class,
                () -> w.modules.addLecturer("lic.new", "New", "new@x.lk", "ECE", "weak", "a"));
    }

    @Test
    public void deactivatedQuestionLeavesDefaultSet() throws Exception { // TC-SS-06 (FR8)
        TestWorld w = new TestWorld();
        w.questions.setActive(w.text, false, "admin");
        assertEquals(4, w.questions.activeIds().size());
        w.questions.update(w.rating1, "Explained very clearly", "A. Teaching", true, 1, null, "admin");
        assertEquals("Explained very clearly", w.questions.find(w.rating1).getPrompt());
    }
}
