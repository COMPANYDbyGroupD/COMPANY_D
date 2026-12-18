package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.analysis.AnalysisResult;
import com.companyd.studentfeedback.analysis.AnalysisService;
import com.companyd.studentfeedback.config.AppProperties;
import com.companyd.studentfeedback.exception.DuplicateResourceException;
import com.companyd.studentfeedback.exception.InsufficientResponsesException;
import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.exception.ValidationException;
import com.companyd.studentfeedback.model.FeedbackResponse;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.Report;
import com.companyd.studentfeedback.model.ReportStatus;
import com.companyd.studentfeedback.model.SessionStatus;
import com.companyd.studentfeedback.report.HtmlReportGenerator;
import com.companyd.studentfeedback.report.PdfReportGenerator;
import com.companyd.studentfeedback.report.ReportContext;
import com.companyd.studentfeedback.report.ReportFileNamer;
import com.companyd.studentfeedback.repository.ReportRepository;
import com.companyd.studentfeedback.repository.ResponseRepository;
import com.companyd.studentfeedback.repository.SessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Closes sessions and produces reports (FR11 to FR16).
 *
 * <p>Enforces the minimum-response threshold, runs the analysis, writes the PDF
 * and HTML files with identifiable names, and moves the report
 * DRAFT -> PENDING_APPROVAL, auditing each step.</p>
 */
@Service
public class ReportService {

    private static final Logger LOG = LoggerFactory.getLogger(ReportService.class);

    private final SessionRepository sessions;
    private final ResponseRepository responses;
    private final ReportRepository reports;
    private final AnalysisService analysis;
    private final PdfReportGenerator pdf;
    private final HtmlReportGenerator html;
    private final AuditLogService audit;
    private final AlertService alerts;
    private final AppProperties props;

    /**
     * Creates the service.
     *
     * @param sessions  session repository
     * @param responses response repository
     * @param reports   report repository
     * @param analysis  analysis engine
     * @param pdf       PDF generator
     * @param html      HTML generator
     * @param audit     audit log
     * @param alerts    administrator alerts
     * @param props     settings (threshold, report folder)
     */
    public ReportService(SessionRepository sessions, ResponseRepository responses, ReportRepository reports,
                         AnalysisService analysis, PdfReportGenerator pdf, HtmlReportGenerator html,
                         AuditLogService audit, AlertService alerts, AppProperties props) {
        this.sessions = sessions;
        this.responses = responses;
        this.reports = reports;
        this.analysis = analysis;
        this.pdf = pdf;
        this.html = html;
        this.audit = audit;
        this.alerts = alerts;
        this.props = props;
    }

    /**
     * Closes a session and tries to produce its report. Too few responses is not
     * an error here: the Administrator is alerted and no report is returned.
     *
     * @param sessionId session ID
     * @param actor     staff username or SYSTEM
     * @return the report, or empty if below the threshold
     */
    @Transactional(noRollbackFor = InsufficientResponsesException.class)
    public Optional<Report> closeAndReport(Long sessionId, String actor) {
        FeedbackSession session = session(sessionId);
        if (session.getStatus() != SessionStatus.CLOSED) {
            session.close();
            audit.record("SESSION", sessionId, "STATUS_CHANGED", "SCHEDULED", "CLOSED", actor, null);
        }
        try {
            return Optional.of(generateForSession(sessionId, actor));
        } catch (InsufficientResponsesException e) {
            return Optional.empty();
        }
    }

