package com.companyd.feedback.repository;

import com.companyd.feedback.model.AccessCode;
import java.util.ArrayList;

/**
 * Stores hashed access codes. There is no method that links a code to a response.
 * Branch: feature/d1-persistence (Edirisinghe)
 */
public interface AccessCodeRepository {

    void saveAll(ArrayList<AccessCode> codes);

    /** The code with this hash in this session, or null. */
    AccessCode find(long sessionId, String codeHash);

    /**
     * Marks the code as used, but only if it is still unused.
     * @return true if this call used the code, false if someone used it first
     */
    boolean markUsed(long codeId);

    /** Gives a code back if saving the answers failed. */
    void markUnused(long codeId);

    int countIssued(long sessionId);

    int countUsed(long sessionId);
}
