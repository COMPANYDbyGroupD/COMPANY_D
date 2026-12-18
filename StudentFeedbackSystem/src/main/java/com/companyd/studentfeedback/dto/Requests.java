package com.companyd.studentfeedback.dto;

import com.companyd.studentfeedback.model.QuestionType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/** Request bodies sent by the staff panels, validated with Bean Validation. */
public final class Requests {

    private Requests() {
    }

    /**
     * Module form.
     *
     * @param code  code
     * @param name  title
     * @param level level 1-4
     */
    public record ModuleRequest(@NotBlank String code, @NotBlank String name, @Min(1) @Max(4) int level) {
    }

    /**
     * Lecturer form.
     *
     * @param username   login
     * @param fullName   name
     * @param email      address
     * @param department department
     * @param password   optional portal password
     */
    public record LecturerRequest(@NotBlank String username, @NotBlank String fullName,
                                  @NotBlank @Email String email, String department,
                                  @Size(max = 72) String password) {
    }

    /**
     * Semester form.
     *
     * @param name      label
     * @param startDate first day
     * @param endDate   last day
     */
    public record SemesterRequest(@NotBlank String name, @NotNull LocalDate startDate, @NotNull LocalDate endDate) {
    }

    /**
     * Question form.
     *
     * @param type         type
     * @param prompt       text
     * @param section      section
     * @param mandatory    required flag
     * @param displayOrder position
     * @param options      options for multiple choice
     */
    public record QuestionRequest(@NotNull QuestionType type, @NotBlank @Size(max = 300) String prompt,
                                  @NotBlank String section, boolean mandatory, @Min(0) int displayOrder,
                                  List<String> options) {
    }

    /**
     * Session form.
     *
     * @param moduleCode  module
     * @param lecturerId  LIC
     * @param semesterId  semester
     * @param openDate    open date
     * @param closeDate   close date
     * @param enrolment   enrolled students
     * @param questionIds questions, empty for all active
     */
    public record SessionRequest(@NotBlank String moduleCode, @NotNull Long lecturerId, @NotNull Long semesterId,
                                 @NotNull LocalDate openDate, @NotNull LocalDate closeDate,
                                 @Min(1) @Max(2000) int enrolment, List<Long> questionIds) {
    }

    /**
     * Code generation form.
     *
     * @param count number of codes
     */
    public record CodesRequest(@Min(1) @Max(2000) int count) {
    }

    /**
     * Question assignment.
     *
     * @param questionIds questions in order
     */
    public record AssignRequest(@NotNull List<Long> questionIds) {
    }

    /**
     * Dean approval of ticked reports.
     *
     * @param reportIds reports
     */
    public record ApproveRequest(@NotNull @Size(min = 1) List<Long> reportIds) {
    }

    /**
     * Dean rejection.
     *
     * @param comment reason
     */
    public record RejectRequest(@NotBlank(message = "A comment is required when rejecting.")
                                @Size(max = 1000) String comment) {
    }
}
