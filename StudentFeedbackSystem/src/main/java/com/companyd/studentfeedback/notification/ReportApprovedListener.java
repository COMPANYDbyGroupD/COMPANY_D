package com.companyd.studentfeedback.notification;

import com.companyd.studentfeedback.service.EmailDeliveryService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Observer: emails the report once the approval transaction has committed
 * (FR20). If the approval rolls back, no email is sent.
 */
@Component
public class ReportApprovedListener {

    private final EmailDeliveryService delivery;

    /**
     * Creates the listener.
     *
     * @param delivery email delivery service
     */
    public ReportApprovedListener(EmailDeliveryService delivery) {
        this.delivery = delivery;
    }

    /**
     * Reacts to an approval.
     *
     * @param event the approval event
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onApproved(ReportApprovedEvent event) {
        delivery.deliver(event.reportId(), "SYSTEM");
    }
}
