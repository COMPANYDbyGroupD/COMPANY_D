package com.companyd.studentfeedback.report;

import com.companyd.studentfeedback.analysis.AnalysisResult;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.Report;

import java.time.LocalDate;

/**
 * Everything a report generator needs, gathered in one immutable value.
 *
 * @param facultyName  faculty printed on the cover
 * @param moduleCode   module code
 * @param moduleName   module title
 * @param level        module level
 * @param semester     semester label
 * @param licName      lecturer in charge
 * @param reportDate   generation date
 * @param status       report status text
 * @param deanName     approving Dean, or null
 * @param decisionDate approval date, or null
 * @param minResponses anonymity threshold used
 * @param analysis     the analysis to print
 */
public record ReportContext(
        String facultyName,
        String moduleCode,
        String moduleName,
        int level,
        String semester,
        String licName,
        LocalDate reportDate,
        String status,
        String deanName,
        LocalDate decisionDate,
        int minResponses,
        AnalysisResult analysis) {

    /**
     * Builds a context from a session and its report.
     *
     * @param faculty      faculty name
     * @param session      session analysed
     * @param report       report record (status, approval)
     * @param minResponses anonymity threshold
     * @param analysis     analysis result
     * @return the context
     */
    public static ReportContext of(String faculty, FeedbackSession session, Report report, int minResponses,
                                   AnalysisResult analysis) {
        return new ReportContext(faculty, session.getModule().getCode(), session.getModule().getName(),
                session.getModule().getLevel(), session.getSemester().getName(),
                session.getLecturer().getFullName(), LocalDate.now(), report.getStatus().name(),
                report.getDecidedBy(), report.getDecisionDate(), minResponses, analysis);
    }
}
