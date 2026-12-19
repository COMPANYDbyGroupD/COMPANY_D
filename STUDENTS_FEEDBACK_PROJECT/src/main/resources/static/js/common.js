/* Shared helpers for all pages: API calls, escaping, toasts, logout.
   Branch: feature/d1-student-ui (Gehara) */
'use strict';

const App = (() => {
  /**
   * Calls the Java server and returns the JSON answer.
   * The body is sent as a normal HTML form (name=value&name=value), which the servlets read
   * with request.getParameter(). Lists are sent as the same name many times.
   * Throws an Error with .status and .fieldErrors when the server says no.
   */
  async function api(url, options = {}) {
    let method = (options.method || 'GET').toUpperCase();
    if (method === 'PUT' || method === 'PATCH') method = 'POST'; // our servlets use POST for every change
    const opts = { method, credentials: 'same-origin', headers: {} };
    if (options.body) {
      const form = new URLSearchParams();
      Object.entries(options.body).forEach(([name, value]) => {
        if (value === null || value === undefined) return;
        if (Array.isArray(value)) value.forEach(v => form.append(name, v));
        else form.append(name, value);
      });
      opts.body = form;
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

  /** Logs out with a POST form (the server then shows the login page). */
  function logout() {
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '/logout';
    document.body.appendChild(form);
    form.submit();
  }

  function badge(status) {
    return '<span class="badge ' + esc(status) + '">' + esc(String(status || '-').replace('_', ' ')) + '</span>';
  }

  function fmt(n) {
    return n === null || n === undefined ? '-' : Number(n).toFixed(2);
  }

  return { api, esc, toast, initStaffPage, logout, badge, fmt };
})();
