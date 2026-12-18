package com.companyd.studentfeedback.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A course module such as EC2493 Object Oriented Programming. */
@Entity
@Table(name = "modules")
public class CourseModule {

    @Id
    @Column(length = 12)
    private String code;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false)
    private int level;

    /** Required by JPA. */
    protected CourseModule() {
    }

    /**
     * Creates a module.
     *
     * @param code  module code, e.g. EC2493
     * @param name  module title
     * @param level year level 1 to 4
     */
    public CourseModule(String code, String name, int level) {
        setCode(code);
        setName(name);
        setLevel(level);
    }

    public String getCode() {
        return code;
    }

    /**
     * Sets the module code: 2 to 4 letters followed by 4 digits.
     *
     * @param code module code
     */
    public void setCode(String code) {
        if (code == null || !code.trim().toUpperCase().matches("[A-Z]{2,4}\\d{4}")) {
            throw new IllegalArgumentException("Module code must look like EC2493");
        }
        this.code = code.trim().toUpperCase();
    }

    public String getName() {
        return name;
    }

    /**
     * Sets the module title.
     *
     * @param name non-blank title
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Module name is required");
        }
        this.name = name.trim();
    }

    public int getLevel() {
        return level;
    }

    /**
     * Sets the year level.
     *
     * @param level value from 1 to 4
     */
    public void setLevel(int level) {
        if (level < 1 || level > 4) {
            throw new IllegalArgumentException("Level must be between 1 and 4");
        }
        this.level = level;
    }
}
