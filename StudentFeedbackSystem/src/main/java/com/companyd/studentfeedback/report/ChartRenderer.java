package com.companyd.studentfeedback.report;

import com.companyd.studentfeedback.analysis.CommentSummary;
import com.companyd.studentfeedback.analysis.QuestionStatistics;
import com.companyd.studentfeedback.analysis.SectionScore;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.awt.Font;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/** Draws the report charts with JFreeChart and returns them as PNG bytes. */
@Component
public class ChartRenderer {

    private static final Color BLUE = new Color(37, 99, 235);
    private static final Color GRID = new Color(220, 220, 220);

    /**
     * Bar chart of average score per section.
     *
     * @param sections section scores
     * @return PNG image
     * @throws IOException if encoding fails
     */
    public byte[] sectionAverages(List<SectionScore> sections) throws IOException {
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        sections.forEach(s -> data.addValue(s.average(), "Average score", s.section()));
        JFreeChart chart = ChartFactory.createBarChart("Average score per section (1-5)", null, "Average",
                data, PlotOrientation.HORIZONTAL, false, false, false);
        style(chart, 5.0);
        return png(chart, 700, 80 + 55 * Math.max(1, sections.size()));
    }

    /**
     * Distribution of answers for one rating or multiple-choice question.
     *
     * @param stats the question's statistics
     * @return PNG image
     * @throws IOException if encoding fails
     */
    public byte[] distribution(QuestionStatistics stats) throws IOException {
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        stats.distribution().forEach((label, count) -> data.addValue(count, "Responses", label));
        String title = "Q" + stats.number() + " " + shorten(stats.prompt(), 60);
        JFreeChart chart = ChartFactory.createBarChart(title, stats.type().name().equals("RATING") ? "Rating" : null,
                "Responses", data, PlotOrientation.VERTICAL, false, false, false);
        style(chart, null);
        ((NumberAxis) chart.getCategoryPlot().getRangeAxis())
                .setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        return png(chart, 700, 300);
    }

    /**
     * Pie chart of comment sentiment.
     *
     * @param summary comment summary
     * @return PNG image
     * @throws IOException if encoding fails
     */
    public byte[] sentiment(CommentSummary summary) throws IOException {
        DefaultPieDataset<String> data = new DefaultPieDataset<>();
        data.setValue("Positive (" + summary.positive() + ")", summary.positive());
        data.setValue("Neutral (" + summary.neutral() + ")", summary.neutral());
        data.setValue("Negative (" + summary.negative() + ")", summary.negative());
        JFreeChart chart = ChartFactory.createPieChart("Comment sentiment", data, true, false, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 14));
        @SuppressWarnings("unchecked")
        PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setSectionPaint("Positive (" + summary.positive() + ")", new Color(22, 163, 74));
        plot.setSectionPaint("Neutral (" + summary.neutral() + ")", new Color(148, 163, 184));
        plot.setSectionPaint("Negative (" + summary.negative() + ")", new Color(220, 38, 38));
        return png(chart, 500, 300);
    }

    private void style(JFreeChart chart, Double max) {
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 14));
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(GRID);
        plot.setOutlineVisible(false);
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setSeriesPaint(0, BLUE);
        renderer.setShadowVisible(false);
        renderer.setMaximumBarWidth(0.12);
        if (max != null) {
            plot.getRangeAxis().setRange(0, max);
        }
    }

    private byte[] png(JFreeChart chart, int width, int height) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ChartUtils.writeChartAsPNG(out, chart, width, height);
        return out.toByteArray();
    }

    private String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }
}
