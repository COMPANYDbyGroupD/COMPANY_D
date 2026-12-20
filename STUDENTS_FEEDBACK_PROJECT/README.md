
# Anonymous Student Feedback System

**EC2493 – Object Oriented Programming**  
**Company D – Groups D1 and D2**

## Project Overview

The Anonymous Student Feedback System allows students to provide anonymous feedback about their academic modules.

The system collects feedback, analyses student responses, generates PDF reports, and allows the Dean to approve reports before sending them to the Lecturer in Charge.

## Main Features

- Anonymous student feedback submission
- Student access code and QR code generation
- Feedback session management
- Question management
- Statistical analysis of student responses
- Student comment analysis
- PDF report generation
- Report approval by the Dean
- Email notifications
- Role-based staff access
- Database management

## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Backend development |
| HTML | Web page structure |
| CSS | User interface styling |
| JavaScript | Frontend functionality |
| Apache Tomcat | Web server |
| Jakarta Servlets | Request and response handling |
| JDBC | Database connectivity |
| H2 | Default database |
| MySQL | Optional database |
| Maven | Project build and dependency management |
| JUnit | Software testing |
| Apache NetBeans | Development environment |
| Git and GitHub | Version control and collaboration |

## System Requirements

- Java JDK 17 or newer
- Apache NetBeans IDE
- Apache Maven
- Git
- Web browser
- Internet connection for downloading dependencies

## Installation and Setup

### 1. Clone the Repository

Open Git Bash and enter:

```bash
git clone https://github.com/COMPANYDbyGroupD/COMPANY_D.git
```

### 2. Open the Project

1. Open Apache NetBeans.
2. Select File > Open Project.
3. Open the STUDENTS_FEEDBACK_PROJECT folder containing pom.xml.
4. Wait for Maven to download the required dependencies.

### 3. Build and Run

1. Right-click the project.
2. Select Clean and Build.
3. Select Run.

Main class:

```text
com.companyd.feedback.Main
```

### 4. Access the System

Open a web browser and enter:

```text
http://localhost:8080
```

If the application is configured to use port 8081, enter:

```text
http://localhost:8081
```

## Running with Maven

The application can also be started using:

```bash
mvn compile exec:java
```

To build the executable JAR file:

```bash
mvn clean package
```

To run the JAR file:

```bash
java -jar target/studentfeedback-1.0.0.jar
```

## User Roles

### Administrator

- Manage modules and feedback sessions.
- Manage feedback questions.
- Generate student access codes and QR codes.
- Monitor feedback submissions.
- Generate feedback reports.

### Student

- Access the feedback form using an access code.
- Answer feedback questions.
- Submit anonymous feedback.

### Dean

- View generated feedback reports.
- Review feedback analysis.
- Approve reports.

### Lecturer in Charge

- View approved feedback reports.
- Review student feedback and analysis.
- Receive reports through email.

## Demo Login Details

| User Role | Username | Demo Password |
|---|---|---|
| Administrator | admin | Admin@2026 |
| Dean | dean | Dean@2026 |
| Lecturer in Charge | lic.perera | Lic@2026 |

These accounts are provided for local demonstration and testing only.

Students can access the feedback form using a generated access code without creating an account.

## Database

The system uses H2 as the default database. Therefore, a separate database server is not required to run the application.

MySQL can also be used by configuring the database connection settings.

Do not upload real passwords, personal information, or local database files to GitHub.

## Source Code Organisation

| Package | Responsibility |
|---|---|
| config | Application configuration |
| model | System entities and data models |
| repository | Database operations |
| service | Business logic |
| web | Web requests and responses |
| security | Authentication and access control |
| analysis | Statistical and comment analysis |
| report | Report and chart generation |
| notification | Email notifications |
| exception | Exception handling |
| static | HTML, CSS and JavaScript files |
| src/test | Software testing |

## OOP Concepts Used

| OOP Concept | Implementation |
|---|---|
| Classes and Objects | Users, questions, modules and feedback sessions |
| Encapsulation | Private fields, getters and setters |
| Inheritance | User and Question class hierarchies |
| Abstraction | Abstract classes and interfaces |
| Polymorphism | Question validation and report generation |
| Method Overriding | User roles and question behaviour |
| Interfaces | Repositories, analysis and report generators |
| Constructor Overloading | FeedbackResponse class |
| Constructor Chaining | this() and super() |
| Static Members | Statistics and utility methods |
| Final Keyword | Constants and fixed methods |
| Exception Handling | Custom exceptions and try-catch blocks |
| Multithreading | Email delivery and feedback session management |
| Synchronization | Access code redemption and audit logging |
| Collections | ArrayList, HashMap and HashSet |
| Enumerations | User roles, question types and report status |
| Packages | Organisation of related classes |

## Group Responsibilities

### Group D1

- Application architecture
- Domain models
- Database connectivity
- Student feedback interface
- Student feedback controller
- Anonymous access code management
- Feedback submission and validation

### Group D2

- Administrator functions
- Statistical analysis
- Student comment analysis
- PDF report generation
- Chart generation
- Report approval workflow
- Email notifications
- Staff authentication
- Software testing

## Testing

The application includes JUnit tests for testing system components.

To run the tests:

```bash
mvn test
```

To generate the coverage report:

```bash
mvn verify
```

The JaCoCo coverage report can be found at:

```text
target/site/jacoco/index.html
```

## Student Anonymity

The system is designed to protect student anonymity through single-use access codes.

Access codes are stored as hashed values, and feedback responses are stored separately from the access codes. Reports are generated without directly identifying individual students.

The default minimum number of responses required for report generation is five.

## Version Control

Git and GitHub are used to manage source code and group collaboration.

The main branch contains the integrated version of the project. Feature branches are used for individual development tasks.

## AI Declaration

AI assistance was used during project development. Further details are provided in the AI declaration section of the group report.

## Project Information

- Module: EC2493 – Object Oriented Programming
- Company: Company D
- Groups: D1 and D2
- Academic Year: 2026
- Project: Anonymous Student Feedback System
- Total Group Members: 20

## Contributors

Developed by the members of Company D as part of the Object Oriented Programming group project.
