package com.companyd.feedback.service;

import com.companyd.feedback.exception.FeedbackException;
import com.companyd.feedback.exception.ValidationException;
import com.companyd.feedback.model.CourseModule;
import com.companyd.feedback.model.EmailDelivery;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.LecturerInCharge;
import com.companyd.feedback.model.Report;
import com.companyd.feedback.model.ReportStatus;
import com.companyd.feedback.model.Semester;
import com.companyd.feedback.model.User;
import com.companyd.feedback.repository.ReportRepository;
import com.companyd.feedback.repository.SessionRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * The Dean's approval workflow (FR16-FR21).
 * The email is only started AFTER the report has been saved as APPROVED.
 * Branch: feature/d2-approval-workflow (Nayanananda)
 */
public class ApprovalService {

    private final ReportRepository reports;
    private final SessionRepository sessions;
    private final ReportService reportService;
    private final ModuleService modules;
    private final EmailDeliveryService email;
    private final AuditService audit;
    private final AlertService alerts;
    private final Clock clock;

    public ApprovalService(ReportRepository reports, SessionRepository sessions, ReportService reportService,
                           ModuleService modules, EmailDeliveryService email, AuditService audit,
                           AlertService alerts, Clock clock) {
        this.reports = reports;
        this.sessions = sessions;
        this.reportService = reportService;
        this.modules = modules;
        this.email = email;
        this.audit = audit;
        this.alerts = alerts;
        this.clock = clock;
    }

    /** Reports with the given status, or all reports when status is "ALL". */
    public ArrayList<Report> list(String status) {
        ArrayList<Report> list = new ArrayList<Report>();
        for (Report r : reports.findAll()) {
            if ("ALL".equals(status) || r.getStatus().name().equals(status)) {
                list.add(r);
            }
        }
        return list;
    }

    /** Approved reports of one lecturer, for the LIC portal (FR23). */
    public ArrayList<Report> approvedFor(long lecturerId) {
        ArrayList<Report> list = new ArrayList<Report>();
        for (Report r : reports.findAll()) {
            FeedbackSession s = sessions.findById(r.getSessionId());
            if (r.getStatus() == ReportStatus.APPROVED && s != null && s.getLecturerId() == lecturerId) {
                list.add(r);
            }
        }
        return list;
    }

    /** Approves the ticked reports and starts emailing each one. @return how many were approved */
    public int approve(ArrayList<Long> reportIds, User dean) throws FeedbackException {
        if (reportIds.isEmpty()) {
            throw new ValidationException("Tick at least one report.");
        }
        for (Long id : reportIds) {
            Report report = reportService.find(id);
            report.moveTo(ReportStatus.APPROVED); // only works from PENDING_APPROVAL
            report.setDecidedBy(dean.getFullName());
            report.setDecisionDate(LocalDateTime.now(clock));
            report.setDeanComment(null);
            reportService.writeFiles(report); // cover page now shows the approval
            reports.save(report);
            audit.log(dean.getUsername(), "REPORT", String.valueOf(id), "STATUS_CHANGED", "PENDING_APPROVAL",
                    "APPROVED", "Approved by " + dean.getFullName());
            startEmail(report, false);
        }
        return reportIds.size();
    }

    /** Rejects a report with a comment. It goes back to the Administrator (FR18). */
    public void reject(long reportId, String comment, User dean) throws FeedbackException {
        if (comment == null || comment.trim().isEmpty()) {
            throw new ValidationException("A comment is required when rejecting a report.");
        }
        Report report = reportService.find(reportId);
        report.moveTo(ReportStatus.REJECTED);
        report.setDecidedBy(dean.getFullName());
        report.setDecisionDate(LocalDateTime.now(clock));
        report.setDeanComment(comment.trim());
        reports.save(report);
        audit.log(dean.getUsername(), "REPORT", String.valueOf(reportId), "STATUS_CHANGED", "PENDING_APPROVAL",
                "REJECTED", comment.trim());
        alerts.raise("REPORT_REJECTED", "Report " + reportId + " was rejected by the Dean: " + comment.trim());
    }

    /** "Resend email" button: tries again now and waits for the result. */
    public EmailDelivery resend(long reportId, String actor) throws FeedbackException {
        Report report = reportService.find(reportId);
        audit.log(actor, "REPORT", String.valueOf(reportId), "EMAIL_RESEND", null, null, null);
        return startEmail(report, true);
    }

    private EmailDelivery startEmail(Report report, boolean wait) throws FeedbackException {
        FeedbackSession session = sessions.findById(report.getSessionId());
        LecturerInCharge lecturer = modules.lecturer(session.getLecturerId());
        CourseModule module = modules.module(session.getModuleCode());
        Semester semester = modules.semester(session.getSemesterId());
        return email.sendReport(report, lecturer.getEmail(), lecturer.getFullName(),
                module.getCode() + " " + module.getName(), semester.getName(), wait);
    }
}
