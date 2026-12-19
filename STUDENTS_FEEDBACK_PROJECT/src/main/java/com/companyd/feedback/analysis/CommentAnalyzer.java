package com.companyd.feedback.analysis;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;

/**
 * Simple comment analysis written by our group (FR13):
 * 1. tag each comment POSITIVE, NEGATIVE or NEUTRAL using word lists,
 *    where "not", "never" etc. just before a word turns its meaning around;
 * 2. count the most common keywords, ignoring small common words.
 * Branch: feature/d2-text-analysis (Umanga)
 */
public class CommentAnalyzer {

    private static final HashSet<String> POSITIVE_WORDS = new HashSet<String>(Arrays.asList(
            "good", "great", "excellent", "clear", "clearly", "helpful", "useful", "interesting", "engaging",
            "well", "best", "enjoyed", "enjoy", "love", "loved", "like", "liked", "friendly", "supportive",
            "organized", "organised", "prepared", "patient", "easy", "understandable", "practical", "amazing",
            "awesome", "nice", "effective", "approachable", "fair", "informative", "fun", "valuable", "thanks",
            "thank"));

    private static final HashSet<String> NEGATIVE_WORDS = new HashSet<String>(Arrays.asList(
            "bad", "poor", "unclear", "confusing", "confused", "boring", "difficult", "hard", "fast", "rushed",
            "late", "slow", "disorganized", "disorganised", "unhelpful", "useless", "noisy", "heavy", "stress",
            "stressful", "worst", "hate", "lack", "missing", "inconsistent", "unfair", "problem", "problems",
            "struggle", "struggled", "delayed", "complicated", "clashed"));

    private static final HashSet<String> NEGATIONS = new HashSet<String>(Arrays.asList(
            "not", "no", "never", "dont", "didnt", "isnt", "wasnt"));

    private static final HashSet<String> STOP_WORDS = new HashSet<String>(Arrays.asList(
            "the", "a", "an", "and", "or", "but", "is", "are", "was", "were", "be", "been", "to", "of", "in",
            "on", "for", "with", "it", "this", "that", "i", "we", "you", "he", "she", "they", "my", "our",
            "his", "her", "their", "me", "us", "at", "as", "by", "so", "very", "more", "some", "can", "could",
            "would", "should", "will", "have", "has", "had", "do", "does", "did", "also", "all", "lecturer",
            "module", "lectures", "lecture", "sir", "madam", "miss", "really", "much", "many", "about", "from",
            "if", "when", "there", "which", "what", "than", "then", "just", "get", "got", "make", "made",
            "not", "no", "please", "its", "im", "any", "other", "too"));

    /** Positive, negative or neutral for one comment. */
    public Sentiment tag(String comment) {
        String[] words = splitWords(comment);
        int score = 0;
        for (int i = 0; i < words.length; i++) {
            int value = 0;
            if (POSITIVE_WORDS.contains(words[i])) {
                value = 1;
            } else if (NEGATIVE_WORDS.contains(words[i])) {
                value = -1;
            }
            if (value != 0 && i > 0 && NEGATIONS.contains(words[i - 1])) {
                value = -value; // "not clear" is negative
            }
            score += value;
        }
        if (score > 0) {
            return Sentiment.POSITIVE;
        }
        if (score < 0) {
            return Sentiment.NEGATIVE;
        }
        return Sentiment.NEUTRAL;
    }

    /**
     * The most common keywords (3 letters or more, not a stop word).
     * Most common first; equal counts in alphabetical order.
     */
    public LinkedHashMap<String, Integer> topKeywords(ArrayList<String> comments, int limit) {
        HashMap<String, Integer> counts = new HashMap<String, Integer>();
        for (String comment : comments) {
            for (String word : splitWords(comment)) {
                if (word.length() >= 3 && !STOP_WORDS.contains(word)) {
                    Integer old = counts.get(word);
                    counts.put(word, old == null ? 1 : old + 1);
                }
            }
        }
        ArrayList<String> words = new ArrayList<String>(counts.keySet());
        words.sort((a, b) -> {
            int byCount = counts.get(b) - counts.get(a);
            return byCount != 0 ? byCount : a.compareTo(b);
        });
        LinkedHashMap<String, Integer> top = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < words.size() && i < limit; i++) {
            top.put(words.get(i), counts.get(words.get(i)));
        }
        return top;
    }

    /** Counts the feelings and finds the top 10 keywords. */
    public CommentSummary summarise(ArrayList<String> comments) {
        int positive = 0;
        int negative = 0;
        for (String comment : comments) {
            Sentiment s = tag(comment);
            if (s == Sentiment.POSITIVE) {
                positive++;
            } else if (s == Sentiment.NEGATIVE) {
                negative++;
            }
        }
        int neutral = comments.size() - positive - negative;
        return new CommentSummary(comments.size(), positive, negative, neutral, topKeywords(comments, 10));
    }

    /** Lower case words without punctuation. "Don't" becomes "dont". */
    private String[] splitWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new String[0];
        }
        String cleaned = text.toLowerCase().replace("'", "").replaceAll("[^a-z]+", " ").trim();
        if (cleaned.isEmpty()) {
            return new String[0];
        }
        return cleaned.split(" ");
    }
}
