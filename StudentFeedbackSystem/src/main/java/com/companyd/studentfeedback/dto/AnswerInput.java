package com.companyd.studentfeedback.dto;

/**
 * One answer as sent by the student form.
 *
 * @param questionId question answered
 * @param rating     1 to 5 for rating questions
 * @param option     chosen option for multiple choice
 * @param text       comment for text questions
 */
public record AnswerInput(Long questionId, Integer rating, String option, String text) {
}
