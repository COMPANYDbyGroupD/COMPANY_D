package com.companyd.feedback.report;

import java.io.File;
import java.io.IOException;

/**
 * Writes a report in one file format. PdfReportGenerator and HtmlReportGenerator
 * implement it (polymorphism: ReportService treats them the same way).
 * Branch: feature/d2-pdf-report (Nethumina)
 */
public interface ReportGenerator {

    /** File extension without the dot, for example "pdf". */
    String getExtension();

    /** Writes the report into the given file. */
    void write(ReportData data, File file) throws IOException;
}
