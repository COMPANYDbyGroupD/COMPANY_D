package com.companyd.feedback.service;

import com.companyd.feedback.exception.FeedbackException;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.exception.SessionClosedException;
import com.companyd.feedback.exception.ValidationException;
import com.companyd.feedback.model.Answer;
import com.companyd.feedback.model.FeedbackResponse;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.Question;
import com.companyd.feedback.repository.ResponseRepository;
import com.companyd.feedback.repository.SessionRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Takes a student's answers (FR1-FR6). Order of the steps:
 * 1. the session must be open, 2. every answer must be valid,
 * 3. the access code is used, 4. the answers are saved with the DATE only.
 * Step 3 comes after step 2 so a student with a mistake does not lose the code.
 * Branch: feature/d1-submission (Geethanjalee)
 */
public class FeedbackService {

    private final SessionRepository sessions;
    private final ResponseRepository responses;
    private final QuestionService questions;
    private final AccessCodeService accessCodes;
    private final Clock clock;

    public FeedbackService(SessionRepository sessions, ResponseRepository responses, QuestionService questions,
                           AccessCodeService accessCodes, Clock clock) {
        this.sessions = sessions;
        this.responses = responses;
        this.questions = questions;
        this.accessCodes = accessCodes;
        this.clock = clock;
    }

    public FeedbackSession findSession(String token) throws NotFoundException {
        FeedbackSession session = token == null ? null : sessions.findByToken(token);
        if (session == null) {
            throw new NotFoundException("This feedback link is not valid.");
        }
        return session;
    }

    public boolean isOpen(FeedbackSession session) {
        return session.isAcceptingOn(LocalDate.now(clock));
    }

    /**
     * Saves one anonymous response.
     * @param answers question id and answer, from the form
     */
    public void submit(String token, String code, HashMap<Long, Answer> answers) throws FeedbackException {
        FeedbackSession session = findSession(token);
        if (!isOpen(session)) {
            throw new SessionClosedException("Feedback for this module is not open at the moment.");
        }

        HashMap<String, String> errors = new HashMap<String, String>();
        ArrayList<Answer> toSave = new ArrayList<Answer>();
        for (Question question : questions.forSession(session)) {
            Answer answer = answers.get(question.getId());
            String error = question.validate(answer); // each question type checks its own answer
            if (error != null) {
                errors.put(String.valueOf(question.getId()), error);
            } else if (answer != null && !answer.isEmpty()) {
                toSave.add(answer);
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationException("Please correct the highlighted questions.", errors);
        }

        long codeId = accessCodes.redeem(session.getId(), code);
        try {
            responses.save(new FeedbackResponse(session.getId(), LocalDate.now(clock), toSave));
        } catch (RuntimeException e) {
            accessCodes.release(codeId); // give the code back so the student can try again
            throw e;
        }
    }
}
