package com.companyd.feedback.analysis;

import com.companyd.feedback.model.Answer;
import com.companyd.feedback.model.Question;
import java.util.ArrayList;

/**
 * Mean, median, mode, standard deviation and distribution of a rating question.
 * Branch: feature/d2-statistical-analysis (Rathnayake)
 */
public class RatingAnalysis implements AnalysisStrategy {

    @Override
    public QuestionResult analyse(Question question, ArrayList<Answer> answers) {
        int[] ratings = new int[answers.size()];
        for (int i = 0; i < answers.size(); i++) {
            ratings[i] = answers.get(i).getRating();
        }
        QuestionResult result = new QuestionResult(question.getPrompt(), question.getSection(), question.getType());
        result.setAnswered(ratings.length);
        result.setMean(Statistics.round2(Statistics.mean(ratings)));
        result.setMedian(Statistics.median(ratings));
        result.setMode(Statistics.mode(ratings));
        result.setStandardDeviation(Statistics.round2(Statistics.standardDeviation(ratings)));
        result.setDistribution(Statistics.distribution(ratings));
        return result;
    }
}
