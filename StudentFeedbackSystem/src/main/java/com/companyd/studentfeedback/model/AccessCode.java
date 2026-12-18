package com.companyd.studentfeedback.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * A single-use access code (anonymity design, brief section 8).
 *
 * <p>Only a SHA-256 hash of the code is stored. The table has no timestamp and no
 * link to any response: the only shared column with {@code responses} is the
 * session ID.</p>
 */
@Entity
@Table(name = "access_codes")
public class AccessCode {

    @Id
    @Column(length = 36)
    private String id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private FeedbackSession session;

    @Column(name = "code_hash", nullable = false, unique = true, length = 64)
    private String codeHash;

    @Column(nullable = false)
    private boolean used;

    /** Required by JPA. */
    protected AccessCode() {
    }

    /**
     * Creates an unused code.
     *
     * @param session  session the code belongs to
     * @param codeHash SHA-256 hash of the plain code
     */
    public AccessCode(FeedbackSession session, String codeHash) {
        this.id = UUID.randomUUID().toString();
        this.session = session;
        this.codeHash = codeHash;
    }

    /** Marks the code as used. */
    public void markUsed() {
        this.used = true;
    }

    public String getId() {
        return id;
    }

    public FeedbackSession getSession() {
        return session;
    }

    public String getCodeHash() {
        return codeHash;
    }

    public boolean isUsed() {
        return used;
    }
}
