package com.companyd.studentfeedback.analysis;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Basic comment analysis built by the group (FR13): keyword frequency after
 * removing stop words, and positive/negative/neutral tagging using the word
 * lists below. A negation word ("not", "never") directly before a sentiment
 * word flips it.
 */
@Component
public class CommentAnalyzer {

    /** Words that carry a positive opinion. */
    static final Set<String> POSITIVE_WORDS = Set.of(
            "good", "great", "excellent", "clear", "clearly", "helpful", "useful", "interesting", "engaging",
            "well", "best", "enjoyed", "enjoy", "love", "loved", "like", "liked", "friendly", "supportive",
            "organized", "organised", "prepared", "patient", "easy", "understandable", "practical", "amazing",
            "awesome", "nice", "effective", "approachable", "fair", "informative", "fun", "valuable", "thanks");

    /** Words that carry a negative opinion. */
    static final Set<String> NEGATIVE_WORDS = Set.of(
            "bad", "poor", "unclear", "confusing", "confused", "boring", "difficult", "hard", "fast", "rushed",
            "late", "slow", "disorganized", "disorganised", "unhelpful", "useless", "noisy", "heavy", "stress",
            "stressful", "worst", "hate", "lack", "missing", "less", "inconsistent", "unfair", "problem",
            "problems", "struggle", "struggled", "too", "delayed", "complicated");

    private static final Set<String> NEGATIONS = Set.of("not", "no", "never", "dont", "don't", "didnt", "isnt");

    private static final Set<String> STOP_WORDS = Set.of(
            "the", "a", "an", "and", "or", "but", "is", "are", "was", "were", "be", "been", "to", "of", "in",
            "on", "for", "with", "it", "this", "that", "i", "we", "you", "he", "she", "they", "my", "our",
            "his", "her", "their", "me", "us", "at", "as", "by", "so", "very", "more", "some", "can", "could",
            "would", "should", "will", "have", "has", "had", "do", "does", "did", "also", "all", "lecturer",
            "module", "lectures", "lecture", "sir", "madam", "miss", "really", "much", "many", "about", "from",
            "if", "when", "there", "which", "what", "than", "then", "just", "get", "got", "make", "made",
            "not", "no", "please", "its", "it's", "im", "i'm", "be", "been");

    /**
     * Tags one comment.
     *
     * @param comment the comment
     * @return its sentiment
     */
    public Sentiment tag(String comment) {
        List<String> words = tokenize(comment);
        int score = 0;
        for (int i = 0; i < words.size(); i++) {
            String w = words.get(i);
            int value = POSITIVE_WORDS.contains(w) ? 1 : NEGATIVE_WORDS.contains(w) ? -1 : 0;
            if (value != 0 && i > 0 && NEGATIONS.contains(words.get(i - 1))) {
                value = -value;
            }
            score += value;
        }
        if (score > 0) {
            return Sentiment.POSITIVE;
        }
        return score < 0 ? Sentiment.NEGATIVE : Sentiment.NEUTRAL;
    }

    /**
     * Most frequent keywords across comments, ignoring stop words and words under three letters.
     *
     * @param comments comments to scan
     * @param limit    how many keywords to return
     * @return keywords with counts, most frequent first, ties alphabetical
     */
    public List<CommentSummary.KeywordCount> topKeywords(List<String> comments, int limit) {
        return comments.stream()
                .flatMap(c -> tokenize(c).stream())
                .filter(w -> w.length() >= 3 && !STOP_WORDS.contains(w))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .limit(limit)
                .map(e -> new CommentSummary.KeywordCount(e.getKey(), e.getValue()))
                .toList();
    }

    /**
     * Builds the full comment summary.
     *
     * @param textStats statistics of the session's text questions
     * @return the summary
     */
    public CommentSummary summarise(List<QuestionStatistics> textStats) {
        List<CommentSummary.TaggedComment> tagged = new ArrayList<>();
        List<String> all = new ArrayList<>();
        for (QuestionStatistics qs : textStats) {
            for (String c : qs.comments()) {
                tagged.add(new CommentSummary.TaggedComment(qs.number(), c, tag(c)));
                all.add(c);
            }
        }
        int pos = (int) tagged.stream().filter(t -> t.sentiment() == Sentiment.POSITIVE).count();
        int neg = (int) tagged.stream().filter(t -> t.sentiment() == Sentiment.NEGATIVE).count();
        return new CommentSummary(tagged.size(), pos, neg, tagged.size() - pos - neg, topKeywords(all, 10), tagged);
    }

    private List<String> tokenize(String text) {
        if (text == null) {
            return List.of();
        }
        return Arrays.stream(text.toLowerCase(Locale.ROOT).split("[^a-z']+"))
                .map(w -> w.replaceAll("^'+|'+$", ""))
                .filter(w -> !w.isBlank())
                .toList();
    }
}
