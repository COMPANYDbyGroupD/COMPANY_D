package com.companyd.feedback.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.companyd.feedback.exception.DuplicateSubmissionException;
import com.companyd.feedback.exception.InvalidAccessCodeException;
import com.companyd.feedback.fakes.InMemoryAccessCodeRepository;
import com.companyd.feedback.model.AccessCode;
import java.util.ArrayList;
import java.util.HashSet;
import org.junit.jupiter.api.Test;

/**
 * Tests for AccessCodeService (TC-AC-01 to TC-AC-06, Section 8).
 * Branch: feature/d2-quality-assurance (Munasinghe)
 */
public class AccessCodeServiceTest {

    private final InMemoryAccessCodeRepository repo = new InMemoryAccessCodeRepository();
    private final AccessCodeService service = new AccessCodeService(repo);

    @Test
    public void generatesUniqueReadableCodes() { // TC-AC-01
        ArrayList<String> codes = service.generate(1, 50);
        assertEquals(50, codes.size());
        assertEquals(50, new HashSet<String>(codes).size());
        assertTrue(codes.get(0).matches("[A-Z2-9]{4}-[A-Z2-9]{4}"));
    }

    @Test
    public void onlyHashesAreStored() { // TC-AC-02
        ArrayList<String> codes = service.generate(1, 3);
        for (AccessCode stored : repo.all()) {
            assertEquals(64, stored.getCodeHash().length());
            for (String code : codes) {
                assertFalse(stored.getCodeHash().contains(code.replace("-", "")));
            }
        }
    }

    @Test
    public void codeWorksOnce() throws Exception { // TC-AC-03 (FR5)
        String code = service.generate(1, 1).get(0);
        service.redeem(1, code);
        assertThrows(DuplicateSubmissionException.class, () -> service.redeem(1, code));
        assertEquals(1, service.countUsed(1));
    }

    @Test
    public void codeIsCaseAndDashInsensitive() throws Exception { // TC-AC-04
        String code = service.generate(1, 1).get(0);
        service.redeem(1, code.toLowerCase().replace("-", ""));
        assertEquals(1, service.countUsed(1));
    }

    @Test
    public void wrongCodeOrWrongSessionIsInvalid() { // TC-AC-05
        String code = service.generate(1, 1).get(0);
        assertThrows(InvalidAccessCodeException.class, () -> service.redeem(1, "AAAA-BBBB"));
        assertThrows(InvalidAccessCodeException.class, () -> service.redeem(2, code));
        assertThrows(InvalidAccessCodeException.class, () -> service.redeem(1, " "));
    }

    @Test
    public void twoThreadsSameCodeOnlyOneWins() throws Exception { // TC-AC-06 (synchronized)
        String code = service.generate(1, 1).get(0);
        final int[] wins = {0};
        Runnable student = () -> {
            try {
                service.redeem(1, code);
                synchronized (wins) {
                    wins[0]++;
                }
            } catch (Exception e) {
                // the other thread was first
            }
        };
        Thread a = new Thread(student);
        Thread b = new Thread(student);
        a.start();
        b.start();
        a.join();
        b.join();
        assertEquals(1, wins[0]);
    }
}
