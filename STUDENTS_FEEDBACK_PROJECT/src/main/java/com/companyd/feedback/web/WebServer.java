package com.companyd.feedback.web;

import com.companyd.feedback.config.AppContext;
import jakarta.servlet.http.HttpServlet;
import java.io.File;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.http.Rfc6265CookieProcessor;

/**
 * Starts an embedded Apache Tomcat web server and connects each URL to its servlet.
 * No XML files and no annotations: everything is set up here in plain Java.
 * Branch: feature/d1-architecture (Amarasinghe)
 */
public class WebServer {

    private final Tomcat tomcat = new Tomcat();
    private final Context context;

    public WebServer(AppContext app, int port) {
        File work = new File(System.getProperty("java.io.tmpdir"), "feedback-tomcat-" + port);
        File webapp = new File(work, "webapp"); // Tomcat needs an existing folder; our files come from the jar
        webapp.mkdirs();
        tomcat.setBaseDir(work.getAbsolutePath());
        tomcat.setPort(port);
        tomcat.getConnector(); // creates the HTTP connector

        context = tomcat.addContext("", webapp.getAbsolutePath());
        context.setSessionTimeout(30); // staff are logged out after 30 minutes without activity
        Rfc6265CookieProcessor cookies = new Rfc6265CookieProcessor();
        cookies.setSameSiteCookies("lax"); // other websites cannot send forms with our login cookie
        context.setCookieProcessor(cookies);

        add("feedback", new FeedbackServlet(app), "/api/feedback/*");
        add("login", new LoginServlet(app), "/login");
        add("logout", new LogoutServlet(), "/logout");
        add("me", new MeServlet(), "/api/me");
        add("adminSetup", new AdminSetupServlet(app), "/api/admin/modules/*", "/api/admin/lecturers/*",
                "/api/admin/semesters/*", "/api/admin/questions/*");
        add("adminSessions", new AdminSessionServlet(app), "/api/admin/sessions/*");
        add("adminReports", new AdminReportServlet(app), "/api/admin/dashboard", "/api/admin/alerts/*",
                "/api/admin/reports/*", "/api/admin/deliveries", "/api/admin/audit");
        add("dean", new DeanServlet(app), "/api/dean/*");
        add("lecturer", new LecturerServlet(app), "/api/lic/*");
        add("reportFiles", new ReportFileServlet(app), "/api/reports/*");
        add("pages", new StaticFileServlet(), "/");
    }

    private void add(String name, HttpServlet servlet, String... urls) {
        Tomcat.addServlet(context, name, servlet);
        for (String url : urls) {
            context.addServletMappingDecoded(url, name);
        }
    }

    public void start() throws LifecycleException {
        tomcat.start();
    }

    public void waitUntilStopped() {
        tomcat.getServer().await();
    }

    public void stop() throws LifecycleException {
        tomcat.stop();
        tomcat.destroy();
    }
}
