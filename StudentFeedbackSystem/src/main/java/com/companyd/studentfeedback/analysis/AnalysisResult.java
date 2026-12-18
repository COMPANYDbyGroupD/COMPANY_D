package com.companyd.studentfeedback.analysis;

import java.util.List;

/**
 * Complete analysis of one session, the input to every report exporter.
 *
 * @param responseCount  number of responses
 * @param enrolment      enrolled students entered by the Administrator
 * @param responseRate   responses / enrolment as a percentage
 * @param overallScore   mean of all rating-question means
 * @param questions      statistics per question, in display order
 * @param sections       score per section
 * @param strengths      top three rating questions by mean
 * @param improvements   bottom three rating questions by mean
 * @param commentSummary comment analysis
 */
public record AnalysisResult(
        int responseCount,
        int enrolment,
        double responseRate,
        double overallScore,
        List<QuestionStatistics> questions,
        List<SectionScore> sections,
        List<QuestionStatistics> strengths,
        List<QuestionStatistics> improvements,
        CommentSummary commentSummary) {

    /** Makes defensive copies. */
    public AnalysisResult {
        questions = List.copyOf(questions);
        sections = List.copyOf(sections);
        strengths = List.copyOf(strengths);
        improvements = List.copyOf(improvements);
    }
}
