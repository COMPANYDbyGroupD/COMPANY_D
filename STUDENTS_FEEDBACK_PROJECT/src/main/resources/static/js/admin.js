/* Admin panel (FR7-FR10, FR18, FR19, FR22). All data comes from /api/admin/...
   Branch: feature/d2-admin-management (Sithum) */
'use strict';

(() => {
  const { api, esc, toast, badge, fmt } = App;
  const $ = id => document.getElementById(id);
  const state = { modules: [], lecturers: [], semesters: [], questions: [], sessions: [] };

  /* ---------- Navigation ---------- */
  const loaders = {
    dashboard: loadDashboard, sessions: loadSessions, questions: loadQuestions, modules: loadModules,
    lecturers: loadLecturers, semesters: loadSemesters, reports: loadReports, audit: loadAudit
  };

  $('nav').addEventListener('click', e => {
    const btn = e.target.closest('button[data-view]');
    if (!btn) return;
    show(btn.dataset.view);
  });

  function show(view) {
    document.querySelectorAll('#nav button').forEach(b => b.classList.toggle('active', b.dataset.view === view));
    document.querySelectorAll('main > section').forEach(s => s.classList.toggle('hidden', s.id !== 'view-' + view));
    loaders[view]().catch(err => toast(err.message, true));
  }

  function table(id, headers, rows, empty = 'Nothing here yet.') {
    const head = '<tr>' + headers.map(h => '<th>' + esc(h) + '</th>').join('') + '</tr>';
    const body = rows.length ? rows.join('') : '<tr><td colspan="' + headers.length + '" class="muted">' + empty + '</td></tr>';
    $(id).innerHTML = '<thead>' + head + '</thead><tbody>' + body + '</tbody>';
  }

  function guard(fn) {
    return async (...args) => {
      try { await fn(...args); } catch (err) { toast(err.message, true); }
    };
  }

  /* ---------- Dashboard ---------- */
  async function loadDashboard() {
    const [d, alerts, sessions] = await Promise.all([api('/api/admin/dashboard'), api('/api/admin/alerts'),
      api('/api/admin/sessions')]);
    const tiles = [['Modules', d.modules], ['Open sessions', d.sessionsOpen], ['Responses', d.responses],
      ['Pending approval', d.pendingReports], ['Approved reports', d.approvedReports],
      ['Closed sessions', d.sessionsClosed], ['Failed emails', d.failedEmails], ['Open alerts', d.alerts]];
    $('stats').innerHTML = tiles.map(([l, v]) =>
      '<div class="stat"><div class="label">' + esc(l) + '</div><div class="value">' + esc(v) + '</div></div>').join('');
    $('alerts').innerHTML = alerts.length ? alerts.map(a =>
      '<div class="alert warn"><strong>' + esc(a.category.replace(/_/g, ' ')) + ':</strong> ' + esc(a.message)
      + ' <button class="link small" data-ack="' + a.id + '">Dismiss</button></div>').join('') : 'No alerts.';
    table('dashSessions', ['Module', 'LIC', 'Semester', 'Closes', 'Responses', 'Status', 'Report'],
      sessions.slice(0, 8).map(s => '<tr><td>' + esc(s.moduleCode) + '</td><td>' + esc(s.lecturerName) + '</td><td>'
        + esc(s.semesterName) + '</td><td>' + esc(s.closeDate) + '</td><td>' + s.responses + ' / ' + s.enrolment
        + '</td><td>' + badge(s.status) + '</td><td>' + (s.reportStatus ? badge(s.reportStatus) : '-') + '</td></tr>'));
  }

  $('alerts').addEventListener('click', guard(async e => {
    const id = e.target.dataset.ack;
    if (!id) return;
    await api('/api/admin/alerts/' + id + '/ack', { method: 'POST' });
    loadDashboard();
  }));

  /* ---------- Reference data ---------- */
  async function loadReference() {
    [state.modules, state.lecturers, state.semesters, state.questions] = await Promise.all([
      api('/api/admin/modules'), api('/api/admin/lecturers'), api('/api/admin/semesters'), api('/api/admin/questions')]);
  }

  function fillSelect(id, items, value, label) {
    $(id).innerHTML = '<option value="">Select...</option>'
      + items.map(i => '<option value="' + esc(value(i)) + '">' + esc(label(i)) + '</option>').join('');
  }

  /* ---------- Sessions ---------- */
  async function loadSessions() {
    await loadReference();
    fillSelect('sModule', state.modules, m => m.code, m => m.code + ' ' + m.name);
    fillSelect('sLecturer', state.lecturers, l => l.id, l => l.fullName);
    fillSelect('sSemester', state.semesters, s => s.id, s => s.name);
    state.sessions = await api('/api/admin/sessions');
    table('sessionsTable', ['ID', 'Module', 'LIC', 'Semester', 'Window', 'Responses', 'Codes used', 'Status', 'Report', 'Actions'],
      state.sessions.map(s => {
        const open = s.status !== 'CLOSED';
        const actions = [
          '<button class="small secondary" data-act="codes" data-id="' + s.id + '">Codes and QR</button>',
          open && s.responses === 0 ? '<button class="small secondary" data-act="assign" data-id="' + s.id + '">Questions (' + s.questionIds.length + ')</button>' : '',
          open ? '<button class="small danger" data-act="close" data-id="' + s.id + '">Close</button>' : '',
          !open && !s.reportId ? '<button class="small" data-act="generate" data-id="' + s.id + '">Generate report</button>' : ''
        ].join(' ');
        return '<tr><td>' + s.id + '</td><td>' + esc(s.moduleCode) + '</td><td>' + esc(s.lecturerName) + '</td><td>'
          + esc(s.semesterName) + '</td><td>' + esc(s.openDate) + ' to ' + esc(s.closeDate) + '</td><td>' + s.responses
          + ' / ' + s.enrolment + '</td><td>' + s.codesUsed + ' / ' + s.codesIssued + '</td><td>' + badge(s.status)
          + '</td><td>' + (s.reportStatus ? badge(s.reportStatus) : '-') + '</td><td>' + actions + '</td></tr>';
      }), 'No sessions scheduled yet.');
  }

  $('sessionForm').addEventListener('submit', guard(async e => {
    e.preventDefault();
    const body = {
      moduleCode: $('sModule').value, lecturerId: Number($('sLecturer').value), semesterId: Number($('sSemester').value),
      openDate: $('sOpen').value, closeDate: $('sClose').value, enrolment: Number($('sEnrol').value), questionIds: []
    };
    if (!body.moduleCode || !body.lecturerId || !body.semesterId || !body.openDate || !body.closeDate || !body.enrolment) {
      toast('Fill in every field.', true);
      return;
    }
    await api('/api/admin/sessions', { method: 'POST', body });
    e.target.reset();
    toast('Session scheduled.');
    loadSessions();
  }));

  $('sessionsTable').addEventListener('click', guard(async e => {
    const btn = e.target.closest('button[data-act]');
    if (!btn) return;
    const id = Number(btn.dataset.id);
    const s = state.sessions.find(x => x.id === id);
    if (btn.dataset.act === 'codes') openCodes(s);
    if (btn.dataset.act === 'assign') openAssign(s);
    if (btn.dataset.act === 'close') {
      if (!confirm('Close this session now? Students will no longer be able to submit.')) return;
      const res = await api('/api/admin/sessions/' + id + '/close', { method: 'POST' });
      toast(res.message || 'Session closed. Report sent to the Dean for approval.');
      loadSessions();
    }
    if (btn.dataset.act === 'generate') {
      await api('/api/admin/reports/generate/' + id, { method: 'POST' });
      toast('Report generated and sent for approval.');
      loadSessions();
    }
  }));

  /* Codes dialog */
  let codesSession = null;
  let lastCodes = [];
  function openCodes(s) {
    codesSession = s;
    $('codesTitle').textContent = 'Access codes: ' + s.moduleCode + ' (' + s.semesterName + ')';
    $('codeCount').value = Math.max(1, s.enrolment - s.codesIssued) || s.enrolment;
    $('codesStep1').classList.remove('hidden');
    $('codesStep2').classList.add('hidden');
    ['codesPrint', 'codesCsv'].forEach(b => $(b).classList.add('hidden'));
    $('codesGo').classList.remove('hidden');
    $('codesDialog').showModal();
  }
  $('codesGo').addEventListener('click', guard(async () => {
    const res = await api('/api/admin/sessions/' + codesSession.id + '/codes', {
      method: 'POST', body: { count: Number($('codeCount').value) }
    });
    lastCodes = res.codes;
    $('qrBox').innerHTML = '';
    if (window.QRCode) {
      new QRCode($('qrBox'), { text: res.link, width: 180, height: 180 });
    } else {
      $('qrBox').textContent = 'QR code needs internet. Share the link below instead.';
    }
    $('linkOut').href = res.link;
    $('linkOut').textContent = res.link;
    $('codesList').innerHTML = res.codes.map(c => '<span>' + esc(c) + '</span>').join('');
    $('codesStep1').classList.add('hidden');
    $('codesStep2').classList.remove('hidden');
    $('codesGo').classList.add('hidden');
    ['codesPrint', 'codesCsv'].forEach(b => $(b).classList.remove('hidden'));
  }));
  $('codesClose').addEventListener('click', () => { $('codesDialog').close(); loadSessions(); });
  $('codesPrint').addEventListener('click', () => window.print());
  $('codesCsv').addEventListener('click', () => {
    const blob = new Blob(['access_code\n' + lastCodes.join('\n')], { type: 'text/csv' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = 'access-codes-session-' + codesSession.id + '.csv';
    a.click();
  });

  /* Assign dialog */
  let assignSession = null;
  function openAssign(s) {
    assignSession = s;
    const active = state.questions.filter(q => q.active);
    $('assignList').innerHTML = active.map(q =>
      '<label style="font-weight:400"><input type="checkbox" value="' + q.id + '"' + (s.questionIds.includes(q.id) ? ' checked' : '')
      + '> ' + esc(q.section) + ' | ' + esc(q.prompt) + ' <span class="muted">(' + esc(q.type) + ')</span></label>').join('');
    $('assignDialog').showModal();
  }
  $('assignCancel').addEventListener('click', () => $('assignDialog').close());
  $('assignSave').addEventListener('click', guard(async () => {
    const ids = [...$('assignList').querySelectorAll('input:checked')].map(i => Number(i.value));
    await api('/api/admin/sessions/' + assignSession.id + '/questions', { method: 'PUT', body: { questionIds: ids } });
    $('assignDialog').close();
    toast('Question set saved.');
    loadSessions();
  }));

  /* ---------- Questions ---------- */
  async function loadQuestions() {
    state.questions = await api('/api/admin/questions');
    const sections = [...new Set(state.questions.map(q => q.section))];
    $('sectionList').innerHTML = sections.map(s => '<option value="' + esc(s) + '">').join('');
    table('questionsTable', ['Order', 'Section', 'Question', 'Type', 'Required', 'Status', 'Actions'],
      state.questions.map(q => '<tr><td>' + q.displayOrder + '</td><td>' + esc(q.section) + '</td><td>' + esc(q.prompt)
        + (q.options.length ? '<br><span class="muted">' + q.options.map(esc).join(' / ') + '</span>' : '')
        + '</td><td>' + esc(q.type) + '</td><td>' + (q.mandatory ? 'Yes' : 'No') + '</td><td>'
        + (q.active ? '<span class="badge APPROVED">Active</span>' : '<span class="badge CLOSED">Inactive</span>')
        + '</td><td><button class="small secondary" data-edit="' + q.id + '">Edit</button> '
        + '<button class="small ' + (q.active ? 'danger' : 'success') + '" data-toggle="' + q.id + '" data-active="' + (!q.active) + '">'
        + (q.active ? 'Deactivate' : 'Activate') + '</button></td></tr>'));
  }

  $('qType').addEventListener('change', () => $('optionsField').classList.toggle('hidden', $('qType').value !== 'MULTIPLE_CHOICE'));

  function resetQuestionForm() {
    $('questionForm').reset();
    $('qId').value = '';
    $('qType').disabled = false;
    $('qFormTitle').textContent = 'Add a question';
    $('qSubmit').textContent = 'Add question';
    $('qCancel').classList.add('hidden');
    $('optionsField').classList.add('hidden');
  }
  $('qCancel').addEventListener('click', resetQuestionForm);

  $('questionForm').addEventListener('submit', guard(async e => {
    e.preventDefault();
    const body = {
      type: $('qType').value, prompt: $('qPrompt').value.trim(), section: $('qSection').value.trim(),
      mandatory: $('qMandatory').checked, displayOrder: Number($('qOrder').value || 0),
      options: $('qOptions').value.split('\n').map(s => s.trim()).filter(Boolean)
    };
    if (!body.prompt || !body.section) { toast('Question text and section are required.', true); return; }
    const id = $('qId').value;
    await api('/api/admin/questions' + (id ? '/' + id : ''), { method: id ? 'PUT' : 'POST', body });
    toast(id ? 'Question updated.' : 'Question added.');
    resetQuestionForm();
    loadQuestions();
  }));

  $('questionsTable').addEventListener('click', guard(async e => {
    const edit = e.target.dataset.edit;
    const toggle = e.target.dataset.toggle;
    if (edit) {
      const q = state.questions.find(x => x.id === Number(edit));
      $('qId').value = q.id;
      $('qPrompt').value = q.prompt;
      $('qType').value = q.type;
      $('qType').disabled = true;
      $('qSection').value = q.section;
      $('qOrder').value = q.displayOrder;
      $('qMandatory').checked = q.mandatory;
      $('qOptions').value = q.options.join('\n');
      $('optionsField').classList.toggle('hidden', q.type !== 'MULTIPLE_CHOICE');
      $('qFormTitle').textContent = 'Edit question';
      $('qSubmit').textContent = 'Save changes';
      $('qCancel').classList.remove('hidden');
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }
    if (toggle) {
      await api('/api/admin/questions/' + toggle + '/active?active=' + e.target.dataset.active, { method: 'PATCH' });
      loadQuestions();
    }
  }));

  /* ---------- Modules ---------- */
  async function loadModules() {
    state.modules = await api('/api/admin/modules');
    table('modulesTable', ['Code', 'Name', 'Level', ''], state.modules.map(m =>
      '<tr><td>' + esc(m.code) + '</td><td>' + esc(m.name) + '</td><td>' + m.level
      + '</td><td><button class="small secondary" data-edit="' + esc(m.code) + '">Edit</button></td></tr>'));
  }
  let editingModule = null;
  function resetModuleForm() {
    editingModule = null;
    $('moduleForm').reset();
    $('mCode').disabled = false;
    $('mSubmit').textContent = 'Add module';
    $('mCancel').classList.add('hidden');
  }
  $('mCancel').addEventListener('click', resetModuleForm);
  $('moduleForm').addEventListener('submit', guard(async e => {
    e.preventDefault();
    const body = { code: $('mCode').value.trim().toUpperCase(), name: $('mName').value.trim(), level: Number($('mLevel').value) };
    if (!body.code || !body.name) { toast('Code and name are required.', true); return; }
    await api('/api/admin/modules' + (editingModule ? '/' + encodeURIComponent(editingModule) : ''),
      { method: editingModule ? 'PUT' : 'POST', body });
    toast('Module saved.');
    resetModuleForm();
    loadModules();
  }));
  $('modulesTable').addEventListener('click', e => {
    const code = e.target.dataset.edit;
    if (!code) return;
    const m = state.modules.find(x => x.code === code);
    editingModule = code;
    $('mCode').value = m.code;
    $('mCode').disabled = true;
    $('mName').value = m.name;
    $('mLevel').value = m.level;
    $('mSubmit').textContent = 'Save changes';
    $('mCancel').classList.remove('hidden');
  });

  /* ---------- Lecturers ---------- */
  async function loadLecturers() {
    state.lecturers = await api('/api/admin/lecturers');
    table('lecturersTable', ['Name', 'Email', 'Department', 'Username', 'Portal login', ''], state.lecturers.map(l =>
      '<tr><td>' + esc(l.fullName) + '</td><td>' + esc(l.email) + '</td><td>' + esc(l.department || '-') + '</td><td>'
      + esc(l.username) + '</td><td>' + (l.portalLogin ? 'Yes' : 'No') + '</td><td><button class="small secondary" data-edit="'
      + l.id + '">Edit</button></td></tr>'));
  }
  function resetLecturerForm() {
    $('lecturerForm').reset();
    $('lId').value = '';
    $('lUser').disabled = false;
    $('lPass').disabled = false;
    $('lSubmit').textContent = 'Add lecturer';
    $('lCancel').classList.add('hidden');
  }
  $('lCancel').addEventListener('click', resetLecturerForm);
  $('lecturerForm').addEventListener('submit', guard(async e => {
    e.preventDefault();
    const body = { username: $('lUser').value.trim(), fullName: $('lName').value.trim(), email: $('lEmail').value.trim(),
      department: $('lDept').value.trim(), password: $('lPass').value };
    if (!body.username || !body.fullName || !body.email) { toast('Username, name and email are required.', true); return; }
    const id = $('lId').value;
    await api('/api/admin/lecturers' + (id ? '/' + id : ''), { method: id ? 'PUT' : 'POST', body });
    toast('Lecturer saved.');
    resetLecturerForm();
    loadLecturers();
  }));
  $('lecturersTable').addEventListener('click', e => {
    const id = e.target.dataset.edit;
    if (!id) return;
    const l = state.lecturers.find(x => x.id === Number(id));
    $('lId').value = l.id;
    $('lUser').value = l.username;
    $('lUser').disabled = true;
    $('lName').value = l.fullName;
    $('lEmail').value = l.email;
    $('lDept').value = l.department || '';
    $('lPass').disabled = true;
    $('lSubmit').textContent = 'Save changes';
    $('lCancel').classList.remove('hidden');
  });

  /* ---------- Semesters ---------- */
  async function loadSemesters() {
    state.semesters = await api('/api/admin/semesters');
    table('semestersTable', ['Name', 'Start', 'End'], state.semesters.map(s =>
      '<tr><td>' + esc(s.name) + '</td><td>' + esc(s.startDate) + '</td><td>' + esc(s.endDate) + '</td></tr>'));
  }
  $('semesterForm').addEventListener('submit', guard(async e => {
    e.preventDefault();
    const body = { name: $('semName').value.trim(), startDate: $('semStart').value, endDate: $('semEnd').value };
    if (!body.name || !body.startDate || !body.endDate) { toast('Fill in every field.', true); return; }
    await api('/api/admin/semesters', { method: 'POST', body });
    e.target.reset();
    toast('Semester added.');
    loadSemesters();
  }));

  /* ---------- Reports ---------- */
  async function loadReports() {
    const [reports, deliveries] = await Promise.all([api('/api/admin/reports'), api('/api/admin/deliveries')]);
    table('reportsTable', ['ID', 'Module', 'LIC', 'Semester', 'Responses', 'Score', 'Status', 'Dean / comment', 'Actions'],
      reports.map(r => '<tr><td>' + r.id + '</td><td>' + esc(r.moduleCode) + '</td><td>' + esc(r.lecturerName) + '</td><td>'
        + esc(r.semesterName) + '</td><td>' + r.responses + ' / ' + r.enrolment + '</td><td>' + fmt(r.overallScore) + '</td><td>'
        + badge(r.status) + '</td><td>' + esc(r.decidedBy || '-') + (r.deanComment ? '<br><em>' + esc(r.deanComment) + '</em>' : '')
        + '</td><td><a class="button small secondary" target="_blank" href="/api/reports/' + r.id + '/pdf">PDF</a> '
        + '<a class="button small secondary" target="_blank" href="/api/reports/' + r.id + '/html">HTML</a> '
        + (r.status === 'REJECTED' ? '<button class="small" data-resubmit="' + r.id + '">Regenerate and resubmit</button>' : '')
        + (r.status === 'APPROVED' ? '<button class="small secondary" data-email="' + r.id + '">Resend email</button>' : '')
        + '</td></tr>'), 'No reports yet. Reports appear when a session closes.');
    table('deliveriesTable', ['Report', 'Module', 'Recipient', 'Status', 'Attempts', 'Last attempt', 'Last error'],
      deliveries.map(d => '<tr><td>' + d.reportId + '</td><td>' + esc(d.moduleCode) + '</td><td>' + esc(d.recipient) + '</td><td>'
        + badge(d.status) + '</td><td>' + d.attempts + '</td><td>' + esc((d.lastAttemptAt || '').replace('T', ' ').slice(0, 16))
        + '</td><td>' + esc(d.lastError || '-') + '</td></tr>'), 'No emails sent yet.');
  }
  $('reportsTable').addEventListener('click', guard(async e => {
    if (e.target.dataset.resubmit) {
      await api('/api/admin/reports/' + e.target.dataset.resubmit + '/resubmit', { method: 'POST' });
      toast('Report regenerated and sent back to the Dean.');
      loadReports();
    }
    if (e.target.dataset.email) {
      const d = await api('/api/admin/reports/' + e.target.dataset.email + '/email', { method: 'POST' });
      toast('Email status: ' + d.status, d.status !== 'SENT');
      loadReports();
    }
  }));

  /* ---------- Audit ---------- */
  async function loadAudit() {
    const rows = await api('/api/admin/audit');
    table('auditTable', ['When', 'Who', 'Record', 'Action', 'From', 'To', 'Details'], rows.map(a =>
      '<tr><td>' + esc(a.timestamp.replace('T', ' ').slice(0, 19)) + '</td><td>' + esc(a.actor) + '</td><td>' + esc(a.entityType)
      + ' ' + esc(a.entityId) + '</td><td>' + esc(a.action) + '</td><td>' + esc(a.oldValue || '-') + '</td><td>'
      + esc(a.newValue || '-') + '</td><td>' + esc(a.details || '') + '</td></tr>'));
  }

  /* ---------- Start ---------- */
  // Deep links such as admin.html#sessions open a section directly.
  const start = loaders[window.location.hash.slice(1)] ? window.location.hash.slice(1) : 'dashboard';
  App.initStaffPage('ADMIN').then(me => { if (me) show(start); }).catch(err => toast(err.message, true));
})();
