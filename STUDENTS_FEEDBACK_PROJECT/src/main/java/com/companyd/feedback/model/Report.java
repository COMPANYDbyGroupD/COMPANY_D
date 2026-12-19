package com.companyd.feedback.model;

import com.companyd.feedback.exception.InvalidStatusTransitionException;
import java.time.LocalDateTime;

/**
 * The feedback report for one session.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class Report {

    private long id;
    private final long sessionId;
    private ReportStatus status = ReportStatus.DRAFT;
    private int responseCount;
    private double overallScore;
    private String pdfPath;
    private String htmlPath;
    private LocalDateTime createdAt;
    private String decidedBy;
    private LocalDateTime decisionDate;
    private String deanComment;

    public Report(long sessionId) {
        this.sessionId = sessionId;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Moves the report to a new status, but only along the allowed arrows.
     * @throws InvalidStatusTransitionException when the move is not allowed
     */
    public void moveTo(ReportStatus next) throws InvalidStatusTransitionException {
        if (!status.canMoveTo(next)) {
            throw new InvalidStatusTransitionException(status, next);
        }
        status = next;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSessionId() {
        return sessionId;
    }

    public ReportStatus getStatus() {
        return status;
    }

    /** Only for loading from the database. Use moveTo() for real changes. */
    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public int getResponseCount() {
        return responseCount;
    }

    public void setResponseCount(int responseCount) {
        this.responseCount = responseCount;
    }

    public double getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(double overallScore) {
        this.overallScore = overallScore;
    }

    public String getPdfPath() {
        return pdfPath;
    }

    public void setPdfPath(String pdfPath) {
        this.pdfPath = pdfPath;
    }

    public String getHtmlPath() {
        return htmlPath;
    }

    public void setHtmlPath(String htmlPath) {
        this.htmlPath = htmlPath;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getDecidedBy() {
        return decidedBy;
    }

    public void setDecidedBy(String decidedBy) {
        this.decidedBy = decidedBy;
    }

    public LocalDateTime getDecisionDate() {
        return decisionDate;
    }

    public void setDecisionDate(LocalDateTime decisionDate) {
        this.decisionDate = decisionDate;
    }

    public String getDeanComment() {
        return deanComment;
    }

    public void setDeanComment(String deanComment) {
        this.deanComment = deanComment;
    }
}
