package com.companyd.feedback.service;

import com.companyd.feedback.analysis.AnalysisResult;
import com.companyd.feedback.analysis.AnalysisService;
import com.companyd.feedback.exception.DuplicateRecordException;
import com.companyd.feedback.exception.FeedbackException;
import com.companyd.feedback.exception.InsufficientResponsesException;
import com.companyd.feedback.exception.NotFoundException;
import com.companyd.feedback.exception.ValidationException;
import com.companyd.feedback.model.CourseModule;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.LecturerInCharge;
import com.companyd.feedback.model.Report;
import com.companyd.feedback.model.ReportStatus;
import com.companyd.feedback.model.Semester;
import com.companyd.feedback.model.SessionStatus;
import com.companyd.feedback.report.ReportData;
import com.companyd.feedback.report.ReportFileNamer;
import com.companyd.feedback.report.ReportGenerator;
import com.companyd.feedback.repository.ReportRepository;
import com.companyd.feedback.repository.ResponseRepository;
import com.companyd.feedback.repository.SessionRepository;
import java.io.File;
import java.io.IOException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Makes reports (FR11-FR15) and stores the files in the report folder.
 * Every ReportGenerator in the list writes one file, so PDF and HTML are made the same way.
 * Branch: feature/d2-charts-storage (Pathirana)
 */
public class ReportService {

    private final SessionRepository sessions;
    private final ResponseRepository responses;
    private final ReportRepository reports;
    private final ModuleService modules;
    private final QuestionService questions;
    private final AnalysisService analysis;
    private final ArrayList<ReportGenerator> generators;
    private final File reportFolder;
    private final AuditService audit;
    private final AlertService alerts;
    private final Clock clock;

    public ReportService(SessionRepository sessions, ResponseRepository responses, ReportRepository reports,
                         ModuleService modules, QuestionService questions, AnalysisService analysis,
                         ArrayList<ReportGenerator> generators, File reportFolder, AuditService audit,
                         AlertService alerts, Clock clock) {
        this.sessions = sessions;
        this.responses = responses;
        this.reports = reports;
        this.modules = modules;
        this.questions = questions;
        this.analysis = analysis;
        this.generators = new ArrayList<ReportGenerator>(generators);
        this.reportFolder = reportFolder;
        this.audit = audit;
        this.alerts = alerts;
        this.clock = clock;
    }

    public ArrayList<Report> all() {
        return reports.findAll();
    }

    public Report find(long id) throws NotFoundException {
        Report r = reports.findById(id);
        if (r == null) {
            throw new NotFoundException("Report " + id + " was not found.");
        }
        return r;
    }

    public Report findForSession(long sessionId) {
        return reports.findBySession(sessionId);
    }

    /**
     * Makes the report of a closed session and sends it to the Dean (status PENDING_APPROVAL).
     * @throws InsufficientResponsesException with too few responses; the Administrator gets an alert (FR15)
     */
    public Report generateForSession(long sessionId, String actor) throws FeedbackException {
        FeedbackSession session = session(sessionId);
        if (session.getStatus() != SessionStatus.CLOSED) {
            throw new ValidationException("Close the session before making its report.");
        }
        if (reports.findBySession(sessionId) != null) {
            throw new DuplicateRecordException("This session already has a report.");
        }
        Report report = new Report(sessionId);
        try {
            writeFiles(report);
        } catch (InsufficientResponsesException e) {
            alerts.raise("TOO_FEW_RESPONSES", session.getModuleCode() + " (session " + sessionId + "): "
                    + e.getMessage() + " No report was made, to protect anonymity.");
            audit.log(actor, "SESSION", String.valueOf(sessionId), "REPORT_REFUSED", null, null, e.getMessage());
            throw e;
        }
        reports.save(report);
        audit.log(actor, "REPORT", String.valueOf(report.getId()), "CREATED", null, "DRAFT", null);
        report.moveTo(ReportStatus.PENDING_APPROVAL);
        reports.save(report);
        audit.log(actor, "REPORT", String.valueOf(report.getId()), "STATUS_CHANGED", "DRAFT", "PENDING_APPROVAL",
                "Sent to the Dean for approval");
        return report;
    }

    /** A rejected report is made again with the latest data and goes back to the Dean (FR18). */
    public Report resubmit(long reportId, String actor) throws FeedbackException {
        Report report = find(reportId);
        report.moveTo(ReportStatus.DRAFT); // only works from REJECTED
        audit.log(actor, "REPORT", String.valueOf(reportId), "STATUS_CHANGED", "REJECTED", "DRAFT", null);
        report.setDecidedBy(null);
        report.setDecisionDate(null);
        writeFiles(report);
        report.moveTo(ReportStatus.PENDING_APPROVAL);
        reports.save(report);
        audit.log(actor, "REPORT", String.valueOf(reportId), "STATUS_CHANGED", "DRAFT", "PENDING_APPROVAL",
                "Regenerated and resubmitted");
        return report;
    }

    /**
     * Analyses the responses again and writes the PDF and HTML files. Also used after
     * approval so the cover page shows the Dean's name and date.
     */
    public void writeFiles(Report report) throws FeedbackException {
        FeedbackSession session = session(report.getSessionId());
        CourseModule module = modules.module(session.getModuleCode());
        Semester semester = modules.semester(session.getSemesterId());
        LecturerInCharge lecturer = modules.lecturer(session.getLecturerId());

        AnalysisResult result = analysis.analyse(questions.forSession(session),
                responses.findBySession(session.getId()), session.getEnrolment());
        report.setResponseCount(result.getResponseCount());
        report.setOverallScore(result.getOverallScore());

        LocalDate approvedDate = report.getDecisionDate() == null ? null : report.getDecisionDate().toLocalDate();
        String approvedBy = report.getStatus() == ReportStatus.APPROVED ? report.getDecidedBy() : null;
        ReportData data = new ReportData(module.getCode(), module.getName(), semester.getName(),
                lecturer.getFullName(), session.getId(), report.getStatus().name(), approvedBy,
                approvedBy == null ? null : approvedDate, LocalDate.now(clock), analysis.getMinResponses(), result);

        if (!reportFolder.exists() && !reportFolder.mkdirs()) {
            throw new IllegalStateException("Cannot create the report folder " + reportFolder);
        }
        String baseName = ReportFileNamer.baseName(semester.getFileCode(), module.getCode(),
                lecturer.getSurname(), session.getId());
        for (ReportGenerator generator : generators) {
            File file = new File(reportFolder, baseName + "." + generator.getExtension());
            try {
                generator.write(data, file);
            } catch (IOException e) {
                throw new IllegalStateException("Could not write " + file.getName() + ": " + e.getMessage(), e);
            }
            if (generator.getExtension().equals("pdf")) {
                report.setPdfPath(file.getPath());
            } else if (generator.getExtension().equals("html")) {
                report.setHtmlPath(file.getPath());
            }
        }
    }

    private FeedbackSession session(long id) throws NotFoundException {
        FeedbackSession s = sessions.findById(id);
        if (s == null) {
            throw new NotFoundException("Session " + id + " was not found.");
        }
        return s;
    }
}
