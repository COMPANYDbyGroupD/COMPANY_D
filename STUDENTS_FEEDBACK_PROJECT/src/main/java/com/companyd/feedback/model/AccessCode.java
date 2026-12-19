package com.companyd.feedback.model;

/**
 * A single-use access code. Only the SHA-256 hash is stored, never the code itself.
 * It has no time and no link to any response, so nobody can match a code to an answer.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class AccessCode {

    private long id;
    private final long sessionId;
    private final String codeHash;
    private boolean used;

    public AccessCode(long sessionId, String codeHash) {
        this.sessionId = sessionId;
        this.codeHash = codeHash;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSessionId() {
        return sessionId;
    }

    public String getCodeHash() {
        return codeHash;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }
}
