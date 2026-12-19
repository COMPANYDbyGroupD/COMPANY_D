package com.companyd.feedback.service;

import java.util.logging.Logger;

/**
 * Background thread that closes sessions when their close date has passed.
 * It extends Thread and checks once a minute.
 * Branch: feature/d2-admin-management (Sithum)
 */
public class SessionCloser extends Thread {

    private static final Logger LOG = Logger.getLogger(SessionCloser.class.getName());

    private final SessionService sessions;
    private final long intervalMillis;
    private volatile boolean running = true;

    public SessionCloser(SessionService sessions, long intervalMillis) {
        super("session-closer");
        this.sessions = sessions;
        this.intervalMillis = intervalMillis;
        setDaemon(true); // does not stop the program from exiting
    }

    @Override
    public void run() {
        while (running) {
            try {
                sessions.closeExpiredSessions();
            } catch (RuntimeException e) {
                LOG.warning("Session check failed: " + e.getMessage());
            }
            try {
                Thread.sleep(intervalMillis);
            } catch (InterruptedException e) {
                running = false;
            }
        }
    }

    public void stopRunning() {
        running = false;
        interrupt();
    }
}
