package com.companyd.feedback.report;

/**
 * Report file names, for example 2026S2_EC2493_Perera_S1001.pdf.
 * Branch: feature/d2-charts-storage (Pathirana)
 */
public final class ReportFileNamer {

    private ReportFileNamer() {
    }

    /**
     * @param semesterCode semester without spaces, for example 2026S2
     * @param moduleCode   for example EC2493
     * @param surname      lecturer surname, for example Perera
     * @param sessionId    session number
     * @return the file name without extension
     */
    public static String baseName(String semesterCode, String moduleCode, String surname, long sessionId) {
        return clean(semesterCode) + "_" + clean(moduleCode) + "_" + clean(surname) + "_S" + sessionId;
    }

    private static String clean(String part) {
        return part.replaceAll("[^A-Za-z0-9]", "");
    }
}
