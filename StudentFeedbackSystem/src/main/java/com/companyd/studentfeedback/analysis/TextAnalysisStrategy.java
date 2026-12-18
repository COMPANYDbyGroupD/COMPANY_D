package com.companyd.studentfeedback.analysis;

import com.companyd.studentfeedback.model.Answer;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.QuestionType;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Collects free-text comments. Comments are shuffled so their order cannot be
 * matched to submission order (anonymity).
 */
@Component
public class TextAnalysisStrategy implements AnalysisStrategy {

    @Override
    public QuestionType supportedType() {
        return QuestionType.TEXT;
    }

    @Override
    public QuestionStatistics analyse(Question question, int number, List<Answer> answers) {
        List<String> comments = new ArrayList<>(answers.stream()
                .map(Answer::getTextValue)
                .filter(t -> t != null && !t.isBlank())
                .toList());
        Collections.shuffle(comments);
        return new QuestionStatistics(
                question.getId(), number, question.getSection(), question.getPrompt(), QuestionType.TEXT,
                comments.size(), null, null, "-", null, Map.of(), comments);
    }
}
