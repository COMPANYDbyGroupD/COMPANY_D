package com.companyd.studentfeedback.report;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Renders a report to a file. PDF and HTML generators sit behind this one
 * interface (polymorphism, brief 7.1).
 */
public interface ReportGenerator {

    /**
     * File extension written by this generator, without the dot.
     *
     * @return e.g. "pdf"
     */
    String fileExtension();

    /**
     * Writes the report.
     *
     * @param context  data to print
     * @param baseName file path without extension
     * @return the written file
     * @throws IOException if the file cannot be written
     */
    Path generate(ReportContext context, Path baseName) throws IOException;
}
