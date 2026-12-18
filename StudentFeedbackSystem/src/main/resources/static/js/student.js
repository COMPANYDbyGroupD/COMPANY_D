/* Student feedback form (FR1-FR6). Builds the form from the session's questions. */
'use strict';

(() => {
  const token = new URLSearchParams(window.location.search).get('s');
  const RATING_TEXT = { 1: 'Very poor', 2: 'Poor', 3: 'Average', 4: 'Good', 5: 'Excellent' };
  let questions = [];

  const $ = id => document.getElementById(id);

  function showPageError(message) {
    $('loading').classList.add('hidden');
    $('pageError').textContent = message;
    $('pageError').classList.remove('hidden');
  }

  async function load() {
    if (!token) {
      showPageError('This link is missing its session code. Please scan the QR code again.');
      return;
    }
    try {
      const form = await App.api('/api/feedback/sessions/' + encodeURIComponent(token));
      if (!form.open) {
        showPageError('Feedback for ' + form.moduleCode + ' ' + form.moduleName + ' is not open at the moment.');
        return;
      }
      questions = form.questions;
      $('moduleTitle').textContent = form.moduleCode + ' - ' + form.moduleName;
      $('moduleMeta').textContent = 'Lecturer in Charge: ' + form.lecturerName + ' | ' + form.semesterName
        + ' | Closes ' + form.closeDate;
      render();
      $('loading').classList.add('hidden');
      $('feedbackForm').classList.remove('hidden');
    } catch (e) {
      showPageError(e.status === 404 ? 'This feedback link is not valid.' : e.message);
    }
  }

  function render() {
    const box = $('questions');
    let html = '';
    let section = null;
    questions.forEach((q, i) => {
      if (q.section !== section) {
        section = q.section;
        html += '<h2 class="section-title">' + App.esc(section) + '</h2>';
      }
      const num = i + 1;
      const req = q.mandatory ? ' <span class="required">*</span>' : ' <span class="muted">(optional)</span>';
      html += '<fieldset class="question" id="q' + q.id + '" data-id="' + q.id + '">'
        + '<legend class="prompt">' + num + '. ' + App.esc(q.prompt) + req + '</legend>';
      if (q.type === 'RATING') {
        html += '<div class="scale">';
        for (let r = 1; r <= 5; r++) {
          html += '<label><input type="radio" name="q' + q.id + '" value="' + r + '">'
            + '<span class="num">' + r + '</span><span class="txt">' + RATING_TEXT[r] + '</span></label>';
        }
        html += '</div>';
      } else if (q.type === 'MULTIPLE_CHOICE') {
        html += '<div class="options">';
        q.options.forEach(o => {
          html += '<label><input type="radio" name="q' + q.id + '" value="' + App.esc(o) + '">'
            + App.esc(o) + '</label>';
        });
        html += '</div>';
      } else {
        html += '<textarea name="q' + q.id + '" maxlength="1000" aria-label="' + App.esc(q.prompt) + '"'
          + ' placeholder="Your comment (no names please)"></textarea>';
      }
      html += '<div class="error-text hidden"></div></fieldset>';
    });
    box.innerHTML = html;
    box.addEventListener('change', updateProgress);
    box.addEventListener('input', updateProgress);
  }

  function valueOf(q) {
    if (q.type === 'TEXT') {
      const t = document.querySelector('textarea[name="q' + q.id + '"]').value.trim();
      return t || null;
    }
    const checked = document.querySelector('input[name="q' + q.id + '"]:checked');
    return checked ? checked.value : null;
  }

  function updateProgress() {
    const required = questions.filter(q => q.mandatory);
    const done = required.filter(q => valueOf(q) !== null).length;
    $('progressBar').style.width = (required.length ? (100 * done / required.length) : 100) + '%';
  }

  function setError(q, message) {
    const fs = $('q' + q.id);
    const err = fs.querySelector('.error-text');
    fs.classList.toggle('invalid', !!message);
    err.textContent = message || '';
    err.classList.toggle('hidden', !message);
  }

  function validate() {
    let first = null;
    const code = $('accessCode').value.trim();
    $('codeField').classList.toggle('invalid', !code);
    $('codeError').textContent = code ? '' : 'Enter the access code from your slip.';
    $('codeError').classList.toggle('hidden', !!code);
    if (!code) first = $('accessCode');
    questions.forEach(q => {
      const missing = q.mandatory && valueOf(q) === null;
      setError(q, missing ? 'This question is required.' : '');
      if (missing && !first) first = $('q' + q.id);
    });
    if (first) {
      first.scrollIntoView({ behavior: 'smooth', block: 'center' });
      return false;
    }
    return true;
  }

  async function submit(e) {
    e.preventDefault();
    $('formError').classList.add('hidden');
    if (!validate()) {
      $('formError').textContent = 'Please answer all required questions (marked *).';
      $('formError').classList.remove('hidden');
      return;
    }
    const answers = questions.map(q => {
      const v = valueOf(q);
      return {
        questionId: q.id,
        rating: q.type === 'RATING' && v ? Number(v) : null,
        option: q.type === 'MULTIPLE_CHOICE' ? v : null,
        text: q.type === 'TEXT' ? v : null
      };
    });
    const btn = $('submitBtn');
    btn.disabled = true;
    btn.textContent = 'Submitting...';
    try {
      await App.api('/api/feedback/sessions/' + encodeURIComponent(token), {
        method: 'POST',
        body: { accessCode: $('accessCode').value.trim(), answers }
      });
      window.location.replace('/confirmation.html');
    } catch (err) {
      Object.entries(err.fieldErrors || {}).forEach(([id, msg]) => {
        const q = questions.find(x => String(x.id) === id);
        if (q) setError(q, msg);
      });
      if (err.status === 400 || err.status === 409) {
        if (/code/i.test(err.message)) {
          $('codeField').classList.add('invalid');
          $('codeError').textContent = err.message;
          $('codeError').classList.remove('hidden');
        }
      }
      $('formError').textContent = err.message;
      $('formError').classList.remove('hidden');
      $('formError').scrollIntoView({ behavior: 'smooth', block: 'center' });
      btn.disabled = false;
      btn.textContent = 'Submit feedback';
    }
  }

  $('feedbackForm').addEventListener('submit', submit);
  load();
})();
