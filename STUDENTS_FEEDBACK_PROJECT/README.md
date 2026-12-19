# Anonymous Student Feedback System (EC2493, Company-D)

Students give anonymous feedback on a module from their phone. The system analyses the answers,
makes a PDF report, the Dean approves it, and the report is emailed to the Lecturer in Charge.

The Java code uses the OOP techniques from our lectures: classes and objects, encapsulation,
inheritance, abstract classes, interfaces, polymorphism, `static` and `final`, packages, arrays,
enums, exceptions, threads and `synchronized`. The only annotation in the main code is `@Override`.
Libraries are used only where the brief allows them (web server, database driver, email, PDF, charts).

## Run it (NetBeans)

1. Install **JDK 17 or newer** (JDK 21 or 26 is fine).
2. **File > Open Project** and choose this folder (the one with `pom.xml`). Wait for the libraries to download.
3. Right-click the project, then **Run**. The main class is `com.companyd.feedback.Main`.
4. When the Output window says `Student Feedback System is running`, open <http://localhost:8080>.

Without NetBeans: `mvn compile exec:java`. To make one runnable file: `mvn clean package`, then
`java -jar target/studentfeedback-1.0.0.jar`.

### Demo logins (sample data)

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `Admin@2026` |
| Dean | `dean` | `Dean@2026` |
| Lecturer in Charge | `lic.perera` | `Lic@2026` |

Students do not log in. Open the student link from **Admin > Sessions > Codes and QR** and use a code
from `docs/demo-access-codes.txt`. Delete the `data` folder to start again with fresh sample data.

### Use MySQL instead of the demo database

Edit `src/main/resources/config.properties`: comment the H2 lines and use the MySQL lines, or give
the settings when starting. In NetBeans: **Project Properties > Run > VM Options**:

```
-DDB_URL=jdbc:mysql://localhost:3306/student_feedback?createDatabaseIfNotExist=true&serverTimezone=Asia/Colombo -DDB_USERNAME=root -DDB_PASSWORD=
```

The program creates the tables itself. `database/schema-mysql.sql` shows them, and
`database/sample-data.sql` loads 30 sample responses. Never commit real passwords.

### Tests

Right-click the project, then **Test** (or `mvn test`). The coverage report is made by `mvn verify` in
`target/site/jacoco/index.html`. The tests use in-memory repositories and a fake mailer, so they do not
need MySQL or a mail server.

## How the code is organised

| Package | What it does | Branch (owner) |
|---|---|---|
| `Main`, `config`, `web/WebServer` | Starts the program, reads `config.properties`, creates every object, starts Tomcat | feature/d1-architecture (Amarasinghe) |
| `model` | Domain classes: `User` > `Administrator`/`Dean`/`LecturerInCharge`, `Question` > `RatingQuestion`/`MultipleChoiceQuestion`/`TextQuestion`, `FeedbackSession`, `Report`... | feature/d1-domain-model (Galabada) |
| `repository` | 11 repository interfaces and their JDBC classes, `Database`, `db/schema.sql` | feature/d1-persistence (Edirisinghe) |
| `exception`, `web/BaseServlet`, `web/FeedbackServlet`, `web/Json*` | Our own exceptions, the student API | feature/d1-student-controller (Senarathna) |
| `service/AccessCodeService` | Single-use hashed access codes | feature/d1-anonymity (Jayathissa) |
| `service/FeedbackService` | Checks and saves a submission | feature/d1-submission (Geethanjalee) |
| `analysis` (statistics) | Mean, median, mode, SD, strategies per question type | feature/d2-statistical-analysis (Rathnayake) |
| `analysis/CommentAnalyzer` | Positive/negative/neutral tagging, keywords | feature/d2-text-analysis (Umanga) |
| `report` (PDF, HTML) | Report writers | feature/d2-pdf-report (Nethumina) |
| `report/ChartMaker`, `ReportFileNamer`, `service/ReportService` | Charts and report files | feature/d2-charts-storage (Pathirana) |
| `notification`, `EmailDeliveryService`, `AlertService`, `AuditService` | Email with retries in a thread, alerts, audit log | feature/d2-email-notification (Tharana) |
| `QuestionService`, `QuestionFactory`, `DataSeeder` | Question management and first-run data | feature/d2-admin-question-management (Dilshan) |
| `ApprovalService`, Dean/Lecturer/report-file servlets | Approval workflow | feature/d2-approval-workflow (Nayanananda) |
| `SessionService`, `SessionCloser`, `ModuleService`, Admin servlets | Administrator features | feature/d2-admin-management (Sithum) |
| `security/PasswordHasher`, `StaffServlet`, login/logout | Hashed passwords, role checks | feature/d2-staff-security (Bandara) |
| `static/*.html`, `css`, `js`, `StaticFileServlet` | Web pages | feature/d1-student-ui (Gehara) |
| `src/test` | 65 JUnit tests | feature/d2-quality-assurance (Munasinghe) |