    /**
     * Generates (or regenerates after rejection) the report of a closed session
     * and submits it for approval.
     *
     * @param sessionId session ID
     * @param actor     staff username or SYSTEM
     * @return the report, now PENDING_APPROVAL
     * @throws InsufficientResponsesException if below the threshold (Administrator alerted)
     */
    @Transactional(noRollbackFor = InsufficientResponsesException.class)
    public Report generateForSession(Long sessionId, String actor) {
        FeedbackSession session = session(sessionId);
        if (session.getStatus() != SessionStatus.CLOSED) {
            throw new ValidationException("Close the session before generating its report.");
        }
        long count = responses.countBySessionId(sessionId);
        if (count < props.minResponses()) {
            alerts.raise("LOW_RESPONSES", session.getModule().getCode() + " (" + session.getSemester().getName()
                    + ", " + session.getLecturer().getFullName() + "): only " + count + " responses, minimum is "
                    + props.minResponses() + ". No report was produced.");
            audit.record("SESSION", sessionId, "REPORT_BLOCKED", null, null, actor,
                    "Below minimum responses (" + count + "/" + props.minResponses() + ")");
            throw new InsufficientResponsesException(count, props.minResponses());
        }

        Report report = reports.findBySessionId(sessionId).orElse(null);
        if (report == null) {
            report = reports.save(new Report(session));
            audit.record("REPORT", report.getId(), "STATUS_CHANGED", null, "DRAFT", actor, "Created");
        } else if (report.getStatus() == ReportStatus.REJECTED) {
            report.changeStatus(ReportStatus.DRAFT);
            audit.record("REPORT", report.getId(), "STATUS_CHANGED", "REJECTED", "DRAFT", actor, "Regenerated");
        } else if (report.getStatus() != ReportStatus.DRAFT) {
            throw new DuplicateResourceException("A report for this session is already " + report.getStatus() + ".");
        }

        renderFiles(report);
        report.changeStatus(ReportStatus.PENDING_APPROVAL);
        audit.record("REPORT", report.getId(), "STATUS_CHANGED", "DRAFT", "PENDING_APPROVAL", actor,
                "Submitted for Dean approval");
        return report;
    }

    /**
     * Runs the analysis and (re)writes the PDF and HTML files for a report.
     * Called again after approval so the cover page shows the Dean and date.
     *
     * @param report the report
     * @return the PDF path
     */
    @Transactional
    public Path renderFiles(Report report) {
        FeedbackSession session = report.getSession();
        List<FeedbackResponse> list = responses.findBySessionId(session.getId());
        AnalysisResult result = analysis.analyse(session, list);
        ReportContext ctx = ReportContext.of(props.facultyName(), session, report, props.minResponses(), result);
        Path base = Path.of(props.reportDir()).resolve(ReportFileNamer.baseName(session));
        try {
            Path pdfFile = pdf.generate(ctx, base);
            html.generate(ctx, base);
            report.recordGeneration(pdfFile.toString(), result.responseCount(), result.overallScore());
            LOG.info("Report files written: {}", pdfFile);
            return pdfFile;
        } catch (IOException e) {
            throw new UncheckedIOException("Report could not be written", e);
        }
    }

    /**
     * Finds a report.
     *
     * @param id report ID
     * @return report
     */
    @Transactional(readOnly = true)
    public Report get(Long id) {
        return reports.findById(id).orElseThrow(() -> new ResourceNotFoundException("Report", id));
    }

    /**
     * All reports, newest first.
     *
     * @return reports
     */
    @Transactional(readOnly = true)
    public List<Report> all() {
        return reports.findAllByOrderByIdDesc();
    }

    /**
     * Reports in one state.
     *
     * @param status state
     * @return reports, newest first
     */
    @Transactional(readOnly = true)
    public List<Report> byStatus(ReportStatus status) {
        return reports.findByStatusOrderByIdDesc(status);
    }

    /**
     * Approved reports of one lecturer (LIC portal, FR23).
     *
     * @param lecturerId lecturer ID
     * @return reports
     */
    @Transactional(readOnly = true)
    public List<Report> approvedFor(Long lecturerId) {
        return reports.findBySessionLecturerIdAndStatusOrderByIdDesc(lecturerId, ReportStatus.APPROVED);
    }

    /**
     * The report of a session, if any.
     *
     * @param sessionId session ID
     * @return report
     */
    @Transactional(readOnly = true)
    public Optional<Report> forSession(Long sessionId) {
        return reports.findBySessionId(sessionId);
    }

    private FeedbackSession session(Long id) {
        return sessions.findById(id).orElseThrow(() -> new ResourceNotFoundException("Session", id));
    }
}
