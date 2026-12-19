package com.companyd.feedback.fakes;

import com.companyd.feedback.report.ReportData;
import com.companyd.feedback.report.ReportGenerator;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/** Writes a tiny text file instead of a real PDF, so service tests stay fast. */
public class FakeReportGenerator implements ReportGenerator {

    public ReportData lastData;

    @Override
    public String getExtension() {
        return "pdf";
    }

    @Override
    public void write(ReportData data, File file) throws IOException {
        lastData = data;
        Files.write(file.toPath(), ("report " + data.getModuleCode() + " " + data.getStatus()).getBytes());
    }
}
