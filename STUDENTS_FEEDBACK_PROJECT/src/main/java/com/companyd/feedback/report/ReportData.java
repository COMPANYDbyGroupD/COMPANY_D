package com.companyd.feedback.report;

import com.companyd.feedback.analysis.AnalysisResult;
import com.companyd.feedback.analysis.QuestionResult;
import com.companyd.feedback.model.QuestionType;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Everything a ReportGenerator needs to write one report.
 * Branch: feature/d2-pdf-report (Nethumina)
 */
public class ReportData {

    private final String moduleCode;
    private final String moduleName;
    private final String semesterName;
    private final String lecturerName;
    private final long sessionId;
    private final String status;
    private final String approvedBy;
    private final LocalDate approvedDate;
    private final LocalDate reportDate;
    private final int minResponses;
    private final AnalysisResult analysis;

    public ReportData(String moduleCode, String moduleName, String semesterName, String lecturerName, long sessionId,
                      String status, String approvedBy, LocalDate approvedDate, LocalDate reportDate,
                      int minResponses, AnalysisResult analysis) {
        this.moduleCode = moduleCode;
        this.moduleName = moduleName;
        this.semesterName = semesterName;
        this.lecturerName = lecturerName;
        this.sessionId = sessionId;
        this.status = status;
        this.approvedBy = approvedBy;
        this.approvedDate = approvedDate;
        this.reportDate = reportDate;
        this.minResponses = minResponses;
        this.analysis = analysis;
    }

    /** The three rating questions with the highest averages (report section 4). */
    public ArrayList<QuestionResult> getStrengths() {
        ArrayList<QuestionResult> ratings = ratingQuestions();
        ratings.sort((a, b) -> Double.compare(b.getMean(), a.getMean()));
        return firstThree(ratings);
    }

    /** The three rating questions with the lowest averages (report section 4). */
    public ArrayList<QuestionResult> getImprovements() {
        ArrayList<QuestionResult> ratings = ratingQuestions();
        ratings.sort((a, b) -> Double.compare(a.getMean(), b.getMean()));
        return firstThree(ratings);
    }

    private ArrayList<QuestionResult> ratingQuestions() {
        ArrayList<QuestionResult> list = new ArrayList<QuestionResult>();
        for (QuestionResult q : analysis.getQuestions()) {
            if (q.getType() == QuestionType.RATING && q.getAnswered() > 0) {
                list.add(q);
            }
        }
        return list;
    }

    private ArrayList<QuestionResult> firstThree(ArrayList<QuestionResult> list) {
        ArrayList<QuestionResult> top = new ArrayList<QuestionResult>();
        for (int i = 0; i < list.size() && i < 3; i++) {
            top.add(list.get(i));
        }
        return top;
    }

    public String getModuleCode() {
        return moduleCode;
    }

    public String getModuleName() {
        return moduleName;
    }

    public String getSemesterName() {
        return semesterName;
    }

    public String getLecturerName() {
        return lecturerName;
    }

    public long getSessionId() {
        return sessionId;
    }

    public String getStatus() {
        return status;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public LocalDate getApprovedDate() {
        return approvedDate;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public int getMinResponses() {
        return minResponses;
    }

    public AnalysisResult getAnalysis() {
        return analysis;
    }
}
