package com.companyd.studentfeedback.report;

import com.companyd.studentfeedback.analysis.AnalysisResult;
import com.companyd.studentfeedback.analysis.CommentSummary;
import com.companyd.studentfeedback.analysis.QuestionStatistics;
import com.companyd.studentfeedback.analysis.SectionScore;
import com.companyd.studentfeedback.model.QuestionType;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Writes the feedback report as a PDF with OpenPDF, embedding JFreeChart charts (FR14). */
@Component
public class PdfReportGenerator extends AbstractReportGenerator<Document> {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
    private static final Color BLUE = new Color(30, 64, 175);
    private static final Color LIGHT = new Color(239, 244, 255);
    private static final Font TITLE = new Font(Font.HELVETICA, 22, Font.BOLD, BLUE);
    private static final Font H1 = new Font(Font.HELVETICA, 15, Font.BOLD, BLUE);
    private static final Font H2 = new Font(Font.HELVETICA, 12, Font.BOLD, Color.DARK_GRAY);
    private static final Font BODY = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
    private static final Font BOLD = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);
    private static final Font SMALL = new Font(Font.HELVETICA, 8, Font.NORMAL, Color.GRAY);
    private static final Font TH = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
    private static final Font TD = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);

    private final ChartRenderer charts;

    /**
     * Creates the generator.
     *
     * @param charts chart renderer
     */
    public PdfReportGenerator(ChartRenderer charts) {
        this.charts = charts;
    }

    @Override
    public String fileExtension() {
        return "pdf";
    }

    @Override
    protected Document begin(Path file, ReportContext ctx) throws IOException {
        Document doc = new Document(PageSize.A4, 50, 50, 50, 55);
        PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(file.toFile()));
        String footer = ctx.moduleCode() + " | " + ctx.semester() + " | Student feedback report";
        writer.setPageEvent(new PdfPageEventHelper() {
            @Override
            public void onEndPage(PdfWriter w, Document d) {
                ColumnText.showTextAligned(w.getDirectContent(), Element.ALIGN_LEFT,
                        new Phrase(footer, SMALL), d.left(), d.bottom() - 25, 0);
                ColumnText.showTextAligned(w.getDirectContent(), Element.ALIGN_RIGHT,
                        new Phrase("Page " + w.getPageNumber(), SMALL), d.right(), d.bottom() - 25, 0);
            }
        });
        doc.addTitle("Student Feedback Report " + ctx.moduleCode() + " " + ctx.semester());
        doc.addAuthor(ctx.facultyName());
        doc.open();
        return doc;
    }

    @Override
    protected void writeCover(Document doc, ReportContext ctx) {
        doc.add(spacer(60));
        doc.add(new Paragraph(ctx.facultyName(), H2));
        doc.add(spacer(8));
        doc.add(new Paragraph("Student Feedback Report", TITLE));
        doc.add(new Paragraph(ctx.moduleCode() + " - " + ctx.moduleName(), H1));
        doc.add(spacer(30));
        PdfPTable t = new PdfPTable(new float[]{1.3f, 3f});
        t.setWidthPercentage(100);
        row(t, "Module", ctx.moduleCode() + " " + ctx.moduleName() + " (Level " + ctx.level() + ")");
        row(t, "Semester", ctx.semester());
        row(t, "Lecturer in Charge", ctx.licName());
        row(t, "Report date", DATE.format(ctx.reportDate()));
        row(t, "Status", ctx.status().replace('_', ' '));
        row(t, "Approved by", ctx.deanName() == null ? "Pending Dean approval" : ctx.deanName());
        row(t, "Approval date", ctx.decisionDate() == null ? "-" : DATE.format(ctx.decisionDate()));
        row(t, "Responses", ctx.analysis().responseCount() + " of " + ctx.analysis().enrolment()
                + " enrolled (" + ctx.analysis().responseRate() + "%)");
        doc.add(t);
        doc.add(spacer(30));
        doc.add(new Paragraph("This report contains anonymous feedback only. No student identity is stored or shown.",
                SMALL));
        doc.newPage();
    }

    @Override
    protected void writeExecutiveSummary(Document doc, ReportContext ctx) {
        AnalysisResult a = ctx.analysis();
        doc.add(new Paragraph("1. Executive summary", H1));
        doc.add(spacer(6));
        PdfPTable kpi = new PdfPTable(3);
        kpi.setWidthPercentage(100);
        kpi.addCell(kpiCell("Response rate", a.responseRate() + "%"));
        kpi.addCell(kpiCell("Overall score", a.overallScore() + " / 5"));
        kpi.addCell(kpiCell("Responses", String.valueOf(a.responseCount())));
        doc.add(kpi);
        doc.add(spacer(8));
        doc.add(new Paragraph("Key findings", H2));
        for (String finding : keyFindings(a)) {
            doc.add(new Paragraph("\u2022 " + finding, BODY));
        }
        doc.add(spacer(10));
    }

    @Override
    protected void writeSectionResults(Document doc, ReportContext ctx) throws IOException {
        AnalysisResult a = ctx.analysis();
        doc.add(new Paragraph("2. Section-by-section results", H1));
        doc.add(spacer(6));
        PdfPTable st = new PdfPTable(new float[]{3f, 1.2f, 1.2f});
        st.setWidthPercentage(70);
        st.setHorizontalAlignment(Element.ALIGN_LEFT);
        header(st, "Section", "Average", "Questions");
        for (SectionScore s : a.sections()) {
            cells(st, s.section(), fmt(s.average()), String.valueOf(s.questionCount()));
        }
        doc.add(st);
        doc.add(spacer(6));
        doc.add(image(charts.sectionAverages(a.sections()), 430));

        String current = null;
        for (QuestionStatistics q : a.questions()) {
            if (q.type() == QuestionType.TEXT) {
                continue;
            }
            if (!q.section().equals(current)) {
                current = q.section();
                doc.add(spacer(8));
                doc.add(new Paragraph(current, H2));
                doc.add(spacer(4));
                PdfPTable t = new PdfPTable(new float[]{0.5f, 4.2f, 0.7f, 0.8f, 0.8f, 0.7f, 0.8f, 2.4f});
                t.setWidthPercentage(100);
                header(t, "No.", "Question", "n", "Mean", "Median", "Mode", "SD", "Distribution");
                a.questions().stream()
                        .filter(x -> x.section().equals(q.section()) && x.type() != QuestionType.TEXT)
                        .forEach(x -> cells(t, "Q" + x.number(), x.prompt(), String.valueOf(x.count()),
                                fmt(x.mean()), fmt(x.median()), x.mode(), fmt(x.stdDev()), dist(x)));
                doc.add(t);
            }
        }
        doc.newPage();
        doc.add(new Paragraph("Rating distributions for selected questions", H2));
        doc.add(spacer(4));
        List<QuestionStatistics> selected = selectedForCharts(a);
        for (QuestionStatistics q : selected) {
            doc.add(image(charts.distribution(q), 400));
        }
    }

    @Override
    protected void writeHighlights(Document doc, ReportContext ctx) {
        AnalysisResult a = ctx.analysis();
        doc.newPage();
        doc.add(new Paragraph("3. Highlights", H1));
        doc.add(spacer(6));
        doc.add(new Paragraph("Top three strengths", H2));
        a.strengths().forEach(s -> doc.add(new Paragraph("\u2022 Q" + s.number() + " " + s.prompt()
                + " (mean " + fmt(s.mean()) + ")", BODY)));
        doc.add(spacer(8));
        doc.add(new Paragraph("Top three areas for improvement", H2));
        a.improvements().forEach(s -> doc.add(new Paragraph("\u2022 Q" + s.number() + " " + s.prompt()
                + " (mean " + fmt(s.mean()) + ")", BODY)));
        doc.add(spacer(10));
    }

    @Override
    protected void writeCommentsAppendix(Document doc, ReportContext ctx) throws IOException {
        CommentSummary c = ctx.analysis().commentSummary();
        doc.add(new Paragraph("4. Comments appendix", H1));
        doc.add(spacer(6));
        doc.add(new Paragraph("Summary of themes", H2));
        doc.add(new Paragraph(c.total() + " comments: " + c.positive() + " positive, " + c.neutral()
                + " neutral, " + c.negative() + " negative.", BODY));
        StringBuilder kw = new StringBuilder("Most frequent keywords: ");
        c.topKeywords().forEach(k -> kw.append(k.word()).append(" (").append(k.count()).append("), "));
        doc.add(new Paragraph(c.topKeywords().isEmpty() ? "No keywords." : kw.substring(0, kw.length() - 2) + ".",
                BODY));
        if (c.total() > 0) {
            doc.add(image(charts.sentiment(c), 300));
        }
        doc.add(spacer(6));
        doc.add(new Paragraph("All comments (random order)", H2));
        PdfPTable t = new PdfPTable(new float[]{0.6f, 6f, 1.3f});
        t.setWidthPercentage(100);
        header(t, "Q", "Comment", "Tag");
        c.comments().forEach(tc -> cells(t, "Q" + tc.question(), tc.text(), tc.sentiment().name().toLowerCase()));
        if (c.comments().isEmpty()) {
            cells(t, "-", "No comments were submitted.", "-");
        }
        doc.add(t);
    }

    @Override
    protected void writeMethodology(Document doc, ReportContext ctx) {
        doc.add(spacer(12));
        doc.add(new Paragraph("5. Methodology note", H1));
        doc.add(spacer(4));
        for (String p : methodologyText(ctx)) {
            Paragraph para = new Paragraph(p, BODY);
            para.setSpacingAfter(4);
            doc.add(para);
        }
    }

    @Override
    protected void end(Document doc, Path file) {
        doc.close();
    }

    /**
     * Picks the questions whose distributions are charted: the overall rating
     * question(s) and the lowest-scoring question, plus any multiple-choice question.
     *
     * @param a analysis
     * @return questions to chart
     */
    static List<QuestionStatistics> selectedForCharts(AnalysisResult a) {
        List<QuestionStatistics> picks = new java.util.ArrayList<>();
        a.questions().stream().filter(q -> q.isScored() && q.prompt().toLowerCase().contains("overall"))
                .forEach(picks::add);
        a.improvements().stream().findFirst().filter(q -> !picks.contains(q)).ifPresent(picks::add);
        a.questions().stream().filter(q -> q.type() == QuestionType.MULTIPLE_CHOICE && q.count() > 0)
                .limit(2).forEach(picks::add);
        if (picks.isEmpty()) {
            a.questions().stream().filter(QuestionStatistics::isScored).limit(2).forEach(picks::add);
        }
        return picks;
    }

    /**
     * Short findings for the executive summary.
     *
     * @param a analysis
     * @return sentences
     */
    static List<String> keyFindings(AnalysisResult a) {
        List<String> out = new java.util.ArrayList<>();
        out.add(a.responseCount() + " of " + a.enrolment() + " enrolled students responded ("
                + a.responseRate() + "%).");
        out.add("Overall score " + a.overallScore() + " out of 5 across "
                + a.questions().stream().filter(QuestionStatistics::isScored).count() + " rating questions.");
        a.sections().stream().max(java.util.Comparator.comparingDouble(SectionScore::average))
                .ifPresent(s -> out.add("Strongest section: " + s.section() + " (" + fmt(s.average()) + ")."));
        a.sections().stream().min(java.util.Comparator.comparingDouble(SectionScore::average))
                .ifPresent(s -> out.add("Weakest section: " + s.section() + " (" + fmt(s.average()) + ")."));
        CommentSummary c = a.commentSummary();
        if (c.total() > 0) {
            out.add(c.total() + " comments, " + Math.round(100.0 * c.positive() / c.total()) + "% tagged positive.");
        }
        return out;
    }

    private static String fmt(Double d) {
        return d == null ? "-" : String.format(Locale.ROOT, "%.2f", d);
    }

    private String dist(QuestionStatistics q) {
        StringBuilder sb = new StringBuilder();
        q.distribution().forEach((k, v) -> sb.append(k).append(": ").append(v).append("  "));
        return sb.toString().trim();
    }

    private Paragraph spacer(float height) {
        Paragraph p = new Paragraph(new Chunk(" ", BODY));
        p.setSpacingAfter(height);
        return p;
    }

    private Image image(byte[] png, float width) throws IOException {
        try {
            Image img = Image.getInstance(png);
            img.scaleToFit(width, 1000);
            img.setAlignment(Element.ALIGN_CENTER);
            return img;
        } catch (DocumentException e) {
            throw new IOException("Could not embed chart", e);
        }
    }

    private void row(PdfPTable t, String label, String value) {
        PdfPCell l = new PdfPCell(new Phrase(label, BOLD));
        l.setBackgroundColor(LIGHT);
        l.setPadding(6);
        PdfPCell v = new PdfPCell(new Phrase(value, BODY));
        v.setPadding(6);
        t.addCell(l);
        t.addCell(v);
    }

    private PdfPCell kpiCell(String label, String value) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(LIGHT);
        cell.setPadding(10);
        cell.addElement(new Paragraph(label, SMALL));
        cell.addElement(new Paragraph(value, new Font(Font.HELVETICA, 16, Font.BOLD, BLUE)));
        return cell;
    }

    private void header(PdfPTable t, String... labels) {
        for (String s : labels) {
            PdfPCell c = new PdfPCell(new Phrase(s, TH));
            c.setBackgroundColor(BLUE);
            c.setPadding(4);
            t.addCell(c);
        }
        t.setHeaderRows(1);
    }

    private void cells(PdfPTable t, String... values) {
        for (String s : values) {
            PdfPCell c = new PdfPCell(new Phrase(s, TD));
            c.setPadding(4);
            t.addCell(c);
        }
    }
}
