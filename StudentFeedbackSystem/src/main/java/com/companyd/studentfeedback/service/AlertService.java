package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.config.AppProperties;
import com.companyd.studentfeedback.exception.EmailDeliveryException;
import com.companyd.studentfeedback.exception.ResourceNotFoundException;
import com.companyd.studentfeedback.model.AdminAlert;
import com.companyd.studentfeedback.notification.NotificationService;
import com.companyd.studentfeedback.repository.AdminAlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Notifies the Administrator: stores an alert for the dashboard and tries to
 * email it (FR15, FR21). A failed alert email is only logged.
 */
@Service
public class AlertService {

    private static final Logger LOG = LoggerFactory.getLogger(AlertService.class);

    private final AdminAlertRepository repository;
    private final NotificationService notifications;
    private final AppProperties props;

    /**
     * Creates the service.
     *
     * @param repository    alert repository
     * @param notifications email sender
     * @param props         settings (admin address)
     */
    public AlertService(AdminAlertRepository repository, NotificationService notifications, AppProperties props) {
        this.repository = repository;
        this.notifications = notifications;
        this.props = props;
    }

    /**
     * Raises an alert.
     *
     * @param category short category
     * @param message  text for the administrator
     * @return the stored alert
     */
    @Transactional
    public AdminAlert raise(String category, String message) {
        AdminAlert alert = repository.save(new AdminAlert(category, message));
        try {
            notifications.send(props.adminEmail(), "[Feedback System] " + category.replace('_', ' '), message, null);
        } catch (EmailDeliveryException e) {
            LOG.warn("Administrator alert email failed: {}", e.getMessage());
        }
        return alert;
    }

    /**
     * Open alerts.
     *
     * @return unacknowledged alerts, newest first
     */
    @Transactional(readOnly = true)
    public List<AdminAlert> open() {
        return repository.findByAcknowledgedFalseOrderByIdDesc();
    }

    /**
     * Marks an alert as read.
     *
     * @param id alert ID
     */
    @Transactional
    public void acknowledge(Long id) {
        repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Alert", id)).acknowledge();
    }
}
