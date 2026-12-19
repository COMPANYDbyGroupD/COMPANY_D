package com.companyd.feedback.analysis;

import com.companyd.feedback.model.QuestionType;
import java.util.ArrayList;
import java.util.LinkedHashMap;

/**
 * The analysis of one question. Rating questions fill the statistics,
 * multiple choice questions fill optionCounts and text questions fill comments.
 * Branch: feature/d2-statistical-analysis (Rathnayake)
 */
public class QuestionResult {

    private final String prompt;
    private final String section;
    private final QuestionType type;
    private int number;
    private int answered;
    private double mean;
    private double median;
    private int mode;
    private double standardDeviation;
    private int[] distribution = new int[6];
    private LinkedHashMap<String, Integer> optionCounts = new LinkedHashMap<String, Integer>();
    private ArrayList<String> comments = new ArrayList<String>();

    public QuestionResult(String prompt, String section, QuestionType type) {
        this.prompt = prompt;
        this.section = section;
        this.type = type;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getSection() {
        return section;
    }

    public QuestionType getType() {
        return type;
    }

    /** Question number on the form (1, 2, 3...). */
    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public int getAnswered() {
        return answered;
    }

    public void setAnswered(int answered) {
        this.answered = answered;
    }

    public double getMean() {
        return mean;
    }

    public void setMean(double mean) {
        this.mean = mean;
    }

    public double getMedian() {
        return median;
    }

    public void setMedian(double median) {
        this.median = median;
    }

    public int getMode() {
        return mode;
    }

    public void setMode(int mode) {
        this.mode = mode;
    }

    public double getStandardDeviation() {
        return standardDeviation;
    }

    public void setStandardDeviation(double standardDeviation) {
        this.standardDeviation = standardDeviation;
    }

    /** distribution[r] = number of students who gave rating r. */
    public int[] getDistribution() {
        return distribution.clone();
    }

    public void setDistribution(int[] distribution) {
        this.distribution = distribution.clone();
    }

    public LinkedHashMap<String, Integer> getOptionCounts() {
        return new LinkedHashMap<String, Integer>(optionCounts);
    }

    public void setOptionCounts(LinkedHashMap<String, Integer> optionCounts) {
        this.optionCounts = new LinkedHashMap<String, Integer>(optionCounts);
    }

    public ArrayList<String> getComments() {
        return new ArrayList<String>(comments);
    }

    public void setComments(ArrayList<String> comments) {
        this.comments = new ArrayList<String>(comments);
    }
}
