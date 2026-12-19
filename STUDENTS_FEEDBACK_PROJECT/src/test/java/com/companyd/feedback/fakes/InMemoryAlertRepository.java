package com.companyd.feedback.fakes;

import com.companyd.feedback.model.AdminAlert;
import com.companyd.feedback.repository.AlertRepository;
import java.util.ArrayList;

/** Test version of AlertRepository. */
public class InMemoryAlertRepository implements AlertRepository {

    private final ArrayList<AdminAlert> alerts = new ArrayList<AdminAlert>();
    private long nextId = 1;

    @Override
    public synchronized void add(AdminAlert alert) {
        alert.setId(nextId++);
        alerts.add(alert);
    }

    @Override
    public synchronized ArrayList<AdminAlert> findOpen() {
        ArrayList<AdminAlert> list = new ArrayList<AdminAlert>();
        for (AdminAlert a : alerts) {
            if (!a.isAcknowledged()) {
                list.add(a);
            }
        }
        return list;
    }

    @Override
    public synchronized void acknowledge(long id) {
        for (AdminAlert a : alerts) {
            if (a.getId() == id) {
                a.setAcknowledged(true);
            }
        }
    }
}
