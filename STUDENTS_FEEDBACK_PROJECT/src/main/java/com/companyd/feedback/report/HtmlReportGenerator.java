package com.companyd.feedback.report;

import com.companyd.feedback.analysis.AnalysisResult;
import com.companyd.feedback.analysis.CommentSummary;
import com.companyd.feedback.analysis.QuestionResult;
import com.companyd.feedback.analysis.SectionScore;
import com.companyd.feedback.model.QuestionType;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;

/**
 * Writes the same report as a web page (an extra allowed by FR14).
 * Charts are put inside the page as base64 PNG images, so the file works on its own.
 * Branch: feature/d2-pdf-report (Nethumina)
 */
public class HtmlReportGenerator implements ReportGenerator {

    private final ChartMaker charts;

    public HtmlReportGenerator(ChartMaker charts) {
        this.charts = charts;
    }

    @Override
    public String getExtension() {
        return "html";
    }

    @Override
    public void write(ReportData d, File file) throws IOException {
        AnalysisResult a = d.getAnalysis();
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">")
            .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">")
            .append("<title>Feedback report ").append(esc(d.getModuleCode())).append("</title>")
            .append("<style>body{font-family:Arial,sans-serif;max-width:900px;margin:auto;padding:16px;color:#111}")
            .append("table{border-collapse:collapse;width:100%;margin:8px 0}td,th{border:1px solid #ccc;padding:6px;")
            .append("text-align:left}th{background:#eef2ff}img{max-width:100%}h2{color:#1e40af}</style></head><body>");

        html.append("<h1>Student Feedback Report</h1><table>");
        row(html, "Faculty", "SLIIT Faculty of Engineering");
        row(html, "Module", d.getModuleCode() + " " + d.getModuleName());
        row(html, "Semester", d.getSemesterName());
        row(html, "Lecturer in Charge", d.getLecturerName());
        row(html, "Report date", d.getReportDate().toString());
        row(html, "Status", d.getStatus().replace('_', ' '));
        if (d.getApprovedBy() != null && d.getApprovedDate() != null) {
            row(html, "Approved by", d.getApprovedBy() + " on " + d.getApprovedDate());
        }
        html.append("</table>");

        html.append("<h2>1. Executive summary</h2><p>").append(a.getResponseCount()).append(" of ")
            .append(a.getEnrolment()).append(" students responded (").append(a.getResponseRate())
            .append("%). Overall score: <strong>").append(a.getOverallScore()).append(" / 5</strong>.</p>");

        html.append("<h2>2. Average score per section</h2><table><tr><th>Section</th><th>Average</th></tr>");
        for (SectionScore s : a.getSections()) {
            html.append("<tr><td>").append(esc(s.getSection())).append("</td><td>").append(s.getMean())
                .append("</td></tr>");
        }
        html.append("</table>").append(image(charts.sectionChart(a.getSections())));

        html.append("<h2>3. Results per question</h2><table><tr><th>No</th><th>Question</th><th>Count</th>")
            .append("<th>Mean</th><th>Median</th><th>Mode</th><th>SD</th></tr>");
        for (QuestionResult q : a.getQuestions()) {
            if (q.getType() == QuestionType.RATING) {
                html.append("<tr><td>").append(q.getNumber()).append("</td><td>").append(esc(q.getPrompt()))
                    .append("</td><td>").append(q.getAnswered()).append("</td><td>").append(q.getMean())
                    .append("</td><td>").append(q.getMedian()).append("</td><td>").append(q.getMode())
                    .append("</td><td>").append(q.getStandardDeviation()).append("</td></tr>");
            }
        }
        html.append("</table>");
        for (QuestionResult q : a.getQuestions()) {
            if (q.getType() == QuestionType.MULTIPLE_CHOICE) {
                html.append(image(charts.choiceChart(q)));
            }
        }

        html.append("<h2>4. Strengths</h2><ol>");
        for (QuestionResult q : d.getStrengths()) {
            html.append("<li>").append(esc(q.getPrompt())).append(" (").append(q.getMean()).append(")</li>");
        }
        html.append("</ol><h2>Areas for improvement</h2><ol>");
        for (QuestionResult q : d.getImprovements()) {
            html.append("<li>").append(esc(q.getPrompt())).append(" (").append(q.getMean()).append(")</li>");
        }
        html.append("</ol>");

        CommentSummary c = a.getCommentSummary();
        html.append("<h2>5. Comments</h2><p>").append(c.getPositive()).append(" positive, ").append(c.getNegative())
            .append(" negative, ").append(c.getNeutral()).append(" neutral. Common words: ");
        for (String word : c.getKeywords().keySet()) {
            html.append(esc(word)).append(" (").append(c.getKeywords().get(word)).append(") ");
        }
        html.append("</p>");
        for (QuestionResult q : a.getQuestions()) {
            if (q.getType() == QuestionType.TEXT) {
                html.append("<h3>").append(esc(q.getPrompt())).append("</h3><ul>");
                for (String comment : q.getComments()) {
                    html.append("<li>").append(esc(comment)).append("</li>");
                }
                html.append("</ul>");
            }
        }
        html.append("<h2>6. Methodology</h2><p>Ratings 1-5; mean, median, mode and sample standard deviation per ")
            .append("question. A report needs at least ").append(d.getMinResponses())
            .append(" responses. No student can be identified.</p></body></html>");

        Files.write(file.toPath(), html.toString().getBytes(StandardCharsets.UTF_8));
    }

    private void row(StringBuilder html, String label, String value) {
        html.append("<tr><th>").append(esc(label)).append("</th><td>").append(esc(value)).append("</td></tr>");
    }

    private String image(byte[] png) {
        return "<p><img alt=\"chart\" src=\"data:image/png;base64," + Base64.getEncoder().encodeToString(png)
                + "\"></p>";
    }

    /** Makes text safe to put inside HTML. */
    static String esc(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
