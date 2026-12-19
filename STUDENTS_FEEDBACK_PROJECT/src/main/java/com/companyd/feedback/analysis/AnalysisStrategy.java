package com.companyd.feedback.analysis;

import com.companyd.feedback.model.Answer;
import com.companyd.feedback.model.Question;
import java.util.ArrayList;

/**
 * How to analyse one type of question (Strategy pattern).
 * RatingAnalysis, ChoiceAnalysis and TextAnalysis each implement it in their own way.
 * Branch: feature/d2-statistical-analysis (Rathnayake)
 */
public interface AnalysisStrategy {

    /**
     * @param question the question
     * @param answers  the non-empty answers to it
     * @return the result for the report
     */
    QuestionResult analyse(Question question, ArrayList<Answer> answers);
}
