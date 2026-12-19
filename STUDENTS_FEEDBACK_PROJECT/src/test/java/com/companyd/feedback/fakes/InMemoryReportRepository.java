package com.companyd.feedback.fakes;

import com.companyd.feedback.model.Report;
import com.companyd.feedback.repository.ReportRepository;
import java.util.ArrayList;

/** Test version of ReportRepository. */
public class InMemoryReportRepository implements ReportRepository {

    private final ArrayList<Report> reports = new ArrayList<Report>();
    private long nextId = 1;

    @Override
    public void save(Report report) {
        if (report.getId() == 0) {
            report.setId(nextId++);
            reports.add(report);
        }
    }

    @Override
    public Report findById(long id) {
        for (Report r : reports) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    @Override
    public Report findBySession(long sessionId) {
        for (Report r : reports) {
            if (r.getSessionId() == sessionId) {
                return r;
            }
        }
        return null;
    }

    @Override
    public ArrayList<Report> findAll() {
        return new ArrayList<Report>(reports);
    }
}
