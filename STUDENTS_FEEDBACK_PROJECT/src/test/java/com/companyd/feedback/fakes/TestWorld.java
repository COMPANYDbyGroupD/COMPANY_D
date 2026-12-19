package com.companyd.feedback.fakes;

import com.companyd.feedback.analysis.AnalysisService;
import com.companyd.feedback.analysis.CommentAnalyzer;
import com.companyd.feedback.model.Answer;
import com.companyd.feedback.model.Dean;
import com.companyd.feedback.model.FeedbackSession;
import com.companyd.feedback.model.QuestionType;
import com.companyd.feedback.model.User;
import com.companyd.feedback.report.ReportGenerator;
import com.companyd.feedback.service.AccessCodeService;
import com.companyd.feedback.service.AlertService;
import com.companyd.feedback.service.ApprovalService;
import com.companyd.feedback.service.AuditService;
import com.companyd.feedback.service.EmailDeliveryService;
import com.companyd.feedback.service.FeedbackService;
import com.companyd.feedback.service.ModuleService;
import com.companyd.feedback.service.QuestionService;
import com.companyd.feedback.service.ReportService;
import com.companyd.feedback.service.SessionService;
import java.io.File;
import java.nio.file.Files;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * Builds the whole program with in-memory repositories, a fake mailer and a fixed date
 * (10 December 2026), plus one module, lecturer, semester, 5 questions and an open session.
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class TestWorld {

    public final Clock clock = Clock.fixed(Instant.parse("2026-12-10T04:00:00Z"), ZoneId.of("Asia/Colombo"));
    public final InMemoryUserRepository users = new InMemoryUserRepository();
    public final InMemoryQuestionRepository questionRepo = new InMemoryQuestionRepository();
    public final InMemorySessionRepository sessionRepo = new InMemorySessionRepository();
    public final InMemoryAccessCodeRepository codeRepo = new InMemoryAccessCodeRepository();
    public final InMemoryResponseRepository responseRepo = new InMemoryResponseRepository();
    public final InMemoryReportRepository reportRepo = new InMemoryReportRepository();
    public final InMemoryDeliveryRepository deliveryRepo = new InMemoryDeliveryRepository();
    public final InMemoryAuditRepository auditRepo = new InMemoryAuditRepository();
    public final InMemoryAlertRepository alertRepo = new InMemoryAlertRepository();
    public final FakeMailer mailer = new FakeMailer();
    public final FakeReportGenerator generator = new FakeReportGenerator();

    public final AuditService audit = new AuditService(auditRepo);
    public final AlertService alerts = new AlertService(alertRepo);
    public final QuestionService questions = new QuestionService(questionRepo, audit);
    public final ModuleService modules = new ModuleService(new InMemoryModuleRepository(),
            new InMemorySemesterRepository(), users, audit);
    public final AccessCodeService codes = new AccessCodeService(codeRepo);
    public final FeedbackService feedback;
    public final ReportService reports;
    public final SessionService sessions;
    public final EmailDeliveryService email;
    public final ApprovalService approvals;

    public final User dean = new Dean("dean", "Prof. Test Dean", "dean@test.lk");
    public long lecturerId;
    public long semesterId;
    public FeedbackSession session;
    public long rating1;
    public long rating2;
    public long rating3;
    public long choice;
    public long text;

    public TestWorld() throws Exception {
        File folder = Files.createTempDirectory("reports").toFile();
        ArrayList<ReportGenerator> generators = new ArrayList<ReportGenerator>();
        generators.add(generator);
        feedback = new FeedbackService(sessionRepo, responseRepo, questions, codes, clock);
        reports = new ReportService(sessionRepo, responseRepo, reportRepo, modules, questions,
                new AnalysisService(5, new CommentAnalyzer()), generators, folder, audit, alerts, clock);
        sessions = new SessionService(sessionRepo, responseRepo, modules, questions, reports, audit, clock,
                "http://test");
        email = new EmailDeliveryService(mailer, deliveryRepo, alerts, audit, 3, 0);
        approvals = new ApprovalService(reportRepo, sessionRepo, reports, modules, email, audit, alerts, clock);

        users.save(dean);
        modules.addModule("EC2493", "Object Oriented Programming", 2, "test");
        semesterId = modules.addSemester("2026 S2", LocalDate.of(2026, 7, 1), LocalDate.of(2026, 12, 31), "test")
                .getId();
        lecturerId = modules.addLecturer("lic.perera", "Dr. Nimal Perera", "nimal@test.lk", "ECE", "Lic12345",
                "test").getId();
        rating1 = questions.add(QuestionType.RATING, "Explained clearly", "A. Teaching", true, 1, null, "t").getId();
        rating2 = questions.add(QuestionType.RATING, "Well prepared", "A. Teaching", true, 2, null, "t").getId();
        rating3 = questions.add(QuestionType.RATING, "Notes were helpful", "B. Materials", true, 3, null, "t")
                .getId();
        choice = questions.add(QuestionType.MULTIPLE_CHOICE, "Workload", "C. Assessment", true, 4,
                new ArrayList<String>(Arrays.asList("Too light", "About right", "Too heavy")), "t").getId();
        text = questions.add(QuestionType.TEXT, "Comments", "E. Overall", false, 5, null, "t").getId();
        session = sessions.create("EC2493", lecturerId, semesterId, LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 20), 40, new ArrayList<Long>(), "admin");
    }

    /** A full set of valid answers. */
    public HashMap<Long, Answer> answers(int r1, int r2, int r3, String option, String comment) {
        HashMap<Long, Answer> map = new HashMap<Long, Answer>();
        map.put(rating1, new Answer(rating1, r1, null, null));
        map.put(rating2, new Answer(rating2, r2, null, null));
        map.put(rating3, new Answer(rating3, r3, null, null));
        map.put(choice, new Answer(choice, null, option, null));
        if (comment != null) {
            map.put(text, new Answer(text, null, null, comment));
        }
        return map;
    }

    /** Makes codes and submits n valid responses. */
    public void submitResponses(int n) throws Exception {
        ArrayList<String> list = codes.generate(session.getId(), n);
        for (int i = 0; i < n; i++) {
            int r = 1 + (i % 5);
            feedback.submit(session.getPublicToken(), list.get(i),
                    answers(r, 5, 4, "About right", i % 2 == 0 ? "Clear and helpful lectures" : "Too rushed"));
        }
    }
}
