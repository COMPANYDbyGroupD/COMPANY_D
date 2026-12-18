package com.companyd.studentfeedback.analysis;

import java.util.List;

/**
 * Summary of all free-text comments of a session (FR13).
 *
 * @param total       number of comments
 * @param positive    comments tagged positive
 * @param negative    comments tagged negative
 * @param neutral     comments tagged neutral
 * @param topKeywords most frequent keywords
 * @param comments    each comment with its tag, in random order
 */
public record CommentSummary(
        int total,
        int positive,
        int negative,
        int neutral,
        List<KeywordCount> topKeywords,
        List<TaggedComment> comments) {

    /** Makes defensive copies. */
    public CommentSummary {
        topKeywords = List.copyOf(topKeywords);
        comments = List.copyOf(comments);
    }

    /**
     * A keyword and how often it appears.
     *
     * @param word  keyword
     * @param count occurrences
     */
    public record KeywordCount(String word, long count) {
    }

    /**
     * A comment with its sentiment.
     *
     * @param question  display number of the question it answered
     * @param text      comment text
     * @param sentiment tag
     */
    public record TaggedComment(int question, String text, Sentiment sentiment) {
    }
}
