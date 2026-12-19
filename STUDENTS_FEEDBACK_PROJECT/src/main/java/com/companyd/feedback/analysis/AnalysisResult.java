package com.companyd.feedback.analysis;

import java.util.ArrayList;

/**
 * Everything the report needs from the analysis of one session.
 * Branch: feature/d2-statistical-analysis (Rathnayake)
 */
public class AnalysisResult {

    private final int responseCount;
    private final int enrolment;
    private final ArrayList<QuestionResult> questions;
    private final ArrayList<SectionScore> sections;
    private final double overallScore;
    private final CommentSummary commentSummary;

    public AnalysisResult(int responseCount, int enrolment, ArrayList<QuestionResult> questions,
                          ArrayList<SectionScore> sections, double overallScore, CommentSummary commentSummary) {
        this.responseCount = responseCount;
        this.enrolment = enrolment;
        this.questions = new ArrayList<QuestionResult>(questions);
        this.sections = new ArrayList<SectionScore>(sections);
        this.overallScore = overallScore;
        this.commentSummary = commentSummary;
    }

    public int getResponseCount() {
        return responseCount;
    }

    public int getEnrolment() {
        return enrolment;
    }

    /** Response rate as a percentage, for example 66.67. */
    public double getResponseRate() {
        if (enrolment == 0) {
            return 0;
        }
        return Statistics.round2(100.0 * responseCount / enrolment);
    }

    public ArrayList<QuestionResult> getQuestions() {
        return new ArrayList<QuestionResult>(questions);
    }

    public ArrayList<SectionScore> getSections() {
        return new ArrayList<SectionScore>(sections);
    }

    public double getOverallScore() {
        return overallScore;
    }

    public CommentSummary getCommentSummary() {
        return commentSummary;
    }
}
