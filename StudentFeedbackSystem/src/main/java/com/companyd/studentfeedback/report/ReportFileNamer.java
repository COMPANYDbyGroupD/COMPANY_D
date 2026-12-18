package com.companyd.studentfeedback.report;

import com.companyd.studentfeedback.model.FeedbackSession;

/**
 * Builds identifiable report file names:
 * {@code <semester>_<moduleCode>_<licSurname>_S<sessionId>}, e.g. {@code 2026S2_EC2493_Perera_S12}.
 */
public final class ReportFileNamer {

    private ReportFileNamer() {
    }

    /**
     * File name without extension.
     *
     * @param session the session
     * @return base file name
     */
    public static String baseName(FeedbackSession session) {
        return session.getSemester().getFileCode() + "_" + session.getModule().getCode() + "_"
                + session.getLecturer().getSurname() + "_S" + session.getId();
    }
}
