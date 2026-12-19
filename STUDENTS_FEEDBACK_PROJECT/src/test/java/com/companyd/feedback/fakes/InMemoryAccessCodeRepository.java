package com.companyd.feedback.fakes;

import com.companyd.feedback.model.AccessCode;
import com.companyd.feedback.repository.AccessCodeRepository;
import java.util.ArrayList;

/** Test version of AccessCodeRepository. */
public class InMemoryAccessCodeRepository implements AccessCodeRepository {

    private final ArrayList<AccessCode> codes = new ArrayList<AccessCode>();
    private long nextId = 1;

    @Override
    public void saveAll(ArrayList<AccessCode> newCodes) {
        for (AccessCode c : newCodes) {
            c.setId(nextId++);
            codes.add(c);
        }
    }

    @Override
    public AccessCode find(long sessionId, String codeHash) {
        for (AccessCode c : codes) {
            if (c.getSessionId() == sessionId && c.getCodeHash().equals(codeHash)) {
                return c;
            }
        }
        return null;
    }

    @Override
    public boolean markUsed(long codeId) {
        for (AccessCode c : codes) {
            if (c.getId() == codeId && !c.isUsed()) {
                c.setUsed(true);
                return true;
            }
        }
        return false;
    }

    @Override
    public void markUnused(long codeId) {
        for (AccessCode c : codes) {
            if (c.getId() == codeId) {
                c.setUsed(false);
            }
        }
    }

    @Override
    public int countIssued(long sessionId) {
        int n = 0;
        for (AccessCode c : codes) {
            if (c.getSessionId() == sessionId) {
                n++;
            }
        }
        return n;
    }

    @Override
    public int countUsed(long sessionId) {
        int n = 0;
        for (AccessCode c : codes) {
            if (c.getSessionId() == sessionId && c.isUsed()) {
                n++;
            }
        }
        return n;
    }

    /** All stored hashes, so tests can check that no plain code was saved. */
    public ArrayList<AccessCode> all() {
        return new ArrayList<AccessCode>(codes);
    }
}
