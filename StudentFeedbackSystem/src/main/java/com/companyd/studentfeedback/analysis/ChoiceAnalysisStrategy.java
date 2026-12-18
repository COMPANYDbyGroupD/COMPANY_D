package com.companyd.studentfeedback.analysis;

import com.companyd.studentfeedback.model.Answer;
import com.companyd.studentfeedback.model.MultipleChoiceQuestion;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.QuestionType;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Counts how often each option was chosen and reports the most chosen option as the mode. */
@Component
public class ChoiceAnalysisStrategy implements AnalysisStrategy {

    @Override
    public QuestionType supportedType() {
        return QuestionType.MULTIPLE_CHOICE;
    }

    @Override
    public QuestionStatistics analyse(Question question, int number, List<Answer> answers) {
        Map<String, Long> distribution = new LinkedHashMap<>();
        if (question instanceof MultipleChoiceQuestion mcq) {
            mcq.getOptions().forEach(o -> distribution.put(o, 0L));
        }
        List<String> chosen = answers.stream()
                .map(Answer::getSelectedOption)
                .filter(Objects::nonNull)
                .toList();
        chosen.forEach(o -> distribution.merge(o, 1L, Long::sum));
        String mode = distribution.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("-");
        return new QuestionStatistics(
                question.getId(), number, question.getSection(), question.getPrompt(),
                QuestionType.MULTIPLE_CHOICE, chosen.size(), null, null, mode, null, distribution, List.of());
    }
}
