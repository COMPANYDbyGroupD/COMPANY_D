# 10-minute demo script (brief deliverable 7)

Full flow: create a session -> students submit -> report -> Dean approves -> LIC receives email.

Before the demo: start a fake SMTP server (smtp4dev on port 1025, web UI on 5000), then
NetBeans: right-click the project, **Run** (or `mvn compile exec:java`). Delete the `data/` folder first for a clean start.

| Time | Who presents | Action | Point to make |
| --- | --- | --- | --- |
| 0:00-1:00 | Leader | Home page, architecture slide (Design Document section 2) | One plain Java program: servlets on embedded Tomcat, JDBC + MySQL, OOP design |
| 1:00-2:30 | Admin owner | Log in as `admin` / `Admin@2026`; show Modules, Lecturers (email), Questions (deactivate one) | FR7, FR8 |
| 2:30-3:30 | Admin owner | Schedule a session for EC3021 today -> +7 days, 10 students; Codes and QR -> generate 10 | FR9; codes shown once, only hashes stored |
| 3:30-5:00 | Student UI owner | Phone view (DevTools 360 px): open link, submit empty (errors), submit with a code, reuse code (refused) | FR1-FR6; code not used on error |
| 5:00-6:00 | Anonymity owner | Show `responses` table columns and `access_codes` (no link, no time) | Anonymity design |
| 6:00-7:00 | Analysis/report owners | Close sample session 1001 (30 responses); open PDF: cover, tables, charts, highlights, comments | FR11-FR14 |
| 7:00-7:30 | Admin owner | Close session 1002 (3 responses): no report, alert | FR15 |
| 7:30-8:45 | Approval owner | Log in as `dean` / `Dean@2026`; reject one with comment, approve EC2493 | FR16-FR18 |
| 8:45-9:30 | Email owner | smtp4dev shows the email with PDF; Admin Reports page shows SENT; Audit log | FR19-FR22 |
| 9:30-10:00 | Tester | `mvn verify` result and JaCoCo page | 61 tests, coverage >= 60% |

Unused demo access codes for session 1001 are in `docs/demo-access-codes.txt`.
