package com.companyd.feedback.report;

import com.companyd.feedback.analysis.AnalysisResult;
import com.companyd.feedback.analysis.CommentSummary;
import com.companyd.feedback.analysis.QuestionResult;
import com.companyd.feedback.analysis.SectionScore;
import com.companyd.feedback.model.QuestionType;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Writes the PDF report with OpenPDF (brief section 9): cover page, executive summary,
 * section results with charts, highlights, comments appendix and methodology note.
 * Branch: feature/d2-pdf-report (Nethumina)
 */
public class PdfReportGenerator implements ReportGenerator {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM yyyy");

    private final Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22);
    private final Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
    private final Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    private final Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
    private final Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 8);

    private final ChartMaker charts;

    public PdfReportGenerator(ChartMaker charts) {
        this.charts = charts;
    }

    @Override
    public String getExtension() {
        return "pdf";
    }

    @Override
    public void write(ReportData data, File file) throws IOException {
        Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
        try (FileOutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            coverPage(doc, data);
            doc.newPage();
            summary(doc, data);
            sectionResults(doc, data);
            doc.newPage();
            highlights(doc, data);
            comments(doc, data);
            methodology(doc, data);
            doc.close();
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            throw new IOException("Could not write the PDF: " + e.getMessage(), e);
        }
    }

    private void coverPage(Document doc, ReportData d) throws Exception {
        Paragraph faculty = new Paragraph("SLIIT Faculty of Engineering", headingFont);
        faculty.setAlignment(Element.ALIGN_CENTER);
        doc.add(faculty);
        Paragraph title = new Paragraph("Student Feedback Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingBefore(120);
        title.setSpacingAfter(40);
        doc.add(title);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(80);
        row(table, "Module", d.getModuleCode() + " " + d.getModuleName());
        row(table, "Semester", d.getSemesterName());
        row(table, "Lecturer in Charge", d.getLecturerName());
        row(table, "Report date", d.getReportDate().format(DATE));
        row(table, "Status", d.getStatus().replace('_', ' '));
        if (d.getApprovedBy() != null && d.getApprovedDate() != null) {
            row(table, "Approved by", d.getApprovedBy());
            row(table, "Approval date", d.getApprovedDate().format(DATE));
        } else {
            row(table, "Approval", "Not yet approved by the Dean");
        }
        doc.add(table);
        Paragraph note = new Paragraph("Confidential. Anonymous student feedback. No student can be identified.",
                smallFont);
        note.setAlignment(Element.ALIGN_CENTER);
        note.setSpacingBefore(60);
        doc.add(note);
    }

    private void summary(Document doc, ReportData d) throws Exception {
        AnalysisResult a = d.getAnalysis();
        heading(doc, "1. Executive summary");
        doc.add(new Paragraph(a.getResponseCount() + " of " + a.getEnrolment() + " enrolled students responded"
                + " (response rate " + a.getResponseRate() + "%). The overall score is " + a.getOverallScore()
                + " out of 5.", normalFont));
        ArrayList<QuestionResult> strengths = d.getStrengths();
        ArrayList<QuestionResult> improvements = d.getImprovements();
        if (!strengths.isEmpty()) {
            doc.add(new Paragraph("Highest rated: " + strengths.get(0).getPrompt() + " ("
                    + strengths.get(0).getMean() + ").", normalFont));
        }
        if (!improvements.isEmpty()) {
            doc.add(new Paragraph("Lowest rated: " + improvements.get(0).getPrompt() + " ("
                    + improvements.get(0).getMean() + ").", normalFont));
        }
        CommentSummary c = a.getCommentSummary();
        doc.add(new Paragraph(c.getTotal() + " comments: " + c.getPositive() + " positive, " + c.getNegative()
                + " negative, " + c.getNeutral() + " neutral.", normalFont));
    }

    private void sectionResults(Document doc, ReportData d) throws Exception {
        AnalysisResult a = d.getAnalysis();
        heading(doc, "2. Average score per section");
        PdfPTable sections = new PdfPTable(2);
        sections.setWidthPercentage(60);
        header(sections, "Section");
        header(sections, "Average (1-5)");
        for (SectionScore s : a.getSections()) {
            sections.addCell(cell(s.getSection()));
            sections.addCell(cell(String.valueOf(s.getMean())));
        }
        doc.add(sections);
        addChart(doc, charts.sectionChart(a.getSections()));

        heading(doc, "3. Results per question");
        PdfPTable table = new PdfPTable(new float[] {0.5f, 5f, 1f, 1f, 1f, 1f, 1f});
        table.setWidthPercentage(100);
        String[] titles = {"No", "Question", "Count", "Mean", "Median", "Mode", "SD"};
        for (String t : titles) {
            header(table, t);
        }
        for (QuestionResult q : a.getQuestions()) {
            if (q.getType() == QuestionType.RATING) {
                table.addCell(cell(String.valueOf(q.getNumber())));
                table.addCell(cell(q.getPrompt()));
                table.addCell(cell(String.valueOf(q.getAnswered())));
                table.addCell(cell(String.valueOf(q.getMean())));
                table.addCell(cell(String.valueOf(q.getMedian())));
                table.addCell(cell(String.valueOf(q.getMode())));
                table.addCell(cell(String.valueOf(q.getStandardDeviation())));
            }
        }
        doc.add(table);

        heading(doc, "Rating distributions");
        for (QuestionResult q : a.getQuestions()) {
            if (q.getType() == QuestionType.RATING) {
                addChart(doc, charts.ratingChart(q));
            }
        }
        for (QuestionResult q : a.getQuestions()) {
            if (q.getType() == QuestionType.MULTIPLE_CHOICE) {
                addChart(doc, charts.choiceChart(q));
            }
        }
    }

    private void highlights(Document doc, ReportData d) throws Exception {
        heading(doc, "4. Strengths");
        int i = 1;
        for (QuestionResult q : d.getStrengths()) {
            doc.add(new Paragraph(i + ". " + q.getPrompt() + " - average " + q.getMean(), normalFont));
            i++;
        }
        heading(doc, "Areas for improvement");
        i = 1;
        for (QuestionResult q : d.getImprovements()) {
            doc.add(new Paragraph(i + ". " + q.getPrompt() + " - average " + q.getMean(), normalFont));
            i++;
        }
    }

    private void comments(Document doc, ReportData d) throws Exception {
        CommentSummary c = d.getAnalysis().getCommentSummary();
        heading(doc, "5. Comments appendix");
        StringBuilder themes = new StringBuilder("Common words: ");
        for (String word : c.getKeywords().keySet()) {
            themes.append(word).append(" (").append(c.getKeywords().get(word)).append("), ");
        }
        doc.add(new Paragraph(themes.toString(), normalFont));
        for (QuestionResult q : d.getAnalysis().getQuestions()) {
            if (q.getType() == QuestionType.TEXT) {
                Paragraph p = new Paragraph(q.getNumber() + ". " + q.getPrompt(), boldFont);
                p.setSpacingBefore(8);
                doc.add(p);
                for (String comment : q.getComments()) {
                    doc.add(new Paragraph("- " + comment, normalFont));
                }
            }
        }
    }

    private void methodology(Document doc, ReportData d) throws Exception {
        heading(doc, "6. Methodology");
        doc.add(new Paragraph("Ratings use a 1-5 scale. Mean, median, mode (the higher value on a tie) and sample"
                + " standard deviation are calculated per question. Section scores and the overall score are the"
                + " average of all ratings in that section or in the whole form. Comments are tagged positive,"
                + " negative or neutral using our own word lists. A report is only produced when at least "
                + d.getMinResponses() + " students have answered, to protect anonymity. Responses are stored"
                + " without names, codes or times, and comments are shown in random order.", normalFont));
    }

    private void heading(Document doc, String text) throws Exception {
        Paragraph p = new Paragraph(text, headingFont);
        p.setSpacingBefore(14);
        p.setSpacingAfter(6);
        doc.add(p);
    }

    private void addChart(Document doc, byte[] png) throws Exception {
        Image image = Image.getInstance(png);
        image.scaleToFit(460, 230);
        image.setAlignment(Element.ALIGN_CENTER);
        doc.add(image);
    }

    private void row(PdfPTable table, String label, String value) {
        table.addCell(new com.lowagie.text.Phrase(label, boldFont));
        table.addCell(new com.lowagie.text.Phrase(value, normalFont));
    }

    private void header(PdfPTable table, String text) {
        table.addCell(new com.lowagie.text.Phrase(text, boldFont));
    }

    private com.lowagie.text.Phrase cell(String text) {
        return new com.lowagie.text.Phrase(text, normalFont);
    }
}
