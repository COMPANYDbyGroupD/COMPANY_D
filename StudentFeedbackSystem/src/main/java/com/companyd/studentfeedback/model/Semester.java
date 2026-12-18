package com.companyd.studentfeedback.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** An academic semester, e.g. "2026 S2". */
@Entity
@Table(name = "semesters")
public class Semester {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String name;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /** Required by JPA. */
    protected Semester() {
    }

    /**
     * Creates a semester.
     *
     * @param name      label such as 2026 S2
     * @param startDate first day
     * @param endDate   last day, not before the start
     */
    public Semester(String name, LocalDate startDate, LocalDate endDate) {
        setName(name);
        setDates(startDate, endDate);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Sets the label.
     *
     * @param name non-blank label
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Semester name is required");
        }
        this.name = name.trim();
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Sets both dates together so the order can be checked.
     *
     * @param start first day
     * @param end   last day
     */
    public void setDates(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) {
            throw new IllegalArgumentException("Semester end date must be on or after the start date");
        }
        this.startDate = start;
        this.endDate = end;
    }

    /**
     * Compact code used in report file names, e.g. "2026S2".
     *
     * @return name without spaces
     */
    public String getFileCode() {
        return name.replaceAll("[^A-Za-z0-9]", "");
    }
}
