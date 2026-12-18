# Anonymous Student Feedback System

EC2493 Object Oriented Programming semester project, **Company-D**, SLIIT Faculty of Engineering.

Students scan a QR code, enter a single-use access code and give anonymous feedback on a module.
When the feedback window closes the system analyses the responses, generates a PDF report with
charts, sends it to the Dean for approval and, once approved, emails it to the Lecturer in Charge (LIC).

| Item | Choice |
| --- | --- |
| Language | Java 21 (works on Java 17+) |
| Build | Maven |
| Web layer | Spring Boot 3.5: REST API + static HTML/CSS/JavaScript |
| Database | MySQL 8 (default) or H2 file database (demo profile) via Spring Data JPA |
| PDF / charts | OpenPDF + JFreeChart |
| Email | Spring Mail (Jakarta Mail), Mailtrap sandbox or a local fake SMTP server |
| Security | Spring Security, role-based login, BCrypt salted password hashes |
| Tests | JUnit 5, Mockito, Spring Boot Test, JaCoCo coverage |

---

## 1. Quick start (demo, no MySQL needed)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

Open <http://localhost:8080>. The demo profile uses an H2 database file in `./data` and loads
`database/sample-data.sql` (30 anonymous EC2493 responses + 3 EC2410 responses).

To see emails, run a local fake SMTP server on port 1025 first, for example
[smtp4dev](https://github.com/rnwood/smtp4dev) or MailHog. Without one, email attempts fail,
are retried and the Administrator sees a **FAILED** delivery and an alert (this is the FR21 behaviour).

## 2. Running with MySQL (default profile)

1. Create the database and an application user in MySQL Workbench:

   ```sql
   CREATE DATABASE student_feedback;
   CREATE USER 'feedback_app'@'localhost' IDENTIFIED BY 'choose-a-password';
   GRANT ALL PRIVILEGES ON student_feedback.* TO 'feedback_app'@'localhost';
   ```

   Optionally run `database/schema-mysql.sql` to create the tables by hand (the application
   also creates them itself) and `database/sample-data.sql` to load the sample data.

2. Set environment variables (Windows Command Prompt shown; use `export` on macOS/Linux):

   ```bat
   set DB_PASSWORD=choose-a-password
   set MAIL_USERNAME=your-mailtrap-username
   set MAIL_PASSWORD=your-mailtrap-password
   ```

3. Build and run:

   ```bash
   mvn clean package
   java -jar target/studentfeedback-1.0.0.jar
   ```

   In **Apache NetBeans**: File → Open Project → select this folder → right-click the project →
   Properties → Run → add the environment variables above → Run.

## 3. Configuration

All settings are in `src/main/resources/application.properties`. Secrets are read from
environment variables and are **never committed**.

| Setting | Environment variable | Default | Purpose |
| --- | --- | --- | --- |
| `spring.datasource.url` | `DB_URL` | `jdbc:mysql://localhost:3306/student_feedback` | Database location |
| `spring.datasource.username` | `DB_USERNAME` | `feedback_app` | Database user |
| `spring.datasource.password` | `DB_PASSWORD` | (empty) | Database password |
| `spring.mail.host` / `port` | `MAIL_HOST` / `MAIL_PORT` | `sandbox.smtp.mailtrap.io` / `2525` | SMTP server |
| `spring.mail.username` / `password` | `MAIL_USERNAME` / `MAIL_PASSWORD` | (empty) | SMTP login |
| `app.min-responses` | | `5` | Minimum responses before a report is produced (FR15) |
| `app.mail-max-attempts` | | `3` | Email attempts before FAILED (FR21) |
| `app.mail-retry-delay-ms` | | `2000` | Pause between attempts |
| `app.report-dir` | `REPORT_DIR` | `reports` | Folder for generated PDF and HTML reports |
| `app.base-url` | `BASE_URL` | `http://localhost:8080` | Address used in student links and QR codes |
| `app.close-cron` | | every hour | When expired sessions are closed automatically |
| `app.seed.admin-password` | `ADMIN_PASSWORD` | `Admin@2026` | Default admin password (empty database only) |
| `app.seed.dean-password` | `DEAN_PASSWORD` | `Dean@2026` | Default dean password (empty database only) |

Report files are named `<semester>_<moduleCode>_<LIC surname>_S<sessionId>.pdf`,
for example `2026S2_EC2493_Perera_S1001.pdf`.

## 4. Default test accounts

These are **test accounts for generated sample data only**. Change them before any real use.

| Role | Username | Password | Lands on |
| --- | --- | --- | --- |
| Administrator | `admin` | `Admin@2026` | `/admin.html` |
| Dean | `dean` | `Dean@2026` | `/dean.html` |
| Lecturer in Charge (sample data) | `lic.perera` | `Lic@2026` | `/lecturer.html` |
| Lecturer in Charge (sample data) | `lic.silva` | `Lic@2026` | `/lecturer.html` |

Students do not log in. Unused sample access codes for session 1001 are in
`docs/demo-access-codes.txt`; the student link is shown in Admin → Feedback sessions →
Codes and QR.

## 5. Pages

| Page | Who | Purpose |
| --- | --- | --- |
| `/student.html?s=<token>` | Students | Anonymous feedback form (opened from the QR code) |
| `/confirmation.html` | Students | Confirmation after submitting |
| `/login.html` | Staff | Login for Administrator, Dean and LIC |
| `/admin.html` | Administrator | Modules, LICs, semesters, questions, sessions, codes/QR, reports, email status, audit log |
| `/dean.html` | Dean | Report list with checkboxes, approve, reject with comment |
| `/lecturer.html` | LIC | Own approved reports (read only) |

## 6. Tests and coverage

```bash
mvn verify
```

Runs 61 unit and integration tests, writes the JaCoCo report to
`target/site/jacoco/index.html`, and fails the build if line coverage of the `service` or
`analysis` package is below 60%. `SampleDataReportTest` also writes an approved sample report to
`target/sample-report/Sample_Report_EC2493.pdf`.

## 7. Sample data

`scripts/generate_sample_data.py` regenerates `database/sample-data.sql` (needs `pip install bcrypt`).
It creates 4 staff accounts, 3 modules, the 16 standard questions, session 1001 (EC2493, 45 codes,
30 anonymous responses) and session 1002 (EC2410, 3 responses, to show the minimum-response rule).
No real student data is used.

## 8. Project structure

```
src/main/java/com/companyd/studentfeedback/
  model/          domain classes (User, Question hierarchies, FeedbackSession, Report ...)
  repository/     Spring Data JPA interfaces (data access behind interfaces)
  service/        business logic: sessions, access codes, feedback, reports, approval, email
  analysis/       statistics, Strategy pattern per question type, comment analysis
  report/         Template Method report generators (PDF, HTML), JFreeChart charts
  notification/   NotificationService interface, SMTP implementation, approval event (Observer)
  controller/     REST controllers
  dto/            request/response records
  exception/      custom exceptions + global handler
  security/       Spring Security configuration
  config/         settings, clock, default data
src/main/resources/static/   HTML, css/, js/
database/        schema-mysql.sql, sample-data.sql
docs/            documents (PDF), sprint reports, demo codes
scripts/         sample data generator
```

## 9. Anonymity in one paragraph

Access codes are stored only as SHA-256 hashes, have no timestamp and are not referenced by any
response. Responses have random UUID keys, store the date only (no time), and share nothing with
the code table except the session ID. No IP address, user agent or HTTP session is recorded for
students, comments are listed in random order, and no report is produced below 5 responses.

## 10. AI use declaration

AI assistants were used as a learning and drafting aid during this project, as allowed by brief
section 13. Details are declared in the Group Project Report. Every member is responsible for
explaining the code they submitted.
