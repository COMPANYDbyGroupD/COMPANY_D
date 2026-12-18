package com.companyd.studentfeedback.model;

import com.companyd.studentfeedback.exception.InvalidStatusTransitionException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** A generated feedback report and its approval state. */
@Entity
@Table(name = "reports")
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "session_id")
    private FeedbackSession session;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportStatus status = ReportStatus.DRAFT;

    @Column(name = "file_path", length = 400)
    private String filePath;

    @Column(name = "response_count", nullable = false)
    private int responseCount;

    @Column(name = "overall_score")
    private Double overallScore;

    @Column(name = "generated_date", nullable = false)
    private LocalDate generatedDate;

    @Column(name = "decided_by", length = 120)
    private String decidedBy;

    @Column(name = "decision_date")
    private LocalDate decisionDate;

    @Column(name = "dean_comment", length = 1000)
    private String deanComment;

    /** Required by JPA. */
    protected Report() {
    }

    /**
     * Creates a draft report.
     *
     * @param session session analysed
     */
    public Report(FeedbackSession session) {
        this.session = session;
        this.generatedDate = LocalDate.now();
    }

    /**
     * Moves the report to a new state, enforcing the workflow (FR16).
     *
     * @param target requested state
     * @throws InvalidStatusTransitionException if the move is not allowed
     */
    public void changeStatus(ReportStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidStatusTransitionException(status, target);
        }
        this.status = target;
    }

    /**
     * Records the Dean's approval.
     *
     * @param deanName name printed on the cover page
     */
    public void approve(String deanName) {
        changeStatus(ReportStatus.APPROVED);
        this.decidedBy = deanName;
        this.decisionDate = LocalDate.now();
        this.deanComment = null;
    }

    /**
     * Records a rejection with a mandatory comment (FR17, FR18).
     *
     * @param deanName name of the Dean
     * @param comment  reason for rejection
     */
    public void reject(String deanName, String comment) {
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("A comment is required when rejecting a report");
        }
        changeStatus(ReportStatus.REJECTED);
        this.decidedBy = deanName;
        this.decisionDate = LocalDate.now();
        this.deanComment = comment.trim();
    }

    /**
     * Stores the result of a (re)generation.
     *
     * @param path      file location
     * @param responses number of responses analysed
     * @param overall   overall score, may be null
     */
    public void recordGeneration(String path, int responses, Double overall) {
        this.filePath = path;
        this.responseCount = responses;
        this.overallScore = overall;
        this.generatedDate = LocalDate.now();
    }

    public Long getId() {
        return id;
    }

    public FeedbackSession getSession() {
        return session;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public String getFilePath() {
        return filePath;
    }

    public int getResponseCount() {
        return responseCount;
    }

    public Double getOverallScore() {
        return overallScore;
    }

    public LocalDate getGeneratedDate() {
        return generatedDate;
    }

    public String getDecidedBy() {
        return decidedBy;
    }

    public LocalDate getDecisionDate() {
        return decisionDate;
    }

    public String getDeanComment() {
        return deanComment;
    }
}
