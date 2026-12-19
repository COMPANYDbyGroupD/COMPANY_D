package com.companyd.feedback.model;

import java.time.LocalDate;

/**
 * An academic semester, for example "2026 S2".
 * Branch: feature/d1-domain-model (Galabada)
 */
public class Semester {

    private long id;
    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;

    public Semester(String name, LocalDate startDate, LocalDate endDate) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Semester name is required");
        }
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("The semester must end after it starts");
        }
        this.name = name.trim();
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    /** Name without spaces for file names: "2026 S2" gives "2026S2". */
    public String getFileCode() {
        return name.replaceAll("[^A-Za-z0-9]", "");
    }
}
