package com.companyd.studentfeedback.service;

import com.companyd.studentfeedback.TestData;
import com.companyd.studentfeedback.exception.DuplicateSubmissionException;
import com.companyd.studentfeedback.exception.InvalidAccessCodeException;
import com.companyd.studentfeedback.model.AccessCode;
import com.companyd.studentfeedback.model.FeedbackSession;
import com.companyd.studentfeedback.repository.AccessCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** TC-AC-01 to TC-AC-06: single-use access codes (FR5, FR9, anonymity design). */
@ExtendWith(MockitoExtension.class)
class AccessCodeServiceTest {

    @Mock
    private AccessCodeRepository repository;
    @Mock
    private AuditLogService audit;

    private AccessCodeService service;
    private FeedbackSession session;

    @BeforeEach
    void setUp() {
        service = new AccessCodeService(repository, audit);
        session = TestData.session(5L, List.of(TestData.rating(1, "A", 1)), LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 9));
    }

    @Test
    @DisplayName("TC-AC-01 generates N unique codes and stores only their hashes")
    @SuppressWarnings("unchecked")
    void generate() {
        List<String> codes = service.generate(session, 40, "admin");
        assertThat(codes).hasSize(40).allMatch(c -> c.matches("[A-Z2-9]{4}-[A-Z2-9]{4}"));
        assertThat(new HashSet<>(codes)).hasSize(40);
        ArgumentCaptor<List<AccessCode>> saved = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(saved.capture());
        assertThat(saved.getValue()).hasSize(40)
                .allMatch(a -> a.getCodeHash().length() == 64 && !a.isUsed())
                .noneMatch(a -> codes.contains(a.getCodeHash()));
        verify(audit).record(eq("SESSION"), eq(5L), eq("ACCESS_CODES_GENERATED"), any(), any(), eq("admin"), anyString());
    }

    @Test
    @DisplayName("TC-AC-02 count outside 1-2000 is rejected")
    void badCount() {
        assertThatThrownBy(() -> service.generate(session, 0, "admin")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("TC-AC-03 hashing ignores case, spaces and dashes")
    void hashNormalises() {
        assertThat(AccessCodeService.hash("abcd-efgh")).isEqualTo(AccessCodeService.hash("ABCD EFGH"))
                .isEqualTo(AccessCodeService.hash("ABCDEFGH")).hasSize(64);
    }

    @Test
    @DisplayName("TC-AC-04 a valid unused code is accepted once and marked used")
    void redeem() {
        AccessCode code = new AccessCode(session, AccessCodeService.hash("ABCD-EFGH"));
        when(repository.findBySessionIdAndCodeHash(5L, AccessCodeService.hash("ABCDEFGH")))
                .thenReturn(Optional.of(code));
        service.redeem(session, "abcd-efgh");
        assertThat(code.isUsed()).isTrue();
    }

    @Test
    @DisplayName("TC-AC-05 a used code throws DuplicateSubmissionException (FR5)")
    void duplicate() {
        AccessCode code = new AccessCode(session, AccessCodeService.hash("ABCDEFGH"));
        code.markUsed();
        when(repository.findBySessionIdAndCodeHash(any(), any())).thenReturn(Optional.of(code));
        assertThatThrownBy(() -> service.redeem(session, "ABCDEFGH")).isInstanceOf(DuplicateSubmissionException.class);
    }

    @Test
    @DisplayName("TC-AC-06 an unknown or blank code throws InvalidAccessCodeException")
    void invalid() {
        when(repository.findBySessionIdAndCodeHash(any(), any())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.redeem(session, "ZZZZZZZZ")).isInstanceOf(InvalidAccessCodeException.class);
        assertThatThrownBy(() -> service.redeem(session, " ")).isInstanceOf(InvalidAccessCodeException.class);
    }
}
