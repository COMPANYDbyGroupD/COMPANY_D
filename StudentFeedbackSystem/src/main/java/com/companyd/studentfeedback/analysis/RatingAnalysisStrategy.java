package com.companyd.studentfeedback.analysis;

import com.companyd.studentfeedback.model.Answer;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.QuestionType;
import com.companyd.studentfeedback.model.RatingQuestion;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.companyd.studentfeedback.analysis.StatisticsCalculator.round2;

/** Computes count, mean, median, mode, standard deviation and distribution for rating questions. */
@Component
public class RatingAnalysisStrategy implements AnalysisStrategy {

    @Override
    public QuestionType supportedType() {
        return QuestionType.RATING;
    }

    @Override
    public QuestionStatistics analyse(Question question, int number, List<Answer> answers) {
        List<Integer> ratings = answers.stream()
                .map(Answer::getRatingValue)
                .filter(Objects::nonNull)
                .toList();
        Map<String, Long> distribution = new LinkedHashMap<>();
        StatisticsCalculator.distribution(ratings, RatingQuestion.MIN, RatingQuestion.MAX)
                .forEach((rating, count) -> distribution.put(String.valueOf(rating), count));
        boolean any = !ratings.isEmpty();
        Integer mode = StatisticsCalculator.mode(ratings);
        return new QuestionStatistics(
                question.getId(), number, question.getSection(), question.getPrompt(), QuestionType.RATING,
                ratings.size(),
                any ? round2(StatisticsCalculator.mean(ratings)) : null,
                any ? round2(StatisticsCalculator.median(ratings)) : null,
                mode == null ? "-" : String.valueOf(mode),
                any ? round2(StatisticsCalculator.standardDeviation(ratings)) : null,
                distribution, List.of());
    }
}
