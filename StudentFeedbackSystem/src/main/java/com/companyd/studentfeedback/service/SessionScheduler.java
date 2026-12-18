package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.model.SessionStatus;
import com.companyd.studentfeedback.repository.SessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Closes sessions whose close date has passed and starts report generation
 * ("when the feedback window closes"). Runs every hour by default.
 */
@Component
public class SessionScheduler {

    private static final Logger LOG = LoggerFactory.getLogger(SessionScheduler.class);

    private final SessionRepository sessions;
    private final ReportService reports;
    private final Clock clock;

    /**
     * Creates the scheduler.
     *
     * @param sessions session repository
     * @param reports  report service
     * @param clock    clock for "today"
     */
    public SessionScheduler(SessionRepository sessions, ReportService reports, Clock clock) {
        this.sessions = sessions;
        this.reports = reports;
        this.clock = clock;
    }

    /**
     * Closes every expired session. Errors on one session do not stop the others.
     *
     * @return number of sessions closed
     */
    @Scheduled(cron = "${app.close-cron:0 0 * * * *}")
    public int closeExpiredSessions() {
        List<FeedbackSession> expired = sessions.findByStatusAndCloseDateBefore(SessionStatus.SCHEDULED,
                LocalDate.now(clock));
        int closed = 0;
        for (FeedbackSession s : expired) {
            try {
                reports.closeAndReport(s.getId(), "SYSTEM");
                closed++;
            } catch (RuntimeException e) {
                LOG.error("Could not close session {}", s.getId(), e);
            }
        }
        return closed;
    }
}
