package com.companyd.studentfeedback.model;

import com.companyd.studentfeedback.TestData;
import com.companyd.studentfeedback.exception.InvalidStatusTransitionException;
import com.companyd.studentfeedback.exception.ValidationException;
import com.companyd.studentfeedback.service.QuestionFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** TC-DM-01 to TC-DM-14: encapsulation, inheritance, polymorphism and the report state machine. */
class DomainModelTest {

    @Test
    @DisplayName("TC-DM-01 module setters validate code and level (encapsulation)")
    void moduleValidation() {
        CourseModule m = new CourseModule("ec2493", "OOP", 2);
        assertThat(m.getCode()).isEqualTo("EC2493");
        assertThatThrownBy(() -> m.setLevel(7)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CourseModule("XYZ", "Bad", 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("TC-DM-02 user email must be valid; username is normalised")
    void userValidation() {
        LecturerInCharge l = new LecturerInCharge(" Lic.Perera ", "Dr. Nimal Perera", "n.perera@eng.lk", null);
        assertThat(l.getUsername()).isEqualTo("lic.perera");
        assertThat(l.getSurname()).isEqualTo("Perera");
        assertThatThrownBy(() -> l.setEmail("not-an-email")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("TC-DM-03 each User subclass reports its own role (polymorphism)")
    void roles() {
        List<User> users = List.of(new Administrator("a", "A", "a@x.lk"), new Dean("d", "D", "d@x.lk"),
                new LecturerInCharge("l", "L", "l@x.lk", null));
        assertThat(users).extracting(User::getRole).containsExactly(Role.ADMIN, Role.DEAN, Role.LIC);
        assertThat(users.get(0).canLogin()).isFalse(); // no password yet
    }

    @Test
    @DisplayName("TC-DM-04 semester and session dates must be in order")
    void dates() {
        assertThatThrownBy(() -> new Semester("S", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 1, 1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TestData.session(1L, List.of(TestData.rating(1, "A", 1)),
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("TC-DM-05 session accepts feedback only inside its window and until closed")
    void sessionWindow() {
        FeedbackSession s = TestData.session(1L, List.of(TestData.rating(1, "A", 1)),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 10));
        assertThat(s.isAcceptingOn(LocalDate.of(2026, 11, 30))).isFalse();
        assertThat(s.isAcceptingOn(LocalDate.of(2026, 12, 1))).isTrue();
        assertThat(s.isAcceptingOn(LocalDate.of(2026, 12, 10))).isTrue();
        assertThat(s.isAcceptingOn(LocalDate.of(2026, 12, 11))).isFalse();
        s.close();
        assertThat(s.isAcceptingOn(LocalDate.of(2026, 12, 5))).isFalse();
        assertThat(s.getPublicToken()).hasSize(24);
    }

    @Test
    @DisplayName("TC-DM-06 deactivated questions cannot be assigned to a session (FR8)")
    void deactivatedQuestion() {
        RatingQuestion q = TestData.rating(1, "A", 1);
        q.deactivate();
        assertThatThrownBy(() -> TestData.session(1L, List.of(q), LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 2))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("TC-DM-07 mandatory question rejects a missing answer (FR4)")
    void mandatory() {
        RatingQuestion q = TestData.rating(1, "A", 1);
        assertThatThrownBy(() -> q.validate(null)).isInstanceOf(ValidationException.class)
                .hasMessageContaining("required");
        TextQuestion optional = TestData.text(2, 2);
        optional.validate(null); // optional: no error
    }

    @Test
    @DisplayName("TC-DM-08 rating must be 1-5")
    void ratingRange() {
        RatingQuestion q = TestData.rating(1, "A", 1);
        q.validate(new Answer(q, 5, null, null));
        assertThatThrownBy(() -> q.validate(new Answer(q, 6, null, null))).isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> q.validate(new Answer(q, 0, null, null))).isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("TC-DM-09 multiple choice accepts only listed options")
    void choiceOptions() {
        MultipleChoiceQuestion q = TestData.choice(1, 1);
        q.validate(new Answer(q, null, "Mostly", null));
        assertThatThrownBy(() -> q.validate(new Answer(q, null, "Maybe", null)))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> q.setOptions(List.of("Only one"))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("TC-DM-10 text answers longer than 1000 characters are rejected")
    void textLength() {
        TextQuestion q = TestData.text(1, 1);
        assertThatThrownBy(() -> q.validate(new Answer(q, null, null, "x".repeat(1001))))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    @DisplayName("TC-DM-11 QuestionFactory creates the right subclass (Factory Method)")
    void factory() {
        assertThat(QuestionFactory.create(QuestionType.RATING, "p", "s", true, 1, null))
                .isInstanceOf(RatingQuestion.class);
        assertThat(QuestionFactory.create(QuestionType.MULTIPLE_CHOICE, "p", "s", true, 1, List.of("a", "b")))
                .isInstanceOf(MultipleChoiceQuestion.class);
        assertThat(QuestionFactory.create(QuestionType.TEXT, "p", "s", false, 1, null)).isInstanceOf(TextQuestion.class);
        assertThatThrownBy(() -> QuestionFactory.create(null, "p", "s", true, 1, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("TC-DM-12 report workflow allows only legal transitions (FR16, State pattern)")
    void reportStates() {
        assertThat(ReportStatus.DRAFT.canTransitionTo(ReportStatus.PENDING_APPROVAL)).isTrue();
        assertThat(ReportStatus.DRAFT.canTransitionTo(ReportStatus.APPROVED)).isFalse();
        assertThat(ReportStatus.PENDING_APPROVAL.canTransitionTo(ReportStatus.REJECTED)).isTrue();
        assertThat(ReportStatus.REJECTED.canTransitionTo(ReportStatus.DRAFT)).isTrue();
        assertThat(ReportStatus.APPROVED.next()).isEmpty();
    }

    @Test
    @DisplayName("TC-DM-13 a draft report cannot be approved directly")
    void approveDraft() {
        Report r = new Report(TestData.session(1L, List.of(TestData.rating(1, "A", 1)),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2)));
        assertThatThrownBy(() -> r.approve("Dean")).isInstanceOf(InvalidStatusTransitionException.class);
        r.changeStatus(ReportStatus.PENDING_APPROVAL);
        r.approve("Prof. Dean");
        assertThat(r.getStatus()).isEqualTo(ReportStatus.APPROVED);
        assertThat(r.getDecidedBy()).isEqualTo("Prof. Dean");
        assertThat(r.getDecisionDate()).isNotNull();
    }

    @Test
    @DisplayName("TC-DM-14 rejection requires a comment (FR17)")
    void rejectNeedsComment() {
        Report r = new Report(TestData.session(1L, List.of(TestData.rating(1, "A", 1)),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2)));
        r.changeStatus(ReportStatus.PENDING_APPROVAL);
        assertThatThrownBy(() -> r.reject("Dean", " ")).isInstanceOf(IllegalArgumentException.class);
        r.reject("Dean", "Add the lab results");
        assertThat(r.getStatus()).isEqualTo(ReportStatus.REJECTED);
        assertThat(r.getDeanComment()).isEqualTo("Add the lab results");
    }

    @Test
    @DisplayName("TC-DM-15 email delivery records attempts and final status (FR22)")
    void delivery() {
        Report r = new Report(TestData.session(1L, List.of(TestData.rating(1, "A", 1)),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2)));
        EmailDelivery d = new EmailDelivery(r, "lic@test.lk");
        d.recordFailure("timeout", false);
        assertThat(d.getStatus()).isEqualTo(DeliveryStatus.RETRYING);
        d.recordFailure("timeout", true);
        assertThat(d.getStatus()).isEqualTo(DeliveryStatus.FAILED);
        d.recordSuccess();
        assertThat(d.getStatus()).isEqualTo(DeliveryStatus.SENT);
        assertThat(d.getAttempts()).isEqualTo(3);
    }
}
