package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.dto.AnswerInput;
import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.exception.SessionClosedException;
import com.companyd.studentfeedback.exception.ValidationException;
import com.companyd.studentfeedback.model.Answer;
import com.companyd.studentfeedback.model.FeedbackResponse;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.repository.ResponseRepository;
import com.companyd.studentfeedback.repository.SessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Student submission flow (FR1 to FR6).
 *
 * <p>Order matters: answers are validated first, so a form with mistakes does
 * not use up the code; then the code is redeemed; then the response is saved
 * with the date only. All three steps run in one transaction.</p>
 */
@Service
public class FeedbackService {

    private final SessionRepository sessions;
    private final ResponseRepository responses;
    private final AccessCodeService accessCodes;
    private final Clock clock;

    /**
     * Creates the service.
     *
     * @param sessions    session repository
     * @param responses   response repository
     * @param accessCodes access code service
     * @param clock       clock used for "today" (replaceable in tests)
     */
    public FeedbackService(SessionRepository sessions, ResponseRepository responses, AccessCodeService accessCodes,
                           Clock clock) {
        this.sessions = sessions;
        this.responses = responses;
        this.accessCodes = accessCodes;
        this.clock = clock;
    }

    /**
     * Finds the session behind a student link.
     *
     * @param token public token
     * @return the session
     */
    @Transactional(readOnly = true)
    public FeedbackSession sessionForToken(String token) {
        return sessions.findByPublicToken(token).orElseThrow(() -> new ResourceNotFoundException("Session", "link"));
    }

    /**
     * Whether the session accepts feedback today.
     *
     * @param session the session
     * @return true if open
     */
    public boolean isOpen(FeedbackSession session) {
        return session.isAcceptingOn(LocalDate.now(clock));
    }

    /**
     * Validates and stores one anonymous submission.
     *
     * @param token      public token of the session
     * @param accessCode code from the slip
     * @param inputs     answers
     */
    @Transactional
    public void submit(String token, String accessCode, List<AnswerInput> inputs) {
        FeedbackSession session = sessionForToken(token);
        LocalDate today = LocalDate.now(clock);
        if (!session.isAcceptingOn(today)) {
            throw new SessionClosedException();
        }

        Map<Long, AnswerInput> byQuestion = inputs == null ? Map.of() : inputs.stream()
                .filter(a -> a.questionId() != null)
                .collect(Collectors.toMap(AnswerInput::questionId, Function.identity(), (a, b) -> b));

        FeedbackResponse response = new FeedbackResponse(session, today);
        Map<String, String> errors = new LinkedHashMap<>();
        for (Question q : session.getQuestions()) {
            AnswerInput in = byQuestion.get(q.getId());
            Answer answer = in == null ? null : new Answer(q, in.rating(), in.option(), in.text());
            try {
                q.validate(answer);
                if (answer != null && hasAnyValue(answer)) {
                    response.addAnswer(answer);
                }
            } catch (ValidationException e) {
                errors.putAll(e.getFieldErrors());
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationException("Please answer all required questions.", errors);
        }

        accessCodes.redeem(session, accessCode);
        responses.save(response);
    }

    /**
     * Number of responses of a session.
     *
     * @param sessionId session ID
     * @return count
     */
    @Transactional(readOnly = true)
    public long countResponses(Long sessionId) {
        return responses.countBySessionId(sessionId);
    }

    private boolean hasAnyValue(Answer a) {
        return a.getRatingValue() != null
                || (a.getSelectedOption() != null && !a.getSelectedOption().isBlank())
                || (a.getTextValue() != null && !a.getTextValue().isBlank());
    }
}
