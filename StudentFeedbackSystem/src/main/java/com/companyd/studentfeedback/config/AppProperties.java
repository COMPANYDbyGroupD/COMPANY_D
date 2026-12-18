package com.companyd.studentfeedback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Application settings read from {@code application.properties} (prefix {@code app}).
 *
 * <p>Keeps the report folder, the minimum-response threshold and the email retry
 * policy out of the code, as required by the configurability NFR.</p>
 *
 * @param reportDir      folder where generated reports are stored
 * @param minResponses   minimum responses before a report may be produced (FR15)
 * @param mailFrom       sender address for outgoing emails
 * @param mailMaxAttempts number of send attempts before a delivery is marked FAILED (FR21)
 * @param mailRetryDelayMs pause between send attempts in milliseconds
 * @param adminEmail     address that receives administrator alerts
 * @param baseUrl        public URL used to build session links and QR codes
 * @param facultyName    faculty name printed on reports
 */
@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String reportDir,
        Integer minResponses,
        String mailFrom,
        Integer mailMaxAttempts,
        Long mailRetryDelayMs,
        String adminEmail,
        String baseUrl,
        String facultyName) {

    /** Applies defaults for any setting left out of the configuration file. */
    public AppProperties {
        reportDir = reportDir == null ? "reports" : reportDir;
        minResponses = minResponses == null ? 5 : minResponses;
        mailFrom = mailFrom == null ? "feedback@eng.sliit.lk" : mailFrom;
        mailMaxAttempts = mailMaxAttempts == null ? 3 : mailMaxAttempts;
        mailRetryDelayMs = mailRetryDelayMs == null ? 2000L : mailRetryDelayMs;
        adminEmail = adminEmail == null ? "admin@eng.sliit.lk" : adminEmail;
        baseUrl = baseUrl == null ? "http://localhost:8080" : baseUrl;
        facultyName = facultyName == null ? "SLIIT Faculty of Engineering" : facultyName;
    }
}
