/* LIC portal (FR23, optional role): read-only list of the lecturer's own approved reports. 
   Branch: feature/d2-approval-workflow (Nayanananda) */
'use strict';

(async () => {
  const { api, esc, toast, fmt } = App;
  try {
    const me = await App.initStaffPage('LIC');
    if (!me) return;
    const reports = await api('/api/lic/reports');
    const head = '<thead><tr><th>Module</th><th>Semester</th><th>Responses</th><th>Overall score</th>'
      + '<th>Approved</th><th>Report</th></tr></thead>';
    const rows = reports.map(r => '<tr><td><strong>' + esc(r.moduleCode) + '</strong> ' + esc(r.moduleName) + '</td><td>'
      + esc(r.semesterName) + '</td><td>' + r.responses + ' / ' + r.enrolment + '</td><td>' + fmt(r.overallScore)
      + ' / 5</td><td>' + esc(r.decidedBy) + '<br><span class="muted">' + esc(r.decisionDate) + '</span></td><td>'
      + '<a class="button small" target="_blank" href="/api/reports/' + r.id + '/pdf">Open PDF</a> '
      + '<a class="button small secondary" target="_blank" href="/api/reports/' + r.id + '/html">HTML</a></td></tr>').join('');
    document.getElementById('reportsTable').innerHTML = head + '<tbody>'
      + (rows || '<tr><td colspan="6" class="muted">No approved reports yet.</td></tr>') + '</tbody>';
  } catch (err) {
    toast(err.message, true);
  }
})();
