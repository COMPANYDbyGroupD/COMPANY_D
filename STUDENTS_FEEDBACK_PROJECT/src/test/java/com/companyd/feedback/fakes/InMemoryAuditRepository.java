package com.companyd.feedback.fakes;

import com.companyd.feedback.model.AuditEntry;
import com.companyd.feedback.repository.AuditRepository;
import java.util.ArrayList;

/** Test version of AuditRepository. */
public class InMemoryAuditRepository implements AuditRepository {

    private final ArrayList<AuditEntry> entries = new ArrayList<AuditEntry>();

    @Override
    public synchronized void add(AuditEntry entry) {
        entries.add(entry);
    }

    @Override
    public synchronized ArrayList<AuditEntry> findRecent(int limit) {
        ArrayList<AuditEntry> list = new ArrayList<AuditEntry>();
        for (int i = entries.size() - 1; i >= 0 && list.size() < limit; i--) {
            list.add(entries.get(i));
        }
        return list;
    }
}
