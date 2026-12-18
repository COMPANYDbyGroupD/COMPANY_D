package com.companyd.studentfeedback.analysis;

import com.companyd.studentfeedback.model.QuestionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** TC-AN-09 to TC-AN-13: comment summary (FR13). */
class CommentAnalyzerTest {

    private final CommentAnalyzer analyzer = new CommentAnalyzer();

    @Test
    @DisplayName("TC-AN-09 positive words give a POSITIVE tag")
    void positive() {
        assertThat(analyzer.tag("Clear explanations and very helpful labs")).isEqualTo(Sentiment.POSITIVE);
    }

    @Test
    @DisplayName("TC-AN-10 negative words give a NEGATIVE tag")
    void negative() {
        assertThat(analyzer.tag("Lectures were rushed and confusing")).isEqualTo(Sentiment.NEGATIVE);
    }

    @Test
    @DisplayName("TC-AN-11 negation flips the word after it")
    void negation() {
        assertThat(analyzer.tag("The slides were not helpful")).isEqualTo(Sentiment.NEGATIVE);
        assertThat(analyzer.tag("Never boring")).isEqualTo(Sentiment.POSITIVE);
    }

    @Test
    @DisplayName("TC-AN-12 no sentiment words gives NEUTRAL")
    void neutral() {
        assertThat(analyzer.tag("Please record the sessions")).isEqualTo(Sentiment.NEUTRAL);
        assertThat(analyzer.tag(null)).isEqualTo(Sentiment.NEUTRAL);
    }

    @Test
    @DisplayName("TC-AN-13 keyword frequency ignores stop words and counts repeats")
    void keywords() {
        List<CommentSummary.KeywordCount> top = analyzer.topKeywords(List.of(
                "The labs were helpful", "Helpful labs and clear slides", "More labs please"), 3);
        assertThat(top.get(0)).isEqualTo(new CommentSummary.KeywordCount("labs", 3));
        assertThat(top.get(1)).isEqualTo(new CommentSummary.KeywordCount("helpful", 2));
        assertThat(top).extracting(CommentSummary.KeywordCount::word).doesNotContain("the", "and", "were");
    }

    @Test
    @DisplayName("TC-AN-14 summary counts each tag across text questions")
    void summarise() {
        QuestionStatistics liked = new QuestionStatistics(1L, 14, "E", "Liked", QuestionType.TEXT, 2, null, null,
                "-", null, Map.of(), List.of("Great module", "Clear and helpful"));
        QuestionStatistics improve = new QuestionStatistics(2L, 15, "E", "Improve", QuestionType.TEXT, 2, null, null,
                "-", null, Map.of(), List.of("Feedback was late", "Record lectures"));
        CommentSummary s = analyzer.summarise(List.of(liked, improve));
        assertThat(s.total()).isEqualTo(4);
        assertThat(s.positive()).isEqualTo(2);
        assertThat(s.negative()).isEqualTo(1);
        assertThat(s.neutral()).isEqualTo(1);
        assertThat(s.comments()).extracting(CommentSummary.TaggedComment::question).containsExactly(14, 14, 15, 15);
    }
}
