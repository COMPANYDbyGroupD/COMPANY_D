package com.companyd.studentfeedback.config;

import com.companyd.studentfeedback.model.Administrator;
import com.companyd.studentfeedback.model.Dean;
import com.companyd.studentfeedback.model.MultipleChoiceQuestion;
import com.companyd.studentfeedback.model.Question;
import com.companyd.studentfeedback.model.RatingQuestion;
import com.companyd.studentfeedback.model.TextQuestion;
import com.companyd.studentfeedback.repository.QuestionRepository;
import com.companyd.studentfeedback.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * On a brand-new database, creates the default test accounts and the Faculty's
 * standard question set. Does nothing if any user already exists. Passwords come
 * from configuration and must be changed for real use.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository users;
    private final QuestionRepository questions;
    private final PasswordEncoder encoder;
    private final boolean enabled;
    private final String adminPassword;
    private final String deanPassword;

    /**
     * Creates the initializer.
     *
     * @param users         user repository
     * @param questions     question repository
     * @param encoder       BCrypt encoder
     * @param enabled       app.seed.enabled
     * @param adminPassword app.seed.admin-password
     * @param deanPassword  app.seed.dean-password
     */
    public DataInitializer(UserRepository users, QuestionRepository questions, PasswordEncoder encoder,
                           @Value("${app.seed.enabled:true}") boolean enabled,
                           @Value("${app.seed.admin-password:Admin@2026}") String adminPassword,
                           @Value("${app.seed.dean-password:Dean@2026}") String deanPassword) {
        this.users = users;
        this.questions = questions;
        this.encoder = encoder;
        this.enabled = enabled;
        this.adminPassword = adminPassword;
        this.deanPassword = deanPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled || users.count() > 0) {
            return;
        }
        Administrator admin = new Administrator("admin", "Faculty Administrator", "admin@eng.sliit.lk");
        admin.setPasswordHash(encoder.encode(adminPassword));
        Dean dean = new Dean("dean", "Prof. Dean of Engineering", "dean@eng.sliit.lk");
        dean.setPasswordHash(encoder.encode(deanPassword));
        users.saveAll(List.of(admin, dean));
        if (questions.count() == 0) {
            questions.saveAll(standardQuestions());
        }
        LOG.warn("Default accounts created (admin, dean). Change these passwords before real use.");
    }

    /**
     * The Faculty's standard question set (SRS section 7).
     *
     * @return 16 questions in five sections
     */
    public static List<Question> standardQuestions() {
        String a = "A. Teaching";
        String b = "B. Materials";
        String c = "C. Assessment";
        String d = "D. Support";
        String e = "E. Overall";
        return List.of(
            new RatingQuestion("The lecturer explained concepts clearly", a, true, 1),
            new RatingQuestion("The lecturer was well prepared for each session", a, true, 2),
            new RatingQuestion("The lecturer encouraged questions and participation", a, true, 3),
            new RatingQuestion("Overall, how satisfied are you with the teaching quality?", a, true, 4),
            new RatingQuestion("Lecture notes and slides were helpful", b, true, 5),
            new MultipleChoiceQuestion("Materials were uploaded to courseweb on time", b, true, 6,
                    List.of("Always", "Mostly", "Sometimes", "Rarely")),
            new RatingQuestion("Lab and tutorial sessions supported my learning", b, true, 7),
            new RatingQuestion("Assessment criteria were made clear in advance", c, true, 8),
            new RatingQuestion("Feedback on assessments was timely and useful", c, true, 9),
            new MultipleChoiceQuestion("The workload was appropriate for the credits", c, true, 10,
                    List.of("Too light", "About right", "Too heavy")),
            new RatingQuestion("The lecturer was available for help outside class", d, true, 11),
            new MultipleChoiceQuestion("Did you use the lecturer's consultation hours?", d, false, 12,
                    List.of("Yes", "No")),
            new RatingQuestion("Overall rating of this module", e, true, 13),
            new TextQuestion("What did you like most about this module?", e, false, 14),
            new TextQuestion("What should be improved?", e, false, 15),
            new TextQuestion("Any other comments", e, false, 16));
    }
}
