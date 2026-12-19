package com.companyd.feedback.repository;

import com.companyd.feedback.model.EmailDelivery;
import java.util.ArrayList;

/**
 * Stores email delivery records.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface DeliveryRepository {

    /** Inserts when the id is 0, otherwise updates. */
    void save(EmailDelivery delivery);

    /** Newest first. */
    ArrayList<EmailDelivery> findAll();
}
