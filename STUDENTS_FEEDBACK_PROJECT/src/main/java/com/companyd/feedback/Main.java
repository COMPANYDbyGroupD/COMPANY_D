package com.companyd.feedback;

import com.companyd.feedback.config.AppConfig;
import com.companyd.feedback.config.AppContext;
import com.companyd.feedback.service.SessionCloser;
import com.companyd.feedback.web.WebServer;

/**
 * Starts the Student Feedback System.
 * Run this class, then open http://localhost:8080 in a browser.
 * Branch: feature/d1-architecture (Amarasinghe)
 */
public class Main {

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true"); // charts are drawn without a screen
        AppConfig config = new AppConfig();
        AppContext app = new AppContext(config);

        SessionCloser closer = new SessionCloser(app.getSessions(), 60_000);
        closer.start();

        int port = config.getInt("server.port", 8080);
        WebServer server = new WebServer(app, port);
        server.start();
        System.out.println("Student Feedback System is running: http://localhost:" + port);
        server.waitUntilStopped();
    }
}
