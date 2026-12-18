package com.companyd.studentfeedback.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Body of a feedback submission. Contains no personal data by design.
 *
 * @param accessCode single-use code from the printed slip
 * @param answers    answers to the session's questions
 */
public record SubmissionRequest(
        @NotBlank(message = "Enter the access code from your slip.") String accessCode,
        @NotNull List<AnswerInput> answers) {
}
