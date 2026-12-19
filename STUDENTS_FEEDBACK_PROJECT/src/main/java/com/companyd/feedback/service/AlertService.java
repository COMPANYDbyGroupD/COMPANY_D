package com.companyd.feedback.service;

import com.companyd.feedback.model.AdminAlert;
import com.companyd.feedback.repository.AlertRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.logging.Logger;

/**
 * Warnings for the Administrator dashboard, for example too few responses (FR15)
 * or a failed email (FR21).
 * Branch: feature/d2-email-notification (Tharana)
 */
public class AlertService {

    private static final Logger LOG = Logger.getLogger(AlertService.class.getName());

    private final AlertRepository repository;

    public AlertService(AlertRepository repository) {
        this.repository = repository;
    }

    public synchronized void raise(String category, String message) {
        LOG.warning(category + ": " + message);
        repository.add(new AdminAlert(category, message, LocalDateTime.now()));
    }

    public ArrayList<AdminAlert> open() {
        return repository.findOpen();
    }

    public void acknowledge(long id) {
        repository.acknowledge(id);
    }
}
