package com.companyd.feedback.analysis;

import com.companyd.feedback.model.Answer;
import com.companyd.feedback.model.MultipleChoiceQuestion;
import com.companyd.feedback.model.Question;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * Counts how many students chose each option of a multiple choice question.
 * Branch: feature/d2-statistical-analysis (Rathnayake)
 */
public class ChoiceAnalysis implements AnalysisStrategy {

    @Override
    public QuestionResult analyse(Question question, ArrayList<Answer> answers) {
        LinkedHashMap<String, Integer> counts = new LinkedHashMap<String, Integer>();
        // Every option appears in the report, even with 0 votes, in the same order as the form.
        for (String option : ((MultipleChoiceQuestion) question).getOptions()) {
            counts.put(option, 0);
        }
        for (Answer answer : answers) {
            String option = answer.getOption();
            if (counts.containsKey(option)) {
                counts.put(option, counts.get(option) + 1);
            }
        }
        QuestionResult result = new QuestionResult(question.getPrompt(), question.getSection(), question.getType());
        result.setAnswered(answers.size());
        result.setOptionCounts(counts);
        return result;
    }
}
