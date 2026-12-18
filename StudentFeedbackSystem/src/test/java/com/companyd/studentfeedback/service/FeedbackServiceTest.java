package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.TestData;
import com.companyd.studentfeedback.dto.AnswerInput;
import com.companyd.studentfeedback.exception.DuplicateSubmissionException;
import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.exception.SessionClosedException;
import com.companyd.studentfeedback.exception.ValidationException;
import com.companyd.studentfeedback.model.FeedbackResponse;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.MultipleChoiceQuestion;
import com.companyd.studentfeedback.model.RatingQuestion;
import com.companyd.studentfeedback.model.TextQuestion;
import com.companyd.studentfeedback.repository.ResponseRepository;
import com.companyd.studentfeedback.repository.SessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** TC-FB-01 to TC-FB-07: student submission flow (FR3 to FR6, anonymity). */
@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private SessionRepository sessions;
    @Mock
    private ResponseRepository responses;
    @Mock
    private AccessCodeService codes;

    private FeedbackService service;
    private FeedbackSession session;
    private RatingQuestion rating;
    private MultipleChoiceQuestion choice;
    private TextQuestion text;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-05T04:00:00Z"), ZoneId.of("Asia/Colombo"));
        service = new FeedbackService(sessions, responses, codes, clock);
        rating = TestData.rating(1, "A. Teaching", 1);
        choice = TestData.choice(2, 2);
        text = TestData.text(3, 3);
        session = TestData.session(9L, List.of(rating, choice, text), LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 10));
    }

    private List<AnswerInput> fullAnswers() {
        return List.of(new AnswerInput(1L, 4, null, null), new AnswerInput(2L, null, "Mostly", null),
                new AnswerInput(3L, null, null, "Good labs"));
    }

    @Test
    @DisplayName("TC-FB-01 valid submission redeems the code and saves one response with the date only")
    void validSubmission() {
        when(sessions.findByPublicToken("tok")).thenReturn(Optional.of(session));
        service.submit("tok", "ABCD-EFGH", fullAnswers());
        verify(codes).redeem(session, "ABCD-EFGH");
        ArgumentCaptor<FeedbackResponse> saved = ArgumentCaptor.forClass(FeedbackResponse.class);
        verify(responses).save(saved.capture());
        FeedbackResponse r = saved.getValue();
        assertThat(r.getAnswers()).hasSize(3);
        assertThat(r.getSubmittedDate()).isEqualTo(LocalDate.of(2026, 12, 5));
        assertThat(r.getId()).hasSize(36);
    }

    @Test
    @DisplayName("TC-FB-02 optional questions may be left blank")
    void optionalBlank() {
        when(sessions.findByPublicToken("tok")).thenReturn(Optional.of(session));
        service.submit("tok", "CODE", List.of(new AnswerInput(1L, 5, null, null),
                new AnswerInput(2L, null, "Always", null), new AnswerInput(3L, null, null, "  ")));
        ArgumentCaptor<FeedbackResponse> saved = ArgumentCaptor.forClass(FeedbackResponse.class);
        verify(responses).save(saved.capture());
        assertThat(saved.getValue().getAnswers()).hasSize(2);
    }

    @Test
    @DisplayName("TC-FB-03 missing mandatory answers are reported per question and the code is NOT used")
    void missingMandatory() {
        when(sessions.findByPublicToken("tok")).thenReturn(Optional.of(session));
        assertThatThrownBy(() -> service.submit("tok", "CODE", List.of(new AnswerInput(3L, null, null, "hi"))))
                .isInstanceOf(ValidationException.class)
                .satisfies(e -> assertThat(((ValidationException) e).getFieldErrors()).containsKeys("1", "2"));
        verify(codes, never()).redeem(any(), anyString());
        verify(responses, never()).save(any());
    }

    @Test
    @DisplayName("TC-FB-04 out-of-range rating is rejected")
    void badRating() {
        when(sessions.findByPublicToken("tok")).thenReturn(Optional.of(session));
        assertThatThrownBy(() -> service.submit("tok", "CODE", List.of(new AnswerInput(1L, 9, null, null),
                new AnswerInput(2L, null, "Always", null)))).isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("TC-FB-05 submission outside the window throws SessionClosedException")
    void closed() {
        session.close();
        when(sessions.findByPublicToken("tok")).thenReturn(Optional.of(session));
        assertThatThrownBy(() -> service.submit("tok", "CODE", fullAnswers())).isInstanceOf(SessionClosedException.class);
    }

    @Test
    @DisplayName("TC-FB-06 a reused code stops the submission and nothing is saved (FR5)")
    void duplicate() {
        when(sessions.findByPublicToken("tok")).thenReturn(Optional.of(session));
        doThrow(new DuplicateSubmissionException()).when(codes).redeem(session, "USED");
        assertThatThrownBy(() -> service.submit("tok", "USED", fullAnswers()))
                .isInstanceOf(DuplicateSubmissionException.class);
        verify(responses, never()).save(any());
    }

    @Test
    @DisplayName("TC-FB-07 unknown link gives 404, open flag follows the window")
    void unknownLink() {
        when(sessions.findByPublicToken("nope")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.sessionForToken("nope")).isInstanceOf(ResourceNotFoundException.class);
        assertThat(service.isOpen(session)).isTrue();
    }
}
