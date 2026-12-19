package com.companyd.feedback.model;

/**
 * A course module such as EC2493 Object Oriented Programming.
 * Branch: feature/d1-domain-model (Galabada)
 */
public class CourseModule {

    private final String code;
    private String name;
    private int level;

    public CourseModule(String code, String name, int level) {
        if (code == null || !code.trim().toUpperCase().matches("[A-Z]{2,4}[0-9]{4}")) {
            throw new IllegalArgumentException("Module code must look like EC2493");
        }
        this.code = code.trim().toUpperCase();
        setName(name);
        setLevel(level);
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Module name is required");
        }
        this.name = name.trim();
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        if (level < 1 || level > 4) {
            throw new IllegalArgumentException("Level must be between 1 and 4");
        }
        this.level = level;
    }

    @Override
    public String toString() {
        return code + " " + name;
    }
}
