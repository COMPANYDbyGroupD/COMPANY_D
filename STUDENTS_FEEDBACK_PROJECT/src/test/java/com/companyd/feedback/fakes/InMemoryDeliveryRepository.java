package com.companyd.feedback.fakes;

import com.companyd.feedback.model.EmailDelivery;
import com.companyd.feedback.repository.DeliveryRepository;
import java.util.ArrayList;

/** Test version of DeliveryRepository. synchronized because the email thread also uses it. */
public class InMemoryDeliveryRepository implements DeliveryRepository {

    private final ArrayList<EmailDelivery> deliveries = new ArrayList<EmailDelivery>();
    private long nextId = 1;

    @Override
    public synchronized void save(EmailDelivery delivery) {
        if (delivery.getId() == 0) {
            delivery.setId(nextId++);
            deliveries.add(delivery);
        }
    }

    @Override
    public synchronized ArrayList<EmailDelivery> findAll() {
        return new ArrayList<EmailDelivery>(deliveries);
    }
}
