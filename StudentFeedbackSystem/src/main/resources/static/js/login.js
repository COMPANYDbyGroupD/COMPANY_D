/* Staff login: fills the CSRF token, validates fields, shows login errors. */
'use strict';

(async () => {
  const form = document.getElementById('loginForm');
  const msg = document.getElementById('msg');
  const params = new URLSearchParams(window.location.search);

  if (params.has('error')) {
    msg.textContent = 'Incorrect username or password.';
    msg.className = 'alert error';
  } else if (params.has('logout')) {
    msg.textContent = 'You have been logged out.';
    msg.className = 'alert success';
  }

  try {
    const t = await App.loadCsrf();
    const field = document.getElementById('csrf');
    field.name = t.parameterName;
    field.value = t.token;
  } catch (e) {
    msg.textContent = 'Cannot reach the server. Please try again.';
    msg.className = 'alert error';
  }

  document.getElementById('togglePw').addEventListener('click', e => {
    const pw = document.getElementById('password');
    const show = pw.type === 'password';
    pw.type = show ? 'text' : 'password';
    e.target.textContent = show ? 'Hide' : 'Show';
    e.target.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
  });

  form.addEventListener('submit', e => {
    let ok = true;
    ['username', 'password'].forEach(id => {
      const input = document.getElementById(id);
      const fieldEl = input.closest('.field');
      const empty = !input.value.trim();
      fieldEl.classList.toggle('invalid', empty);
      fieldEl.querySelector('.error-text').classList.toggle('hidden', !empty);
      if (empty) ok = false;
    });
    if (!ok) e.preventDefault();
    else document.getElementById('loginBtn').disabled = true;
  });
})();
