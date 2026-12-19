package com.companyd.feedback.analysis;

import com.companyd.feedback.model.Answer;
import com.companyd.feedback.model.Question;
import java.util.ArrayList;

/**
 * Collects the comments of a text question. CommentAnalyzer looks at them later.
 * Branch: feature/d2-statistical-analysis (Rathnayake)
 */
public class TextAnalysis implements AnalysisStrategy {

    @Override
    public QuestionResult analyse(Question question, ArrayList<Answer> answers) {
        ArrayList<String> comments = new ArrayList<String>();
        for (Answer answer : answers) {
            comments.add(answer.getText());
        }
        QuestionResult result = new QuestionResult(question.getPrompt(), question.getSection(), question.getType());
        result.setAnswered(comments.size());
        result.setComments(comments);
        return result;
    }
}
