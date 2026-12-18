package com.companyd.studentfeedback.analysis;

import com.companyd.studentfeedback.model.Answer;
import com.companyd.studentfeedback.model.FeedbackResponse;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.QuestionType;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.companyd.studentfeedback.analysis.StatisticsCalculator.round2;

/**
 * Analysis engine (FR11 to FR13). Runs the right {@link AnalysisStrategy} for
 * each question, then computes section scores, overall score, response rate,
 * strengths, areas for improvement and the comment summary.
 */
@Service
public class AnalysisService {

    private final Map<QuestionType, AnalysisStrategy> strategies = new EnumMap<>(QuestionType.class);
    private final CommentAnalyzer commentAnalyzer;

    /**
     * Creates the service with every available strategy.
     *
     * @param strategyList    one strategy per question type
     * @param commentAnalyzer comment summariser
     */
    public AnalysisService(List<AnalysisStrategy> strategyList, CommentAnalyzer commentAnalyzer) {
        strategyList.forEach(s -> strategies.put(s.supportedType(), s));
        this.commentAnalyzer = commentAnalyzer;
    }

    /**
     * Analyses a session's responses.
     *
     * @param session   the session (its questions define the order)
     * @param responses the session's responses
     * @return the full analysis
     */
    public AnalysisResult analyse(FeedbackSession session, List<FeedbackResponse> responses) {
        List<FeedbackResponse> shuffled = new ArrayList<>(responses);
        Collections.shuffle(shuffled);

        Map<Long, List<Answer>> answersByQuestion = shuffled.stream()
                .flatMap(r -> r.getAnswers().stream())
                .collect(Collectors.groupingBy(a -> a.getQuestion().getId()));

        List<QuestionStatistics> stats = new ArrayList<>();
        int number = 1;
        for (Question q : session.getQuestions()) {
            AnalysisStrategy strategy = Objects.requireNonNull(strategies.get(q.getType()),
                    "No analysis strategy for " + q.getType());
            stats.add(strategy.analyse(q, number++, answersByQuestion.getOrDefault(q.getId(), List.of())));
        }

        List<QuestionStatistics> scored = stats.stream().filter(QuestionStatistics::isScored).toList();
        List<SectionScore> sections = sectionScores(scored);
        double overall = round2(scored.stream().mapToDouble(QuestionStatistics::mean).average().orElse(0.0));
        double rate = session.getEnrolment() == 0 ? 0.0
                : round2(100.0 * responses.size() / session.getEnrolment());

        Comparator<QuestionStatistics> byMean = Comparator.comparingDouble(QuestionStatistics::mean);
        List<QuestionStatistics> strengths = scored.stream().sorted(byMean.reversed()).limit(3).toList();
        List<QuestionStatistics> improvements = scored.stream().sorted(byMean).limit(3).toList();

        CommentSummary comments = commentAnalyzer.summarise(
                stats.stream().filter(s -> s.type() == QuestionType.TEXT).toList());

        return new AnalysisResult(responses.size(), session.getEnrolment(), rate, overall, stats, sections,
                strengths, improvements, comments);
    }

    private List<SectionScore> sectionScores(List<QuestionStatistics> scored) {
        Map<String, List<QuestionStatistics>> bySection = scored.stream()
                .collect(Collectors.groupingBy(QuestionStatistics::section, LinkedHashMap::new, Collectors.toList()));
        return bySection.entrySet().stream()
                .map(e -> new SectionScore(e.getKey(),
                        round2(e.getValue().stream().mapToDouble(QuestionStatistics::mean).average().orElse(0.0)),
                        e.getValue().size()))
                .toList();
    }
}
