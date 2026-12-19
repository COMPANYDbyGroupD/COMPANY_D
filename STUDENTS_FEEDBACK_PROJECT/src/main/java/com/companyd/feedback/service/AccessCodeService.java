package com.companyd.feedback.service;

import com.companyd.feedback.exception.DuplicateSubmissionException;
import com.companyd.feedback.exception.InvalidAccessCodeException;
import com.companyd.feedback.model.AccessCode;
import com.companyd.feedback.repository.AccessCodeRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;

/**
 * Single-use access codes: how we stop double submissions without knowing who answered (Section 8).
 * 1. Codes are random, printed once, and only their SHA-256 hash is stored.
 * 2. Using a code only flips its "used" flag. The response is saved somewhere else
 *    with no link back to the code.
 * Branch: feature/d1-anonymity (Jayathissa)
 */
public class AccessCodeService {

    /** No 0/O or 1/I/L, so codes are easy to read on a printed slip. */
    private static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccessCodeRepository repository;

    public AccessCodeService(AccessCodeRepository repository) {
        this.repository = repository;
    }

    /**
     * Makes new codes for a session. The plain codes are returned once (to print) and never stored.
     * @return codes like "K7PQ-M2XD"
     */
    public ArrayList<String> generate(long sessionId, int count) {
        if (count < 1 || count > 1000) {
            throw new IllegalArgumentException("Choose between 1 and 1000 codes.");
        }
        ArrayList<String> plain = new ArrayList<String>();
        ArrayList<AccessCode> hashed = new ArrayList<AccessCode>();
        HashSet<String> seen = new HashSet<String>();
        while (plain.size() < count) {
            String code = randomCode();
            String hash = hash(code);
            if (seen.contains(hash) || repository.find(sessionId, hash) != null) {
                continue; // very rare: the same code twice, so make another one
            }
            seen.add(hash);
            plain.add(code.substring(0, 4) + "-" + code.substring(4));
            hashed.add(new AccessCode(sessionId, hash));
        }
        repository.saveAll(hashed);
        return plain;
    }

    /**
     * Checks a code and marks it used.
     * synchronized: if two requests arrive at the same moment, they go one after the other.
     * The database update also only works while the code is unused, so this is safe even with
     * more than one server.
     * @return the id of the code, so it can be given back if saving the answers fails
     */
    public synchronized long redeem(long sessionId, String code)
            throws InvalidAccessCodeException, DuplicateSubmissionException {
        if (code == null || code.trim().isEmpty()) {
            throw new InvalidAccessCodeException("Enter the access code from your slip.");
        }
        AccessCode found = repository.find(sessionId, hash(code));
        if (found == null) {
            throw new InvalidAccessCodeException("This access code is not valid for this module.");
        }
        if (found.isUsed() || !repository.markUsed(found.getId())) {
            throw new DuplicateSubmissionException("This access code has already been used. "
                    + "Each code can be used only once.");
        }
        return found.getId();
    }

    /** Gives the code back when the answers could not be saved. */
    public void release(long codeId) {
        repository.markUnused(codeId);
    }

    public int countIssued(long sessionId) {
        return repository.countIssued(sessionId);
    }

    public int countUsed(long sessionId) {
        return repository.countUsed(sessionId);
    }

    /** SHA-256 of the code in capitals without the dash, as 64 hex characters. */
    public static String hash(String code) {
        String normal = code.replace("-", "").replace(" ", "").trim().toUpperCase();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(normal.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    private static String randomCode() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }
}
