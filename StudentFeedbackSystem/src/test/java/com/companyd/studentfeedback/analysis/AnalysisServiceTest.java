package com.companyd.studentfeedback.analysis;

import com.companyd.studentfeedback.TestData;
import com.companyd.studentfeedback.model.Answer;
import com.companyd.studentfeedback.model.FeedbackResponse;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.MultipleChoiceQuestion;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.QuestionType;
import com.companyd.studentfeedback.model.RatingQuestion;
import com.companyd.studentfeedback.model.TextQuestion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** TC-AN-15 to TC-AN-19: analysis engine and strategies (FR11, FR12, Strategy pattern). */
class AnalysisServiceTest {

    private AnalysisService service;
    private RatingQuestion teach1;
    private RatingQuestion teach2;
    private RatingQuestion assess;
    private MultipleChoiceQuestion choice;
    private TextQuestion comment;
    private FeedbackSession session;

    @BeforeEach
    void setUp() {
        service = new AnalysisService(List.of(new RatingAnalysisStrategy(), new ChoiceAnalysisStrategy(),
                new TextAnalysisStrategy()), new CommentAnalyzer());
        teach1 = TestData.rating(1, "A. Teaching", 1);
        teach2 = TestData.rating(2, "A. Teaching", 2);
        assess = TestData.rating(3, "C. Assessment", 3);
        choice = TestData.choice(4, 4);
        comment = TestData.text(5, 5);
        List<Question> qs = List.of(teach1, teach2, assess, choice, comment);
        session = TestData.session(10L, qs, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 10));
    }

    private List<FeedbackResponse> responses() {
        int[][] ratings = {{5, 4, 2}, {4, 4, 3}, {5, 5, 2}, {4, 3, 3}, {5, 4, 1}};
        String[] options = {"Always", "Mostly", "Mostly", "Sometimes", "Mostly"};
        String[] texts = {"Very helpful labs", null, "Feedback was late", null, "Great lecturer"};
        List<FeedbackResponse> list = new ArrayList<>();
        for (int i = 0; i < ratings.length; i++) {
            list.add(TestData.response(session,
                    new Answer(teach1, ratings[i][0], null, null),
                    new Answer(teach2, ratings[i][1], null, null),
                    new Answer(assess, ratings[i][2], null, null),
                    new Answer(choice, null, options[i], null),
                    new Answer(comment, null, null, texts[i])));
        }
        return list;
    }

    @Test
    @DisplayName("TC-AN-15 per-question statistics are computed by the matching strategy")
    void perQuestion() {
        AnalysisResult r = service.analyse(session, responses());
        QuestionStatistics q1 = r.questions().get(0);
        assertThat(q1.type()).isEqualTo(QuestionType.RATING);
        assertThat(q1.count()).isEqualTo(5);
        assertThat(q1.mean()).isEqualTo(4.6);
        assertThat(q1.median()).isEqualTo(5.0);
        assertThat(q1.mode()).isEqualTo("5");
        assertThat(q1.stdDev()).isEqualTo(0.55);
        assertThat(q1.distribution()).containsEntry("5", 3L).containsEntry("4", 2L).containsEntry("1", 0L);

        QuestionStatistics q4 = r.questions().get(3);
        assertThat(q4.mode()).isEqualTo("Mostly");
        assertThat(q4.distribution()).containsEntry("Mostly", 3L).containsEntry("Rarely", 0L);

        QuestionStatistics q5 = r.questions().get(4);
        assertThat(q5.count()).isEqualTo(3);
        assertThat(q5.comments()).containsExactlyInAnyOrder("Very helpful labs", "Feedback was late", "Great lecturer");
    }

    @Test
    @DisplayName("TC-AN-16 section scores, overall score and response rate (FR12)")
    void sectionsAndOverall() {
        AnalysisResult r = service.analyse(session, responses());
        assertThat(r.sections()).extracting(SectionScore::section).containsExactly("A. Teaching", "C. Assessment");
        // Teaching: (4.6 + 4.0) / 2 = 4.3 ; Assessment: 2.2
        assertThat(r.sections().get(0).average()).isEqualTo(4.3);
        assertThat(r.sections().get(1).average()).isEqualTo(2.2);
        assertThat(r.overallScore()).isEqualTo(3.6);
        assertThat(r.responseRate()).isEqualTo(12.5); // 5 of 40
    }

    @Test
    @DisplayName("TC-AN-17 strengths are the highest means, improvements the lowest")
    void highlights() {
        AnalysisResult r = service.analyse(session, responses());
        assertThat(r.strengths().get(0).questionId()).isEqualTo(1L);
        assertThat(r.improvements().get(0).questionId()).isEqualTo(3L);
    }

    @Test
    @DisplayName("TC-AN-18 comment summary is included")
    void comments() {
        AnalysisResult r = service.analyse(session, responses());
        assertThat(r.commentSummary().total()).isEqualTo(3);
        assertThat(r.commentSummary().positive()).isEqualTo(2);
        assertThat(r.commentSummary().negative()).isEqualTo(1);
    }

    @Test
    @DisplayName("TC-AN-19 a session with no answers still analyses without errors")
    void empty() {
        AnalysisResult r = service.analyse(session, List.of());
        assertThat(r.responseCount()).isZero();
        assertThat(r.overallScore()).isZero();
        assertThat(r.questions().get(0).mean()).isNull();
        assertThat(r.questions().get(0).isScored()).isFalse();
    }
}
