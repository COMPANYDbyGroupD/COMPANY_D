package com.companyd.feedback.analysis;

import com.companyd.feedback.exception.InsufficientResponsesException;
import com.companyd.feedback.model.Answer;
import com.companyd.feedback.model.FeedbackResponse;
import com.companyd.feedback.model.Question;
import com.companyd.feedback.model.QuestionType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;

/**
 * Analyses all responses of a session (FR11-FR13).
 * It picks the right AnalysisStrategy for each question type, so adding a new
 * question type only needs a new strategy class (open/closed principle).
 * Branch: feature/d2-statistical-analysis (Rathnayake)
 */
public class AnalysisService {

    private final int minResponses;
    private final CommentAnalyzer commentAnalyzer;
    private final HashMap<QuestionType, AnalysisStrategy> strategies = new HashMap<QuestionType, AnalysisStrategy>();

    public AnalysisService(int minResponses, CommentAnalyzer commentAnalyzer) {
        this.minResponses = minResponses;
        this.commentAnalyzer = commentAnalyzer;
        strategies.put(QuestionType.RATING, new RatingAnalysis());
        strategies.put(QuestionType.MULTIPLE_CHOICE, new ChoiceAnalysis());
        strategies.put(QuestionType.TEXT, new TextAnalysis());
    }

    public int getMinResponses() {
        return minResponses;
    }

    /**
     * @param questions questions in form order
     * @param responses all responses of the session
     * @param enrolment number of students enrolled
     * @throws InsufficientResponsesException when there are fewer responses than the minimum (FR15)
     */
    public AnalysisResult analyse(ArrayList<Question> questions, ArrayList<FeedbackResponse> responses, int enrolment)
            throws InsufficientResponsesException {
        if (responses.size() < minResponses) {
            throw new InsufficientResponsesException("Only " + responses.size() + " response(s). At least "
                    + minResponses + " are needed before a report can be made.");
        }
        // Anonymity: mix the order so the report never shows the order students answered in.
        ArrayList<FeedbackResponse> mixed = new ArrayList<FeedbackResponse>(responses);
        Collections.shuffle(mixed);

        ArrayList<QuestionResult> results = new ArrayList<QuestionResult>();
        ArrayList<String> allComments = new ArrayList<String>();
        LinkedHashMap<String, ArrayList<Integer>> ratingsBySection = new LinkedHashMap<String, ArrayList<Integer>>();
        ArrayList<Integer> allRatings = new ArrayList<Integer>();

        int number = 1;
        for (Question question : questions) {
            ArrayList<Answer> answers = new ArrayList<Answer>();
            for (FeedbackResponse response : mixed) {
                Answer answer = response.getAnswerFor(question.getId());
                if (answer != null && !answer.isEmpty()) {
                    answers.add(answer);
                }
            }
            AnalysisStrategy strategy = strategies.get(question.getType());
            QuestionResult result = strategy.analyse(question, answers);
            result.setNumber(number);
            number++;
            results.add(result);

            if (question.getType() == QuestionType.RATING) {
                if (!ratingsBySection.containsKey(question.getSection())) {
                    ratingsBySection.put(question.getSection(), new ArrayList<Integer>());
                }
                for (Answer answer : answers) {
                    ratingsBySection.get(question.getSection()).add(answer.getRating());
                    allRatings.add(answer.getRating());
                }
            } else if (question.getType() == QuestionType.TEXT) {
                allComments.addAll(result.getComments());
            }
        }

        ArrayList<SectionScore> sections = new ArrayList<SectionScore>();
        for (String section : ratingsBySection.keySet()) {
            double mean = Statistics.mean(toArray(ratingsBySection.get(section)));
            sections.add(new SectionScore(section, Statistics.round2(mean)));
        }
        double overall = Statistics.round2(Statistics.mean(toArray(allRatings)));
        CommentSummary comments = commentAnalyzer.summarise(allComments);
        return new AnalysisResult(responses.size(), enrolment, results, sections, overall, comments);
    }

    private static int[] toArray(ArrayList<Integer> list) {
        int[] array = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = list.get(i);
        }
        return array;
    }
}
