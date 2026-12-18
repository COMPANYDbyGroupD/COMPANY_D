/* Shared helpers for all pages: API calls with CSRF, escaping, toasts, logout. */
'use strict';

const App = (() => {
  let csrf = null;

  /** Loads the CSRF token once (staff pages only). */
  async function loadCsrf() {
    if (csrf) return csrf;
    const res = await fetch('/api/csrf', { credentials: 'same-origin' });
    csrf = await res.json();
    return csrf;
  }

  /**
   * Calls the REST API and returns parsed JSON.
   * Throws an Error with .status and .fieldErrors when the server rejects the request.
   */
  async function api(url, options = {}) {
    const opts = { credentials: 'same-origin', headers: {}, ...options };
    const method = (opts.method || 'GET').toUpperCase();
    if (opts.body && typeof opts.body !== 'string') {
      opts.body = JSON.stringify(opts.body);
      opts.headers['Content-Type'] = 'application/json';
    }
    if (method !== 'GET' && !url.startsWith('/api/feedback/')) {
      const t = await loadCsrf();
      opts.headers[t.headerName] = t.token;
    }
    const res = await fetch(url, opts);
    if (res.status === 401) {
      window.location.href = '/login.html';
      throw new Error('Please log in.');
    }
    const text = await res.text();
    const data = text ? safeJson(text) : null;
    if (!res.ok) {
      const err = new Error((data && data.message) || ('Request failed (' + res.status + ')'));
      err.status = res.status;
      err.fieldErrors = (data && data.fieldErrors) || {};
      throw err;
    }
    return data;
  }

  function safeJson(text) {
    try { return JSON.parse(text); } catch (e) { return { message: text }; }
  }

  /** Escapes text before putting it into HTML. */
  function esc(value) {
    return String(value ?? '').replace(/[&<>"']/g, c => (
      { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  /** Shows a short message at the bottom of the screen. */
  function toast(message, isError = false) {
    let el = document.getElementById('toast');
    if (!el) {
      el = document.createElement('div');
      el.id = 'toast';
      el.setAttribute('role', 'status');
      document.body.appendChild(el);
    }
    el.textContent = message;
    el.className = isError ? 'error' : '';
    el.hidden = false;
    clearTimeout(el._t);
    el._t = setTimeout(() => { el.hidden = true; }, 4000);
  }

  /** Shows the logged-in user in the top bar and wires the logout button. */
  async function initStaffPage(expectedRole) {
    const me = await api('/api/me');
    if (expectedRole && me.role !== expectedRole) {
      window.location.href = '/login.html';
      return null;
    }
    const nameEl = document.getElementById('userName');
    if (nameEl) nameEl.textContent = me.fullName + ' (' + me.role + ')';
    const btn = document.getElementById('logoutBtn');
    if (btn) btn.addEventListener('click', logout);
    return me;
  }

  /** Logs out with a POST that carries the CSRF token. */
  async function logout() {
    const t = await loadCsrf();
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '/logout';
    const input = document.createElement('input');
    input.type = 'hidden';
    input.name = t.parameterName;
    input.value = t.token;
    form.appendChild(input);
    document.body.appendChild(form);
    form.submit();
  }

  function badge(status) {
    return '<span class="badge ' + esc(status) + '">' + esc(String(status || '-').replace('_', ' ')) + '</span>';
  }

  function fmt(n) {
    return n === null || n === undefined ? '-' : Number(n).toFixed(2);
  }

  return { api, esc, toast, initStaffPage, logout, loadCsrf, badge, fmt };
})();
