package com.companyd.studentfeedback.controller;

import com.companyd.studentfeedback.dto.Dtos.AlertDto;
import com.companyd.studentfeedback.dto.Dtos.AuditDto;
import com.companyd.studentfeedback.dto.Dtos.DeliveryDto;
import com.companyd.studentfeedback.dto.Dtos.ReportDto;
import com.companyd.studentfeedback.model.DeliveryStatus;
import com.companyd.studentfeedback.model.ReportStatus;
import com.companyd.studentfeedback.model.SessionStatus;
import com.companyd.studentfeedback.service.AlertService;
import com.companyd.studentfeedback.service.ApprovalService;
import com.companyd.studentfeedback.service.AuditLogService;
import com.companyd.studentfeedback.service.EmailDeliveryService;
import com.companyd.studentfeedback.service.ModuleService;
import com.companyd.studentfeedback.service.ReportService;
import com.companyd.studentfeedback.service.SessionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Administrator reports API: generate, resubmit, email status, audit log, alerts, dashboard (FR11-FR22). */
@RestController
@RequestMapping("/api/admin")
public class AdminReportController {

    private final ReportService reports;
    private final ApprovalService approvals;
    private final EmailDeliveryService email;
    private final AuditLogService audit;
    private final AlertService alerts;
    private final SessionService sessions;
    private final ModuleService modules;

    /**
     * Creates the controller.
     *
     * @param reports   report service
     * @param approvals approval service
     * @param email     email delivery service
     * @param audit     audit log
     * @param alerts    alerts
     * @param sessions  session service
     * @param modules   module service
     */
    public AdminReportController(ReportService reports, ApprovalService approvals, EmailDeliveryService email,
                                 AuditLogService audit, AlertService alerts, SessionService sessions,
                                 ModuleService modules) {
        this.reports = reports;
        this.approvals = approvals;
        this.email = email;
        this.audit = audit;
        this.alerts = alerts;
        this.sessions = sessions;
        this.modules = modules;
    }

    /**
     * Lists reports.
     *
     * @return reports
     */
    @GetMapping("/reports")
    public List<ReportDto> reports() {
        return reports.all().stream().map(ReportDto::from).toList();
    }

    /**
     * Generates the report of a closed session.
     *
     * @param sessionId session ID
     * @param p         current user
     * @return report
     */
    @PostMapping("/reports/generate/{sessionId}")
    public ReportDto generate(@PathVariable Long sessionId, Principal p) {
        return ReportDto.from(reports.generateForSession(sessionId, p.getName()));
    }

    /**
     * Regenerates and resubmits a rejected report.
     *
     * @param id report ID
     * @param p  current user
     * @return report
     */
    @PostMapping("/reports/{id}/resubmit")
    public ReportDto resubmit(@PathVariable Long id, Principal p) {
        return ReportDto.from(approvals.resubmit(id, p.getName()));
    }

    /**
     * Retries the email of an approved report.
     *
     * @param id report ID
     * @param p  current user
     * @return delivery record
     */
    @PostMapping("/reports/{id}/email")
    public DeliveryDto resend(@PathVariable Long id, Principal p) {
        return DeliveryDto.from(email.deliver(id, p.getName()));
    }

    /**
     * Email delivery records.
     *
     * @return deliveries
     */
    @GetMapping("/deliveries")
    public List<DeliveryDto> deliveries() {
        return email.all().stream().map(DeliveryDto::from).toList();
    }

    /**
     * Latest audit entries.
     *
     * @return entries
     */
    @GetMapping("/audit")
    public List<AuditDto> audit() {
        return audit.latest().stream().map(AuditDto::from).toList();
    }

    /**
     * Open alerts.
     *
     * @return alerts
     */
    @GetMapping("/alerts")
    public List<AlertDto> alerts() {
        return alerts.open().stream().map(AlertDto::from).toList();
    }

    /**
     * Acknowledges an alert.
     *
     * @param id alert ID
     */
    @PostMapping("/alerts/{id}/ack")
    public void acknowledge(@PathVariable Long id) {
        alerts.acknowledge(id);
    }

    /**
     * Headline numbers for the dashboard.
     *
     * @return counts
     */
    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        var all = sessions.all();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("modules", modules.all().size());
        m.put("sessionsOpen", all.stream().filter(s -> s.getStatus() == SessionStatus.SCHEDULED).count());
        m.put("sessionsClosed", all.stream().filter(s -> s.getStatus() == SessionStatus.CLOSED).count());
        m.put("responses", all.stream().mapToLong(s -> sessions.responseCount(s.getId())).sum());
        m.put("pendingReports", reports.byStatus(ReportStatus.PENDING_APPROVAL).size());
        m.put("approvedReports", reports.byStatus(ReportStatus.APPROVED).size());
        m.put("failedEmails", email.all().stream().filter(d -> d.getStatus() == DeliveryStatus.FAILED).count());
        m.put("alerts", alerts.open().size());
        return m;
    }
}
