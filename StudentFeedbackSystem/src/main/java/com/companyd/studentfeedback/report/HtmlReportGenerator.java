package com.companyd.studentfeedback.report;

import com.companyd.studentfeedback.analysis.AnalysisResult;
import com.companyd.studentfeedback.analysis.CommentSummary;
import com.companyd.studentfeedback.analysis.QuestionStatistics;
import com.companyd.studentfeedback.analysis.SectionScore;
import com.companyd.studentfeedback.model.QuestionType;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;

/** Writes the same report as a self-contained HTML page (FR14 extra), charts embedded as images. */
@Component
public class HtmlReportGenerator extends AbstractReportGenerator<StringBuilder> {

    private final ChartRenderer charts;

    /**
     * Creates the generator.
     *
     * @param charts chart renderer
     */
    public HtmlReportGenerator(ChartRenderer charts) {
        this.charts = charts;
    }

    @Override
    public String fileExtension() {
        return "html";
    }

    @Override
    protected StringBuilder begin(Path file, ReportContext ctx) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>")
          .append("<meta name='viewport' content='width=device-width, initial-scale=1'>")
          .append("<title>Feedback report ").append(e(ctx.moduleCode())).append("</title><style>")
          .append("body{font-family:Arial,sans-serif;max-width:900px;margin:auto;padding:24px;color:#1f2937}")
          .append("h1{color:#1e40af}h2{color:#1e40af;border-bottom:2px solid #dbeafe;padding-bottom:4px}")
          .append("table{border-collapse:collapse;width:100%;margin:8px 0}th{background:#1e40af;color:#fff}")
          .append("td,th{border:1px solid #cbd5e1;padding:6px;text-align:left;font-size:14px}")
          .append(".kpi{display:flex;gap:12px}.kpi div{flex:1;background:#eff4ff;padding:12px;border-radius:8px}")
          .append(".kpi b{display:block;font-size:24px;color:#1e40af}img{max-width:100%}</style></head><body>");
        return sb;
    }

    @Override
    protected void writeCover(StringBuilder sb, ReportContext ctx) {
        AnalysisResult a = ctx.analysis();
        sb.append("<p>").append(e(ctx.facultyName())).append("</p><h1>Student Feedback Report</h1>")
          .append("<h3>").append(e(ctx.moduleCode())).append(" - ").append(e(ctx.moduleName())).append("</h3><table>");
        tr(sb, "Semester", ctx.semester());
        tr(sb, "Lecturer in Charge", ctx.licName());
        tr(sb, "Report date", ctx.reportDate().toString());
        tr(sb, "Status", ctx.status().replace('_', ' '));
        tr(sb, "Approved by", ctx.deanName() == null ? "Pending Dean approval" : ctx.deanName());
        tr(sb, "Approval date", ctx.decisionDate() == null ? "-" : ctx.decisionDate().toString());
        tr(sb, "Responses", a.responseCount() + " of " + a.enrolment() + " (" + a.responseRate() + "%)");
        sb.append("</table>");
    }

    @Override
    protected void writeExecutiveSummary(StringBuilder sb, ReportContext ctx) {
        AnalysisResult a = ctx.analysis();
        sb.append("<h2>1. Executive summary</h2><div class='kpi'>")
          .append("<div>Response rate<b>").append(a.responseRate()).append("%</b></div>")
          .append("<div>Overall score<b>").append(a.overallScore()).append(" / 5</b></div>")
          .append("<div>Responses<b>").append(a.responseCount()).append("</b></div></div><ul>");
        PdfReportGenerator.keyFindings(a).forEach(f -> sb.append("<li>").append(e(f)).append("</li>"));
        sb.append("</ul>");
    }

    @Override
    protected void writeSectionResults(StringBuilder sb, ReportContext ctx) throws IOException {
        AnalysisResult a = ctx.analysis();
        sb.append("<h2>2. Section-by-section results</h2><table><tr><th>Section</th><th>Average</th>")
          .append("<th>Questions</th></tr>");
        for (SectionScore s : a.sections()) {
            sb.append("<tr><td>").append(e(s.section())).append("</td><td>").append(f(s.average()))
              .append("</td><td>").append(s.questionCount()).append("</td></tr>");
        }
        sb.append("</table>").append(img(charts.sectionAverages(a.sections())));
        sb.append("<table><tr><th>No.</th><th>Question</th><th>n</th><th>Mean</th><th>Median</th><th>Mode</th>")
          .append("<th>SD</th></tr>");
        for (QuestionStatistics q : a.questions()) {
            if (q.type() == QuestionType.TEXT) {
                continue;
            }
            sb.append("<tr><td>Q").append(q.number()).append("</td><td>").append(e(q.prompt())).append("</td><td>")
              .append(q.count()).append("</td><td>").append(f(q.mean())).append("</td><td>").append(f(q.median()))
              .append("</td><td>").append(e(q.mode())).append("</td><td>").append(f(q.stdDev())).append("</td></tr>");
        }
        sb.append("</table>");
        for (QuestionStatistics q : PdfReportGenerator.selectedForCharts(a)) {
            sb.append(img(charts.distribution(q)));
        }
    }

    @Override
    protected void writeHighlights(StringBuilder sb, ReportContext ctx) {
        sb.append("<h2>3. Highlights</h2><h3>Top three strengths</h3><ul>");
        ctx.analysis().strengths().forEach(s -> sb.append("<li>Q").append(s.number()).append(' ')
                .append(e(s.prompt())).append(" (").append(f(s.mean())).append(")</li>"));
        sb.append("</ul><h3>Top three areas for improvement</h3><ul>");
        ctx.analysis().improvements().forEach(s -> sb.append("<li>Q").append(s.number()).append(' ')
                .append(e(s.prompt())).append(" (").append(f(s.mean())).append(")</li>"));
        sb.append("</ul>");
    }

    @Override
    protected void writeCommentsAppendix(StringBuilder sb, ReportContext ctx) throws IOException {
        CommentSummary c = ctx.analysis().commentSummary();
        sb.append("<h2>4. Comments appendix</h2><p>").append(c.total()).append(" comments: ").append(c.positive())
          .append(" positive, ").append(c.neutral()).append(" neutral, ").append(c.negative()).append(" negative.</p>");
        sb.append("<p>Keywords: ");
        c.topKeywords().forEach(k -> sb.append(e(k.word())).append(" (").append(k.count()).append(") "));
        sb.append("</p>");
        if (c.total() > 0) {
            sb.append(img(charts.sentiment(c)));
        }
        sb.append("<table><tr><th>Q</th><th>Comment</th><th>Tag</th></tr>");
        c.comments().forEach(t -> sb.append("<tr><td>Q").append(t.question()).append("</td><td>").append(e(t.text()))
                .append("</td><td>").append(t.sentiment().name().toLowerCase()).append("</td></tr>"));
        sb.append("</table>");
    }

    @Override
    protected void writeMethodology(StringBuilder sb, ReportContext ctx) {
        sb.append("<h2>5. Methodology note</h2>");
        for (String p : methodologyText(ctx)) {
            sb.append("<p>").append(e(p)).append("</p>");
        }
    }

    @Override
    protected void end(StringBuilder sb, Path file) throws IOException {
        sb.append("</body></html>");
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }

    private void tr(StringBuilder sb, String k, String v) {
        sb.append("<tr><th>").append(e(k)).append("</th><td>").append(e(v)).append("</td></tr>");
    }

    private String img(byte[] png) {
        return "<p><img alt='chart' src='data:image/png;base64," + Base64.getEncoder().encodeToString(png) + "'></p>";
    }

    private String e(String s) {
        return s == null ? "" : HtmlUtils.htmlEscape(s);
    }

    private String f(Double d) {
        return d == null ? "-" : String.format(Locale.ROOT, "%.2f", d);
    }
}