## Where each lecture technique is used

| Technique (lecture example) | Where in our code |
|---|---|
| Inheritance (`InheritanceExample`) | `User` > `Administrator`, `Dean`, `LecturerInCharge`; `Question` > 3 types; `BaseServlet` > `StaffServlet` > `DeanServlet`... |
| Abstract class | `User`, `Question`, `FeedbackException`, `BaseServlet`, `StaffServlet` |
| Method overriding, `@Override` (`MethodOverriding`) | `getRole()`, `checkAnswer()`, `handleGet()`, `requiredRole()`, `run()` |
| Polymorphism and upcasting (`PolymorphismExample`, `Upcasting`) | `question.validate(answer)` for any question type; `for (ReportGenerator g : generators) g.write(...)` |
| Interfaces (`InterfaceCollision`) | `AnalysisStrategy`, `ReportGenerator`, `NotificationService`, the 11 repositories |
| `final` (`FinalKeyword`, `FinalArguments`) | `Question.validate()` is final; `CourseModule.code`, `AuditEntry` fields; `final` utility classes |
| `static` (`StaticModifier`) | `Statistics.mean()`, `PasswordHasher.hash()`, `QuestionFactory.create()`, `AccessCodeService.hash()` |
| Constructor overloading and chaining (`ConstructorOverloading`, `ConstructorChaining`) | `FeedbackResponse` has two constructors, one calls `this(...)`; subclasses call `super(...)` |
| `this` (`ThisUsage`) | Every constructor and setter |
| Private fields with checked setters (`PublicPrivateDifference`) | `User.setEmail()`, `CourseModule.setLevel()`, `Semester` |
| Packages and access (`PackageAccess01`) | `model`, `service`, `repository`, `web`...; `protected` methods in `Question` and `BaseServlet` |
| Arrays (`ArrayExample`) | `Statistics` works on `int[]`; `distribution` is `int[6]` |
| Enums | `Role`, `QuestionType`, `ReportStatus` (with `canMoveTo`), `Sentiment` |
| Threads with `Runnable` (`ImplementRunnable`) | `EmailSender implements Runnable`, started by `EmailDeliveryService` |
| Extending `Thread` (`ExtendThreadClass`) | `SessionCloser extends Thread` closes old sessions every minute |
| `join()` (`ThreadControlDemo`) | `EmailDeliveryService` waits for the email thread when "Resend email" is pressed |
| `synchronized` (`SynchronizedProgram`) | `AccessCodeService.redeem()` stops two students using one code at once; `AuditService.log()` |
| Anonymous inner class | Mail `Authenticator` in `SmtpNotificationService` |
| Lambdas (`->`) | Sorting in `CommentAnalyzer` and `ReportData` |
| Exceptions | 14 of our own exception classes, `try`/`catch` in every servlet (`BaseServlet`) |
| Collections | `ArrayList`, `HashMap`, `LinkedHashMap`, `HashSet` |

## Anonymity (brief section 8)

* Access codes are random, printed once and stored only as SHA-256 hashes.
* Using a code only sets `used = TRUE`. The response is saved in another table with a random UUID and
  the date only. There is no column that links a code to a response.
* No IP address, browser, student number or time is stored. Comments are shuffled in reports.
* No report is made with fewer than `app.min-responses` (default 5) responses.

## AI use

Parts of this code were written with help from an AI assistant. Every member has read and can explain
the files on their own branch (see the AI declaration in the group report).
