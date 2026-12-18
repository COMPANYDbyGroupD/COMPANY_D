package com.companyd.studentfeedback.repository;

import com.companyd.studentfeedback.model.AccessCode;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

/** Data access for single-use access codes. */
public interface AccessCodeRepository extends JpaRepository<AccessCode, String> {

    /**
     * Finds a code of a session by its hash and locks the row, so two students
     * submitting the same code at once cannot both succeed.
     *
     * @param sessionId session ID
     * @param codeHash  SHA-256 hash of the plain code
     * @return the code if present
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AccessCode> findBySessionIdAndCodeHash(Long sessionId, String codeHash);

    /**
     * Number of codes issued for a session.
     *
     * @param sessionId session ID
     * @return count
     */
    long countBySessionId(Long sessionId);

    /**
     * Number of used codes of a session.
     *
     * @param sessionId session ID
     * @return count
     */
    long countBySessionIdAndUsedTrue(Long sessionId);
}
