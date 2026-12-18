package com.companyd.studentfeedback.analysis;

import com.companyd.studentfeedback.model.Answer;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.QuestionType;

import java.util.List;

/**
 * Strategy pattern: one implementation per question type computes that type's
 * statistics. {@link AnalysisService} picks the strategy by type, so a new
 * question type needs only a new strategy (open/closed principle).
 */
public interface AnalysisStrategy {

    /**
     * The question type this strategy handles.
     *
     * @return the type
     */
    QuestionType supportedType();

    /**
     * Computes statistics for one question.
     *
     * @param question the question
     * @param number   its display number in the session
     * @param answers  answers to this question only
     * @return the statistics
     */
    QuestionStatistics analyse(Question question, int number, List<Answer> answers);
}
