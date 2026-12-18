package com.companyd.studentfeedback.analysis;

/**
 * Average score of the rating questions in one section (FR12).
 *
 * @param section       section heading
 * @param average       mean of the section's question means, two decimals
 * @param questionCount number of rating questions in the section
 */
public record SectionScore(String section, double average, int questionCount) {
}
