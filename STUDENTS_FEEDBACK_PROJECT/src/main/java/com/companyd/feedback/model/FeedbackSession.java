package com.companyd.feedback.model;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * One feedback collection: module + lecturer + semester + dates (FR2, FR8).
 * Students reach it through a link that contains the random publicToken.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class FeedbackSession {

    private long id;
    private String publicToken;
    private String moduleCode;
    private long lecturerId;
    private long semesterId;
    private LocalDate openDate;
    private LocalDate closeDate;
    private int enrolment;
    private SessionStatus status = SessionStatus.SCHEDULED;
    private ArrayList<Long> questionIds = new ArrayList<Long>();

    public FeedbackSession(String moduleCode, long lecturerId, long semesterId,
                           LocalDate openDate, LocalDate closeDate, int enrolment) {
        if (openDate == null || closeDate == null || closeDate.isBefore(openDate)) {
            throw new IllegalArgumentException("The close date must be on or after the open date");
        }
        if (enrolment < 1) {
            throw new IllegalArgumentException("Enrolment must be at least 1");
        }
        this.moduleCode = moduleCode;
        this.lecturerId = lecturerId;
        this.semesterId = semesterId;
        this.openDate = openDate;
        this.closeDate = closeDate;
        this.enrolment = enrolment;
    }

    /** True when students can still submit on the given day. */
    public boolean isAcceptingOn(LocalDate today) {
        return status == SessionStatus.SCHEDULED
                && !today.isBefore(openDate)
                && !today.isAfter(closeDate);
    }

    public void close() {
        status = SessionStatus.CLOSED;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPublicToken() {
        return publicToken;
    }

    public void setPublicToken(String publicToken) {
        this.publicToken = publicToken;
    }

    public String getModuleCode() {
        return moduleCode;
    }

    public long getLecturerId() {
        return lecturerId;
    }

    public long getSemesterId() {
        return semesterId;
    }

    public LocalDate getOpenDate() {
        return openDate;
    }

    public LocalDate getCloseDate() {
        return closeDate;
    }

    public int getEnrolment() {
        return enrolment;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    /** Question ids in the order students see them. Returns a copy. */
    public ArrayList<Long> getQuestionIds() {
        return new ArrayList<Long>(questionIds);
    }

    public void setQuestionIds(ArrayList<Long> ids) {
        this.questionIds = new ArrayList<Long>(ids);
    }
}
