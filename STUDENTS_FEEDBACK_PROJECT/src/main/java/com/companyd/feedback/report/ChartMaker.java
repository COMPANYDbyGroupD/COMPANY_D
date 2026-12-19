package com.companyd.feedback.report;

import com.companyd.feedback.analysis.QuestionResult;
import com.companyd.feedback.analysis.SectionScore;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import javax.imageio.ImageIO;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * Draws bar charts as PNG images with JFreeChart (FR14 needs at least two charts).
 * Branch: feature/d2-charts-storage (Pathirana)
 */
public class ChartMaker {

    private static final int WIDTH = 640;
    private static final int HEIGHT = 300;

    /** Average score of each section. */
    public byte[] sectionChart(ArrayList<SectionScore> sections) throws IOException {
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        for (SectionScore s : sections) {
            data.addValue(s.getMean(), "Average", s.getSection());
        }
        JFreeChart chart = ChartFactory.createBarChart("Average score per section", "Section",
                "Average (1-5)", data, PlotOrientation.VERTICAL, false, false, false);
        chart.getCategoryPlot().getRangeAxis().setRange(0, 5);
        return toPng(chart);
    }

    /** How many students gave each rating (1 to 5) for one question. */
    public byte[] ratingChart(QuestionResult question) throws IOException {
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        int[] counts = question.getDistribution();
        for (int rating = 1; rating <= 5; rating++) {
            data.addValue(counts[rating], "Students", String.valueOf(rating));
        }
        JFreeChart chart = ChartFactory.createBarChart(shorten("Q" + question.getNumber() + ". "
                + question.getPrompt()), "Rating", "Students", data, PlotOrientation.VERTICAL, false, false, false);
        return toPng(chart);
    }

    /** How many students chose each option of a multiple choice question. */
    public byte[] choiceChart(QuestionResult question) throws IOException {
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        LinkedHashMap<String, Integer> counts = question.getOptionCounts();
        for (String option : counts.keySet()) {
            data.addValue(counts.get(option), "Students", option);
        }
        JFreeChart chart = ChartFactory.createBarChart(shorten("Q" + question.getNumber() + ". "
                + question.getPrompt()), "Option", "Students", data, PlotOrientation.VERTICAL, false, false, false);
        return toPng(chart);
    }

    private byte[] toPng(JFreeChart chart) throws IOException {
        BufferedImage image = chart.createBufferedImage(WIDTH, HEIGHT);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    private String shorten(String title) {
        if (title.length() > 70) {
            return title.substring(0, 67) + "...";
        }
        return title;
    }
}
