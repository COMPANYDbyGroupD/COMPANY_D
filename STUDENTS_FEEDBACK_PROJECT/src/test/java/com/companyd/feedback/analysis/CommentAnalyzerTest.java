package com.companyd.feedback.analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import org.junit.jupiter.api.Test;

/**
 * Tests for CommentAnalyzer (TC-AN-09 to TC-AN-13).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class CommentAnalyzerTest {

    private final CommentAnalyzer analyzer = new CommentAnalyzer();

    @Test
    public void positiveComment() { // TC-AN-09
        assertEquals(Sentiment.POSITIVE, analyzer.tag("Very clear and helpful lectures"));
    }

    @Test
    public void negativeComment() { // TC-AN-10
        assertEquals(Sentiment.NEGATIVE, analyzer.tag("Lectures were rushed and confusing"));
    }

    @Test
    public void negationTurnsMeaningAround() { // TC-AN-11
        assertEquals(Sentiment.NEGATIVE, analyzer.tag("The notes were not clear"));
        assertEquals(Sentiment.POSITIVE, analyzer.tag("It was not boring at all"));
    }

    @Test
    public void neutralWhenNoOpinionWords() { // TC-AN-12
        assertEquals(Sentiment.NEUTRAL, analyzer.tag("Please record the sessions"));
        assertEquals(Sentiment.NEUTRAL, analyzer.tag(""));
    }

    @Test
    public void keywordsSkipStopWordsAndCount() { // TC-AN-13
        ArrayList<String> comments = new ArrayList<String>(Arrays.asList(
                "The labs were helpful", "Helpful labs and clear slides", "Slides were late"));
        LinkedHashMap<String, Integer> top = analyzer.topKeywords(comments, 3);
        assertEquals(Integer.valueOf(2), top.get("helpful"));
        assertEquals(Integer.valueOf(2), top.get("labs"));
        assertTrue(!top.containsKey("the") && !top.containsKey("were"));
        CommentSummary summary = analyzer.summarise(comments);
        assertEquals(3, summary.getTotal());
        assertEquals(2, summary.getPositive());
        assertEquals(1, summary.getNegative());
    }
}
