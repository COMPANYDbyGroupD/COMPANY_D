package com.companyd.feedback.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.companyd.feedback.exception.DuplicateSubmissionException;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.exception.SessionClosedException;
import com.companyd.feedback.exception.ValidationException;
import com.companyd.feedback.fakes.TestWorld;
import com.companyd.feedback.model.Answer;
import com.companyd.feedback.model.FeedbackResponse;
import java.time.LocalDate;
import java.util.HashMap;
import org.junit.jupiter.api.Test;

/**
 * Tests for FeedbackService (TC-FB-01 to TC-FB-07).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class FeedbackServiceTest {

    @Test
    public void validSubmissionIsSavedWithDateOnly() throws Exception { // TC-FB-01 (FR6)
        TestWorld w = new TestWorld();
        String code = w.codes.generate(w.session.getId(), 1).get(0);
        w.feedback.submit(w.session.getPublicToken(), code, w.answers(4, 5, 3, "About right", "Good"));
        FeedbackResponse saved = w.responseRepo.findBySession(w.session.getId()).get(0);
        assertEquals(LocalDate.of(2026, 12, 10), saved.getSubmittedDate());
        assertEquals(5, saved.getAnswers().size());
    }

    @Test
    public void missingAnswersAreReportedPerQuestion() throws Exception { // TC-FB-02 (FR4)
        TestWorld w = new TestWorld();
        String code = w.codes.generate(w.session.getId(), 1).get(0);
        HashMap<Long, Answer> answers = w.answers(4, 5, 3, "About right", null);
        answers.remove(w.rating2);
        ValidationException e = assertThrows(ValidationException.class,
                () -> w.feedback.submit(w.session.getPublicToken(), code, answers));
        assertTrue(e.getFieldErrors().containsKey(String.valueOf(w.rating2)));
    }

    @Test
    public void invalidAnswerDoesNotUseTheCode() throws Exception { // TC-FB-03
        TestWorld w = new TestWorld();
        String code = w.codes.generate(w.session.getId(), 1).get(0);
        assertThrows(ValidationException.class, () -> w.feedback.submit(w.session.getPublicToken(), code,
                w.answers(9, 5, 3, "About right", null)));
        assertEquals(0, w.codes.countUsed(w.session.getId()));
    }

    @Test
    public void secondSubmissionWithSameCodeIsRefused() throws Exception { // TC-FB-04 (FR5)
        TestWorld w = new TestWorld();
        String code = w.codes.generate(w.session.getId(), 1).get(0);
        w.feedback.submit(w.session.getPublicToken(), code, w.answers(4, 5, 3, "About right", null));
        assertThrows(DuplicateSubmissionException.class, () -> w.feedback.submit(w.session.getPublicToken(),
                code, w.answers(1, 1, 1, "Too heavy", null)));
        assertEquals(1, w.responseRepo.countBySession(w.session.getId()));
    }

    @Test
    public void closedSessionRefusesAnswers() throws Exception { // TC-FB-05
        TestWorld w = new TestWorld();
        String code = w.codes.generate(w.session.getId(), 1).get(0);
        w.session.close();
        assertThrows(SessionClosedException.class, () -> w.feedback.submit(w.session.getPublicToken(), code,
                w.answers(4, 5, 3, "About right", null)));
    }

    @Test
    public void unknownLinkIsNotFound() throws Exception { // TC-FB-06
        TestWorld w = new TestWorld();
        assertThrows(NotFoundException.class, () -> w.feedback.findSession("nope"));
        assertThrows(NotFoundException.class, () -> w.feedback.findSession(null));
    }

    @Test
    public void codeIsGivenBackIfSavingFails() throws Exception { // TC-FB-07
        TestWorld w = new TestWorld();
        String code = w.codes.generate(w.session.getId(), 1).get(0);
        w.responseRepo.failNextSave = true;
        assertThrows(IllegalStateException.class, () -> w.feedback.submit(w.session.getPublicToken(), code,
                w.answers(4, 5, 3, "About right", null)));
        assertEquals(0, w.codes.countUsed(w.session.getId()));
        w.feedback.submit(w.session.getPublicToken(), code, w.answers(4, 5, 3, "About right", null));
        assertEquals(1, w.responseRepo.countBySession(w.session.getId()));
    }
}
