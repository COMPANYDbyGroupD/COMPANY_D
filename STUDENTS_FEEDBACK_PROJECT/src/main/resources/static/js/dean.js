/* Dean review page (FR16-FR18): checkbox list, approve selected, reject with comment. 
   Branch: feature/d2-approval-workflow (Nayanananda) */
'use strict';

(() => {
  const { api, esc, toast, badge, fmt } = App;
  const $ = id => document.getElementById(id);
  let reports = [];
  let rejectId = null;

  async function load() {
    reports = await api('/api/dean/reports?status=' + $('statusFilter').value);
    render();
  }

  function render() {
    const q = $('search').value.trim().toLowerCase();
    const list = reports.filter(r => !q || (r.moduleCode + ' ' + r.moduleName + ' ' + r.lecturerName).toLowerCase().includes(q));
    const head = '<thead><tr><th><input type="checkbox" id="checkAll" aria-label="Select all pending"></th><th>Module</th>'
      + '<th>Lecturer in Charge</th><th>Semester</th><th>Responses</th><th>Overall</th><th>Status</th><th>Decision</th>'
      + '<th>Actions</th></tr></thead>';
    const rows = list.map(r => {
      const pending = r.status === 'PENDING_APPROVAL';
      return '<tr><td>' + (pending ? '<input type="checkbox" class="pick" value="' + r.id + '" aria-label="Select report ' + r.id + '">' : '')
        + '</td><td><strong>' + esc(r.moduleCode) + '</strong><br><span class="muted">' + esc(r.moduleName) + '</span></td><td>'
        + esc(r.lecturerName) + '</td><td>' + esc(r.semesterName) + '</td><td>' + r.responses + ' / ' + r.enrolment
        + '</td><td>' + fmt(r.overallScore) + '</td><td>' + badge(r.status) + '</td><td>'
        + (r.decidedBy ? esc(r.decidedBy) + '<br><span class="muted">' + esc(r.decisionDate) + '</span>' : '-')
        + (r.deanComment ? '<br><em>' + esc(r.deanComment) + '</em>' : '') + '</td><td>'
        + '<a class="button small secondary" target="_blank" href="/api/reports/' + r.id + '/pdf">View PDF</a> '
        + (pending ? '<button class="small danger" data-reject="' + r.id + '">Reject</button>' : '') + '</td></tr>';
    }).join('');
    $('reportsTable').innerHTML = head + '<tbody>' + (rows || '<tr><td colspan="9" class="muted">No reports in this list.</td></tr>') + '</tbody>';
    updateButton();
  }

  function selected() {
    return [...document.querySelectorAll('.pick:checked')].map(c => Number(c.value));
  }

  function updateButton() {
    const n = selected().length;
    $('approveBtn').disabled = n === 0;
    $('approveBtn').textContent = 'Approve selected (' + n + ')';
  }

  $('reportsTable').addEventListener('change', e => {
    if (e.target.id === 'checkAll') {
      document.querySelectorAll('.pick').forEach(c => { c.checked = e.target.checked; });
    }
    updateButton();
  });

  $('reportsTable').addEventListener('click', e => {
    const id = e.target.dataset.reject;
    if (!id) return;
    rejectId = Number(id);
    const r = reports.find(x => x.id === rejectId);
    $('rejectTitle').textContent = 'Reject report: ' + r.moduleCode + ' (' + r.lecturerName + ')';
    $('rejectComment').value = '';
    $('rejectError').classList.add('hidden');
    $('rejectDialog').showModal();
  });

  $('approveBtn').addEventListener('click', async () => {
    const ids = selected();
    if (!ids.length || !confirm('Approve ' + ids.length + ' report(s)? They will be emailed to the Lecturers in Charge.')) return;
    $('approveBtn').disabled = true;
    try {
      await api('/api/dean/reports/approve', { method: 'POST', body: { reportIds: ids } });
      toast(ids.length + ' report(s) approved and emailed.');
      load();
    } catch (err) {
      toast(err.message, true);
      updateButton();
    }
  });

  $('rejectCancel').addEventListener('click', () => $('rejectDialog').close());
  $('rejectForm').addEventListener('submit', async e => {
    e.preventDefault();
    const comment = $('rejectComment').value.trim();
    if (!comment) {
      $('rejectError').classList.remove('hidden');
      return;
    }
    try {
      await api('/api/dean/reports/' + rejectId + '/reject', { method: 'POST', body: { comment } });
      $('rejectDialog').close();
      toast('Report rejected and returned to the Administrator.');
      load();
    } catch (err) {
      toast(err.message, true);
    }
  });

  $('statusFilter').addEventListener('change', () => load().catch(err => toast(err.message, true)));
  $('search').addEventListener('input', render);

  App.initStaffPage('DEAN').then(me => { if (me) return load(); }).catch(err => toast(err.message, true));
})();
