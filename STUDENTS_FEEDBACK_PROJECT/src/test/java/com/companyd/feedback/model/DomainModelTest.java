package com.companyd.feedback.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.companyd.feedback.exception.InvalidStatusTransitionException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/**
 * Tests for the domain classes (TC-DM-01 to TC-DM-12).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class DomainModelTest {

    @Test
    public void ratingMustBeOneToFive() { // TC-DM-01
        RatingQuestion q = new RatingQuestion("Clear?", "A", true, 1);
        assertNull(q.validate(new Answer(1, 5, null, null)));
        assertEquals("Choose a rating from 1 to 5.", q.validate(new Answer(1, 6, null, null)));
    }

    @Test
    public void mandatoryQuestionNeedsAnswer() { // TC-DM-02
        RatingQuestion q = new RatingQuestion("Clear?", "A", true, 1);
        assertEquals("This question is required.", q.validate(null));
    }

    @Test
    public void optionalQuestionMayBeSkipped() { // TC-DM-03
        TextQuestion q = new TextQuestion("Comments", "E", false, 1);
        assertNull(q.validate(new Answer(1, null, null, "   ")));
    }

    @Test
    public void choiceMustBeOneOfTheOptions() { // TC-DM-04
        MultipleChoiceQuestion q = new MultipleChoiceQuestion("Workload", "C", true, 1,
                new ArrayList<String>(Arrays.asList("Light", "Right", "Heavy")));
        assertNull(q.validate(new Answer(1, null, "Right", null)));
        assertEquals("Choose one of the given options.", q.validate(new Answer(1, null, "Other", null)));
    }

    @Test
    public void choiceNeedsTwoOptions() { // TC-DM-05
        assertThrows(IllegalArgumentException.class, () -> new MultipleChoiceQuestion("Q", "C", true, 1,
                new ArrayList<String>(Arrays.asList("Only one"))));
    }

    @Test
    public void textHasMaximumLength() { // TC-DM-06
        TextQuestion q = new TextQuestion("Comments", "E", false, 1);
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < 1001; i++) {
            longText.append('x');
        }
        assertNotEquals(null, q.validate(new Answer(1, null, null, longText.toString())));
    }

    @Test
    public void reportWorkflowArrows() { // TC-DM-07 (FR16)
        assertTrue(ReportStatus.DRAFT.canMoveTo(ReportStatus.PENDING_APPROVAL));
        assertTrue(ReportStatus.PENDING_APPROVAL.canMoveTo(ReportStatus.APPROVED));
        assertTrue(ReportStatus.PENDING_APPROVAL.canMoveTo(ReportStatus.REJECTED));
        assertTrue(ReportStatus.REJECTED.canMoveTo(ReportStatus.DRAFT));
        assertFalse(ReportStatus.DRAFT.canMoveTo(ReportStatus.APPROVED));
        assertFalse(ReportStatus.APPROVED.canMoveTo(ReportStatus.DRAFT));
    }

    @Test
    public void reportRejectsWrongMove() { // TC-DM-08
        Report r = new Report(1);
        assertThrows(InvalidStatusTransitionException.class, () -> r.moveTo(ReportStatus.APPROVED));
        assertEquals(ReportStatus.DRAFT, r.getStatus());
    }

    @Test
    public void moduleCodeFormat() { // TC-DM-09
        assertEquals("EC2493", new CourseModule("ec2493", "OOP", 2).getCode());
        assertThrows(IllegalArgumentException.class, () -> new CourseModule("OOP", "OOP", 2));
        assertThrows(IllegalArgumentException.class, () -> new CourseModule("EC2493", "OOP", 7));
    }

    @Test
    public void sessionOpenOnlyBetweenDates() { // TC-DM-10
        FeedbackSession s = new FeedbackSession("EC2493", 1, 1, LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 20), 40);
        assertTrue(s.isAcceptingOn(LocalDate.of(2026, 12, 20)));
        assertFalse(s.isAcceptingOn(LocalDate.of(2026, 12, 21)));
        s.close();
        assertFalse(s.isAcceptingOn(LocalDate.of(2026, 12, 10)));
    }

    @Test
    public void usersKnowTheirRoleAndPage() { // TC-DM-11 (polymorphism)
        User[] users = {new Administrator("admin", "Admin", "a@x.lk"), new Dean("dean", "Dean", "d@x.lk"),
            new LecturerInCharge("lic", "Dr. Nimal Perera", "n@x.lk", "ECE")};
        assertEquals(Role.ADMIN, users[0].getRole());
        assertEquals("/dean.html", users[1].getHomePage());
        assertEquals("Perera", ((LecturerInCharge) users[2]).getSurname());
        assertThrows(IllegalArgumentException.class, () -> users[0].setEmail("not-an-email"));
    }

    @Test
    public void responseHasRandomIdAndNoTime() { // TC-DM-12 (anonymity)
        FeedbackResponse a = new FeedbackResponse(1, LocalDate.of(2026, 12, 10), new ArrayList<Answer>());
        FeedbackResponse b = new FeedbackResponse(1, LocalDate.of(2026, 12, 10), new ArrayList<Answer>());
        assertNotEquals(a.getId(), b.getId());
        assertEquals(36, a.getId().length());
        assertEquals(LocalDate.of(2026, 12, 10), a.getSubmittedDate());
    }
}
