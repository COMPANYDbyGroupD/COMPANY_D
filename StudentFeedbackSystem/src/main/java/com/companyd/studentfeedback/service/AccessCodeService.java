package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.exception.DuplicateSubmissionException;
import com.companyd.studentfeedback.exception.InvalidAccessCodeException;
import com.companyd.studentfeedback.model.AccessCode;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.repository.AccessCodeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Generates and redeems single-use access codes (FR5, FR9, brief section 8).
 *
 * <p>Plain codes are returned once to the Administrator for printing and are
 * never stored; only their SHA-256 hashes are. Redeeming a code returns
 * nothing, so the caller cannot link the code to the response it saves next.</p>
 */
@Service
public class AccessCodeService {

    /** Letters and digits without look-alikes (no 0/O, 1/I/L). */
    private static final char[] ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789".toCharArray();
    private static final int CODE_LENGTH = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccessCodeRepository repository;
    private final AuditLogService audit;

    /**
     * Creates the service.
     *
     * @param repository access code repository
     * @param audit      audit log
     */
    public AccessCodeService(AccessCodeRepository repository, AuditLogService audit) {
        this.repository = repository;
        this.audit = audit;
    }

    /**
     * Generates a batch of codes for a session.
     *
     * @param session session the codes are for
     * @param count   number of codes, 1 to 2000
     * @param actor   staff username
     * @return plain codes formatted XXXX-XXXX, shown once and never stored
     */
    @Transactional
    public List<String> generate(FeedbackSession session, int count, String actor) {
        if (count < 1 || count > 2000) {
            throw new IllegalArgumentException("Number of codes must be between 1 and 2000");
        }
        Set<String> codes = new LinkedHashSet<>();
        while (codes.size() < count) {
            codes.add(randomCode());
        }
        List<AccessCode> entities = new ArrayList<>();
        for (String code : codes) {
            entities.add(new AccessCode(session, hash(code)));
        }
        repository.saveAll(entities);
        audit.record("SESSION", session.getId(), "ACCESS_CODES_GENERATED", null, null, actor, count + " codes");
        return codes.stream().map(c -> c.substring(0, 4) + "-" + c.substring(4)).toList();
    }

    /**
     * Checks a code is valid and unused for the session, then marks it used.
     * Returns nothing on purpose (anonymity).
     *
     * @param session   session being answered
     * @param plainCode code typed by the student
     * @throws InvalidAccessCodeException  if the code is not part of this session
     * @throws DuplicateSubmissionException if the code was already used
     */
    @Transactional
    public void redeem(FeedbackSession session, String plainCode) {
        if (plainCode == null || plainCode.isBlank()) {
            throw new InvalidAccessCodeException();
        }
        AccessCode code = repository.findBySessionIdAndCodeHash(session.getId(), hash(plainCode))
                .orElseThrow(InvalidAccessCodeException::new);
        if (code.isUsed()) {
            throw new DuplicateSubmissionException();
        }
        code.markUsed();
    }

    /**
     * Number of codes issued and used for a session.
     *
     * @param sessionId session ID
     * @return two numbers: issued, used
     */
    @Transactional(readOnly = true)
    public long[] usage(Long sessionId) {
        return new long[]{repository.countBySessionId(sessionId), repository.countBySessionIdAndUsedTrue(sessionId)};
    }

    /**
     * SHA-256 hash of a normalised code (upper case, no dashes or spaces).
     *
     * @param plainCode code as typed
     * @return 64-character hex hash
     */
    public static String hash(String plainCode) {
        String normalised = plainCode.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(normalised.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET[RANDOM.nextInt(ALPHABET.length)]);
        }
        return sb.toString();
    }
}
