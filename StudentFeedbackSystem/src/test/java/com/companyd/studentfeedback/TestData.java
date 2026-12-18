package com.companyd.studentfeedback;

import com.companyd.studentfeedback.model.Answer;
import com.companyd.studentfeedback.model.CourseModule;
import com.companyd.studentfeedback.model.FeedbackResponse;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.LecturerInCharge;
import com.companyd.studentfeedback.model.MultipleChoiceQuestion;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.RatingQuestion;
import com.companyd.studentfeedback.model.Semester;
import com.companyd.studentfeedback.model.TextQuestion;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;

/** Builds in-memory domain objects (with IDs) for unit tests. Sample data only. */
public final class TestData {

    private TestData() {
    }

    /** Sets the private id field, as the database would. */
    public static <T> T withId(T entity, Object id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    public static RatingQuestion rating(long id, String section, int order) {
        return withId(new RatingQuestion("Rating question " + id, section, true, order), id);
    }

    public static MultipleChoiceQuestion choice(long id, int order) {
        return withId(new MultipleChoiceQuestion("Choice question " + id, "B. Materials", true, order,
                List.of("Always", "Mostly", "Sometimes", "Rarely")), id);
    }

    public static TextQuestion text(long id, int order) {
        return withId(new TextQuestion("Comment question " + id, "E. Overall", false, order), id);
    }

    public static FeedbackSession session(long id, List<Question> questions, LocalDate open, LocalDate close) {
        CourseModule module = new CourseModule("EC2493", "Object Oriented Programming", 2);
        LecturerInCharge lic = withId(new LecturerInCharge("lic.test", "Dr. Test Perera", "lic@test.lk", "ECE"), 7L);
        Semester sem = withId(new Semester("2026 S2", LocalDate.of(2026, 7, 1), LocalDate.of(2026, 12, 31)), 3L);
        FeedbackSession s = withId(new FeedbackSession(module, lic, sem, open, close, 40), id);
        s.assignQuestions(questions);
        return s;
    }

    public static FeedbackResponse response(FeedbackSession s, Answer... answers) {
        FeedbackResponse r = new FeedbackResponse(s, LocalDate.of(2026, 12, 3));
        for (Answer a : answers) {
            r.addAnswer(a);
        }
        return r;
    }
}
