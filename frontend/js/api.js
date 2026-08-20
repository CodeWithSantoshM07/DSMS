/**
 * DSMS - shared frontend helpers.
 * Handles API calls, simple localStorage session state, alerts and
 * formatting helpers used by every page.
 */

// Base URL of the DSMS backend REST API.
const API_BASE = 'http://localhost:8080/api';

// Simple localStorage session helpers -------------------------------------
function setSession(type, data) {
  localStorage.setItem('dsms_' + type + '_session', JSON.stringify(data));
}

function getSession(type) {
  try {
    return JSON.parse(localStorage.getItem('dsms_' + type + '_session'));
  } catch (e) {
    return null;
  }
}

function clearSession(type) {
  localStorage.removeItem('dsms_' + type + '_session');
}

function isLoggedIn(type) {
  return getSession(type) !== null;
}

function logout(type) {
  clearSession(type);
  window.location.href = 'index.html';
}

// Generic fetch wrapper with error handling --------------------------------
async function apiFetch(path, options) {
  const opts = options || {};
  opts.headers = Object.assign({ Accept: 'application/json' }, opts.headers || {});

  const response = await fetch(API_BASE + path, opts);

  let data = null;
  const text = await response.text();
  if (text) {
    try {
      data = JSON.parse(text);
    } catch (e) {
      data = text;
    }
  }

  if (!response.ok) {
    let message = 'Request failed (' + response.status + ')';
    if (data) {
      if (data.message) message = data.message;
      else if (data.error) message = data.error + (data.fieldErrors ? ': ' + JSON.stringify(data.fieldErrors) : '');
    }
    const err = new Error(message);
    err.status = response.status;
    throw err;
  }
  return data;
}

/** Convenience helpers for common verbs. */
function apiGet(path) { return apiFetch(path); }

function apiPostJson(path, body) {
  return apiFetch(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
}

function apiPostForm(path, formData) {
  return apiFetch(path, { method: 'POST', body: formData });
}

// DOM / UI helpers ----------------------------------------------------------
/** Shows an inline alert element (#alertBox) with the given type/message. */
function showAlert(message, type) {
  const box = document.getElementById('alertBox');
  if (!box) return;
  box.className = 'alert show alert-' + (type || 'error');
  box.textContent = message;
}

function hideAlert() {
  const box = document.getElementById('alertBox');
  if (box) box.className = 'alert';
}

/** Disables a button while a request is in flight (shows a spinner). */
function setLoading(button, loading, label) {
  if (loading) {
    button.dataset.label = button.textContent;
    button.disabled = true;
    button.innerHTML = '<span class="spinner"></span> ' + (label || 'Please wait...');
  } else {
    button.disabled = false;
    button.textContent = button.dataset.label || button.textContent;
  }
}

/** Escape user-provided text before inserting into HTML. */
function escapeHtml(str) {
  if (str === null || str === undefined) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

/** Format a number as currency (e.g. ₹15,000.00). */
function formatMoney(value) {
  const n = Number(value || 0);
  return n.toLocaleString('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 });
}

/** Map an application/verification status to a CSS badge class. */
function statusBadge(status) {
  const s = String(status || '').toLowerCase();
  switch (s) {
    case 'pending': return '<span class="badge badge-pending">Pending</span>';
    case 'under_verification': return '<span class="badge badge-under-verification">Under Verification</span>';
    case 'approved': return '<span class="badge badge-approved">Approved</span>';
    case 'rejected': return '<span class="badge badge-rejected">Rejected</span>';
    case 'verified': return '<span class="badge badge-verified">Verified</span>';
    case 'eligible': return '<span class="badge badge-eligible">Eligible</span>';
    case 'not eligible': return '<span class="badge badge-not-eligible">Not Eligible</span>';
    default: return '<span class="badge badge-pending">' + escapeHtml(s) + '</span>';
  }
}

/** Navbar state helper: shows the appropriate nav on every page. */
function renderNavbar() {
  const nav = document.getElementById('navLinks');
  if (!nav) return;
  const student = getSession('student');
  const admin = getSession('admin');
  let html = '';

  if (student) {
    html += '<a href="student-dashboard.html">My Dashboard</a>';
    html += '<a href="#" class="nav-link-btn" onclick="return doLogout(\'student\')">Logout (' + escapeHtml(student.name) + ')</a>';
  } else if (admin) {
    html += '<a href="admin-dashboard.html">Admin Dashboard</a>';
    html += '<a href="reports.html">Reports</a>';
    html += '<a href="#" class="nav-link-btn" onclick="return doLogout(\'admin\')">Logout (' + escapeHtml(admin.name) + ')</a>';
  } else {
    html += '<a href="student-login.html">Student Login</a>';
    html += '<a href="admin-login.html">Admin Login</a>';
    html += '<a href="student-register.html" class="nav-link-btn">Register</a>';
  }
  nav.innerHTML = html;
}

function doLogout(type) {
  clearSession(type);
  window.location.href = 'index.html';
  return false;
}

/** Redirect to login if the expected session is missing. */
function requireSession(type) {
  if (!isLoggedIn(type)) {
    window.location.href = type === 'admin' ? 'admin-login.html' : 'student-login.html';
    return false;
  }
  return true;
}