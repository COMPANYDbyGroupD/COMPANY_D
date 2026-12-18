package com.companyd.studentfeedback;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point of the Anonymous Student Feedback System (EC2493, Company-D).
 *
 * <p>Starts the embedded web server, the REST API, the static front ends and the
 * scheduler that closes expired feedback sessions.</p>
 */
@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class StudentFeedbackApplication {

    /**
     * Starts the application.
     *
     * @param args command-line arguments passed to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(StudentFeedbackApplication.class, args);
    }
}
