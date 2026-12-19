package com.companyd.feedback.config;

import com.companyd.feedback.analysis.AnalysisService;
import com.companyd.feedback.analysis.CommentAnalyzer;
import com.companyd.feedback.notification.NotificationService;
import com.companyd.feedback.notification.SmtpNotificationService;
import com.companyd.feedback.report.ChartMaker;
import com.companyd.feedback.report.HtmlReportGenerator;
import com.companyd.feedback.report.PdfReportGenerator;
import com.companyd.feedback.report.ReportGenerator;
import com.companyd.feedback.repository.Database;
import com.companyd.feedback.repository.JdbcAccessCodeRepository;
import com.companyd.feedback.repository.JdbcAlertRepository;
import com.companyd.feedback.repository.JdbcAuditRepository;
import com.companyd.feedback.repository.JdbcDeliveryRepository;
import com.companyd.feedback.repository.JdbcModuleRepository;
import com.companyd.feedback.repository.JdbcQuestionRepository;
import com.companyd.feedback.repository.JdbcReportRepository;
import com.companyd.feedback.repository.JdbcResponseRepository;
import com.companyd.feedback.repository.JdbcSemesterRepository;
import com.companyd.feedback.repository.JdbcSessionRepository;
import com.companyd.feedback.repository.JdbcUserRepository;
import com.companyd.feedback.repository.ReportRepository;
import com.companyd.feedback.repository.ResponseRepository;
import com.companyd.feedback.repository.SessionRepository;
import com.companyd.feedback.repository.UserRepository;
import com.companyd.feedback.service.AccessCodeService;
import com.companyd.feedback.service.AlertService;
import com.companyd.feedback.service.ApprovalService;
import com.companyd.feedback.service.AuditService;
import com.companyd.feedback.service.DataSeeder;
import com.companyd.feedback.service.EmailDeliveryService;
import com.companyd.feedback.service.FeedbackService;
import com.companyd.feedback.service.ModuleService;
import com.companyd.feedback.service.QuestionService;
import com.companyd.feedback.service.ReportService;
import com.companyd.feedback.service.SessionService;
import java.io.File;
import java.time.Clock;
import java.time.ZoneId;
import java.util.ArrayList;

/**
 * Creates every object of the program once and connects them (we pass each object the
 * others it needs through its constructor). The web servlets get their services from here.
 * Branch: feature/d1-architecture (Amarasinghe)
 */
public class AppContext {

    private final AppConfig config;
    private final Database database;
    private final UserRepository users;
    private final AuditService audit;
    private final AlertService alerts;
    private final QuestionService questions;
    private final ModuleService modules;
    private final AccessCodeService accessCodes;
    private final FeedbackService feedback;
    private final ReportService reports;
    private final SessionService sessions;
    private final ApprovalService approvals;
    private final EmailDeliveryService email;
    private final ResponseRepository responseRepository;
    private final SessionRepository sessionRepository;

    public AppContext(AppConfig config) {
        this.config = config;
        Clock clock = Clock.system(ZoneId.of("Asia/Colombo"));

        database = new Database(config.get("db.url", "jdbc:h2:./data/feedback;MODE=MySQL"),
                config.get("db.username", "sa"), config.get("db.password", ""));
        database.createTables();

        users = new JdbcUserRepository(database);
        JdbcQuestionRepository questionRepository = new JdbcQuestionRepository(database);
        sessionRepository = new JdbcSessionRepository(database);
        responseRepository = new JdbcResponseRepository(database);
        ReportRepository reportRepository = new JdbcReportRepository(database);

        new DataSeeder(database, users, questionRepository).seedIfEmpty(
                config.getBoolean("db.load-sample-data", false),
                config.get("admin.initial-password", "Admin@2026"),
                config.get("dean.initial-password", "Dean@2026"));

        audit = new AuditService(new JdbcAuditRepository(database));
        alerts = new AlertService(new JdbcAlertRepository(database));
        questions = new QuestionService(questionRepository, audit);
        modules = new ModuleService(new JdbcModuleRepository(database), new JdbcSemesterRepository(database),
                users, audit);
        accessCodes = new AccessCodeService(new JdbcAccessCodeRepository(database));
        feedback = new FeedbackService(sessionRepository, responseRepository, questions, accessCodes, clock);

        AnalysisService analysis = new AnalysisService(config.getInt("app.min-responses", 5), new CommentAnalyzer());
        ChartMaker charts = new ChartMaker();
        ArrayList<ReportGenerator> generators = new ArrayList<ReportGenerator>();
        generators.add(new PdfReportGenerator(charts));
        generators.add(new HtmlReportGenerator(charts));
        reports = new ReportService(sessionRepository, responseRepository, reportRepository, modules, questions,
                analysis, generators, new File(config.get("app.report-dir", "reports")), audit, alerts, clock);

        sessions = new SessionService(sessionRepository, responseRepository, modules, questions, reports, audit,
                clock, config.get("app.base-url", "http://localhost:8080"));

        NotificationService mail = new SmtpNotificationService(config.get("mail.host", "localhost"),
                config.getInt("mail.port", 1025), config.get("mail.username", ""), config.get("mail.password", ""),
                config.getBoolean("mail.auth", false), config.getBoolean("mail.starttls", false),
                config.get("mail.from", "feedback@eng.sliit.lk"));
        email = new EmailDeliveryService(mail, new JdbcDeliveryRepository(database), alerts, audit,
                config.getInt("mail.max-attempts", 3), config.getInt("mail.retry-delay-seconds", 5) * 1000L);
        approvals = new ApprovalService(reportRepository, sessionRepository, reports, modules, email, audit,
                alerts, clock);
    }

    public AppConfig getConfig() {
        return config;
    }

    public UserRepository getUsers() {
        return users;
    }

    public AuditService getAudit() {
        return audit;
    }

    public AlertService getAlerts() {
        return alerts;
    }

    public QuestionService getQuestions() {
        return questions;
    }

    public ModuleService getModules() {
        return modules;
    }

    public AccessCodeService getAccessCodes() {
        return accessCodes;
    }

    public FeedbackService getFeedback() {
        return feedback;
    }

    public ReportService getReports() {
        return reports;
    }

    public SessionService getSessions() {
        return sessions;
    }

    public ApprovalService getApprovals() {
        return approvals;
    }

    public EmailDeliveryService getEmail() {
        return email;
    }

    public ResponseRepository getResponseRepository() {
        return responseRepository;
    }

    public SessionRepository getSessionRepository() {
        return sessionRepository;
    }
}
