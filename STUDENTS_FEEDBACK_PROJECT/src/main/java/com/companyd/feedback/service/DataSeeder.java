package com.companyd.feedback.service;

import com.companyd.feedback.model.Administrator;
import com.companyd.feedback.model.Dean;
import com.companyd.feedback.model.QuestionType;
import com.companyd.feedback.model.User;
import com.companyd.feedback.repository.Database;
import com.companyd.feedback.repository.QuestionRepository;
import com.companyd.feedback.repository.UserRepository;
import com.companyd.feedback.security.PasswordHasher;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.logging.Logger;

/**
 * Fills an empty database on the first run: either the sample data (demo) or just
 * the admin and dean accounts plus the 16 standard questions.
 * Branch: feature/d2-admin-question-management (Dilshan)
 */
public class DataSeeder {

    private static final Logger LOG = Logger.getLogger(DataSeeder.class.getName());

    private final Database database;
    private final UserRepository users;
    private final QuestionRepository questions;

    public DataSeeder(Database database, UserRepository users, QuestionRepository questions) {
        this.database = database;
        this.users = users;
        this.questions = questions;
    }

    public void seedIfEmpty(boolean loadSampleData, String adminPassword, String deanPassword) {
        if (!database.isEmpty()) {
            return;
        }
        if (loadSampleData) {
            database.runScript("/db/sample-data.sql");
            LOG.info("Sample data loaded (admin/Admin@2026, dean/Dean@2026, lic.perera/Lic@2026).");
            return;
        }
        User admin = new Administrator("admin", "Faculty Administrator", "admin@eng.sliit.lk");
        admin.setPasswordHash(PasswordHasher.hash(adminPassword));
        users.save(admin);
        User dean = new Dean("dean", "Dean of Engineering", "dean@eng.sliit.lk");
        dean.setPasswordHash(PasswordHasher.hash(deanPassword));
        users.save(dean);
        addStandardQuestions();
        LOG.info("First run: created the admin and dean accounts and 16 standard questions.");
    }

    private void addStandardQuestions() {
        String a = "A. Teaching";
        String b = "B. Materials";
        String c = "C. Assessment";
        String d = "D. Support";
        String e = "E. Overall";
        rating(1, "The lecturer explained concepts clearly", a);
        rating(2, "The lecturer was well prepared for each session", a);
        rating(3, "The lecturer encouraged questions and participation", a);
        rating(4, "Overall, how satisfied are you with the teaching quality?", a);
        rating(5, "Lecture notes and slides were helpful", b);
        choice(6, "Materials were uploaded to courseweb on time", b, true, "Always", "Mostly", "Sometimes", "Rarely");
        rating(7, "Lab and tutorial sessions supported my learning", b);
        rating(8, "Assessment criteria were made clear in advance", c);
        rating(9, "Feedback on assessments was timely and useful", c);
        choice(10, "The workload was appropriate for the credits", c, true, "Too light", "About right", "Too heavy");
        rating(11, "The lecturer was available for help outside class", d);
        choice(12, "Did you use the lecturer's consultation hours?", d, false, "Yes", "No");
        rating(13, "Overall rating of this module", e);
        text(14, "What did you like most about this module?", e);
        text(15, "What should be improved?", e);
        text(16, "Any other comments", e);
    }

    private void rating(int order, String prompt, String section) {
        questions.save(QuestionFactory.create(QuestionType.RATING, prompt, section, true, order, null));
    }

    private void choice(int order, String prompt, String section, boolean mandatory, String... options) {
        questions.save(QuestionFactory.create(QuestionType.MULTIPLE_CHOICE, prompt, section, mandatory, order,
                new ArrayList<String>(Arrays.asList(options))));
    }

    private void text(int order, String prompt, String section) {
        questions.save(QuestionFactory.create(QuestionType.TEXT, prompt, section, false, order, null));
    }
}
