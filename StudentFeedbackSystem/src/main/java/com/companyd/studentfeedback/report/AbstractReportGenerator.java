package com.companyd.studentfeedback.report;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Template Method pattern: fixes the order of the report sections required by
 * brief section 9 once; subclasses only decide how each part is rendered.
 *
 * @param <D> the document type the subclass writes into
 */
public abstract class AbstractReportGenerator<D> implements ReportGenerator {

    /**
     * Writes the sections in the required order. Final so the order cannot change.
     *
     * @param context  data to print
     * @param baseName file path without extension
     * @return the written file
     * @throws IOException if the file cannot be written
     */
    @Override
    public final Path generate(ReportContext context, Path baseName) throws IOException {
        Path file = baseName.resolveSibling(baseName.getFileName() + "." + fileExtension());
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        D doc = begin(file, context);
        writeCover(doc, context);
        writeExecutiveSummary(doc, context);
        writeSectionResults(doc, context);
        writeHighlights(doc, context);
        writeCommentsAppendix(doc, context);
        writeMethodology(doc, context);
        end(doc, file);
        return file;
    }

    /**
     * Opens the document.
     *
     * @param file    target file
     * @param context report data
     * @return the open document
     * @throws IOException on write failure
     */
    protected abstract D begin(Path file, ReportContext context) throws IOException;

    /**
     * 1. Cover page: faculty, module, semester, LIC, date, status, approval.
     *
     * @param doc     document
     * @param context report data
     * @throws IOException on write failure
     */
    protected abstract void writeCover(D doc, ReportContext context) throws IOException;

    /**
     * 2. Executive summary: response rate, overall score, key findings.
     *
     * @param doc     document
     * @param context report data
     * @throws IOException on write failure
     */
    protected abstract void writeExecutiveSummary(D doc, ReportContext context) throws IOException;

    /**
     * 3. Section-by-section results: tables and charts.
     *
     * @param doc     document
     * @param context report data
     * @throws IOException on write failure
     */
    protected abstract void writeSectionResults(D doc, ReportContext context) throws IOException;

    /**
     * 4. Top three strengths and areas for improvement.
     *
     * @param doc     document
     * @param context report data
     * @throws IOException on write failure
     */
    protected abstract void writeHighlights(D doc, ReportContext context) throws IOException;

    /**
     * 5. Comments appendix with theme summary.
     *
     * @param doc     document
     * @param context report data
     * @throws IOException on write failure
     */
    protected abstract void writeCommentsAppendix(D doc, ReportContext context) throws IOException;

    /**
     * 6. Methodology note.
     *
     * @param doc     document
     * @param context report data
     * @throws IOException on write failure
     */
    protected abstract void writeMethodology(D doc, ReportContext context) throws IOException;

    /**
     * Closes and saves the document.
     *
     * @param doc  document
     * @param file target file
     * @throws IOException on write failure
     */
    protected abstract void end(D doc, Path file) throws IOException;

    /**
     * Shared methodology text, so PDF and HTML say exactly the same.
     *
     * @param context report data
     * @return paragraphs of the methodology note
     */
    protected String[] methodologyText(ReportContext context) {
        return new String[]{
            "Responses were collected anonymously through single-use access codes. No student identity, "
                + "IP address, device identifier or submission time is stored with any response.",
            "For each rating question (1 = lowest, 5 = highest) the report shows the number of answers, the mean, "
                + "the median, the mode, the sample standard deviation (divisor n - 1) and the distribution of ratings.",
            "Section scores are the mean of the question means in that section. The overall score is the mean of "
                + "all rating-question means. The response rate is responses divided by the enrolment entered by the "
                + "Administrator.",
            "Strengths are the three rating questions with the highest means; areas for improvement are the three "
                + "with the lowest means.",
            "Comments are tagged positive, negative or neutral by counting words from the group's positive and "
                + "negative word lists (a preceding 'not' or 'never' reverses a word). Keywords are the most frequent "
                + "words after removing common stop words. Comments are listed in random order.",
            "Minimum-response rule: a report is produced only when at least " + context.minResponses()
                + " responses are received. Below this number no report is produced and the Administrator is notified."
        };
    }
}
