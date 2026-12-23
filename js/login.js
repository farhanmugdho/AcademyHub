/**
 * Login page logic - mirrors login.java (Academy Hub JavaFX login).
 * SOURCE OF TRUTH: login.java (Java). This JS mirrors its behavior for the web/Vercel deployment.
 *
 * Accounts (from login.java):
 *   admin/Admin123 (Administrator), coach/Coach123 (Coach),
 *   player/Player123 (Player), parent/Parent123 (Parent)
 * Lockout: 5 failed attempts => locked 5 minutes.
 */
(function () {
  'use strict';

  var ACCOUNTS = {
    admin:  { password: 'Admin123',  role: 'Administrator' },
    coach:  { password: 'Coach123',  role: 'Coach' },
    player: { password: 'Player123', role: 'Player' },
    parent: { password: 'Parent123', role: 'Parent' }
  };

  var MAX_ATTEMPTS = 5;
  var LOCK_MINUTES = 5;
  var STORAGE_KEY = 'academyhub_login_v1';

  function loadState() {
    try { return JSON.parse(localStorage.getItem(STORAGE_KEY)) || {}; } catch (e) { return {}; }
  }
  function saveState(s) {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(s)); } catch (e) {}
  }
  function getSession() { return loadState().session || null; }
  function setSession(session) { var s = loadState(); s.session = session; saveState(s); }
  function clearSession() { var s = loadState(); s.session = null; saveState(s); }

  function failedAttempts() { return loadState().failedAttempts || {}; }
  function lockedUntil() { return loadState().lockedUntil || {}; }
  function setFailed(username, count) { var s = loadState(); s.failedAttempts = s.failedAttempts || {}; s.failedAttempts[username] = count; saveState(s); }
  function clearFailed(username) { var s = loadState(); if (s.failedAttempts) delete s.failedAttempts[username]; saveState(s); }
  function setLocked(username, untilIso) { var s = loadState(); s.lockedUntil = s.lockedUntil || {}; s.lockedUntil[username] = untilIso; saveState(s); }
  function clearLocked(username) { var s = loadState(); if (s.lockedUntil) delete s.lockedUntil[username]; saveState(s); }

  function logActivity(username, action) {
    // mirrors Login.logActivity
    var ts = new Date().toISOString();
    console.log(ts + ' | ' + username + ' | ' + action);
  }

  function authenticate(username, password, role) {
    // mirrors Login.authenticate
    var acc = ACCOUNTS[username];
    if (!acc) return false;
    return acc.password === password && acc.role === role;
  }

  function showError(el, msg) {
    if (!el) return;
    el.textContent = msg;
    el.className = 'login-message login-message-error';
  }
  function clearMessage(el) {
    if (!el) return;
    el.textContent = '';
    el.className = 'login-message';
  }

  function showApp(session) {
    var loginScreen = document.getElementById('loginScreen');
    var appRoot = document.getElementById('appRoot');
    var userChip = document.getElementById('userChip');
    var nameEl = document.getElementById('userChipName');
    var roleEl = document.getElementById('userChipRole');

    // If this is the standalone login page (no app root), go to main app.
    if (!appRoot) {
      window.location.href = '/index.html';
      return;
    }

    if (loginScreen) loginScreen.style.display = 'none';
    appRoot.style.display = '';
    appRoot.removeAttribute('aria-hidden');
    if (userChip) userChip.style.display = '';
    if (nameEl) nameEl.textContent = session.username;
    if (roleEl) roleEl.textContent = session.role;
    document.title = 'Academy Hub | ' + session.role;
  }

  function showLogin() {
    var loginScreen = document.getElementById('loginScreen');
    var appRoot = document.getElementById('appRoot');
    var userChip = document.getElementById('userChip');
    if (loginScreen) loginScreen.style.display = '';
    if (appRoot) { appRoot.style.display = 'none'; appRoot.setAttribute('aria-hidden', 'true'); }
    if (userChip) userChip.style.display = 'none';
    document.title = 'Academy Hub | Login';
  }

  function openDashboard(username, role) {
    // mirrors Login.openDashboard (transitions to dashboard)
    var session = { username: username, role: role, loginAt: new Date().toISOString() };
    setSession(session);
    showApp(session);
  }

  document.addEventListener('DOMContentLoaded', function () {
    var form = document.getElementById('loginForm');
    var role = document.getElementById('loginRole');
    var username = document.getElementById('loginUsername');
    var password = document.getElementById('loginPassword');
    var showPw = document.getElementById('loginShowPassword');
    var message = document.getElementById('loginMessage');
    var logoutBtn = document.getElementById('logoutBtn');

    // Restore session
    var session = getSession();
    var hasApp = !!document.getElementById('appRoot');
    if (session && session.username && session.role) {
      if (hasApp) {
        showApp(session);
      } else {
        // standalone login page but already logged in -> go to app
        window.location.href = '/index.html';
        return;
      }
    } else {
      if (hasApp) showLogin();
      // standalone login page: leave visible
    }

    if (showPw && password) {
      showPw.addEventListener('change', function () {
        password.type = showPw.checked ? 'text' : 'password';
      });
    }

    if (logoutBtn) {
      logoutBtn.addEventListener('click', function () {
        var s = getSession();
        if (s) logActivity(s.username, 'LOGOUT');
        clearSession();
        if (form) form.reset();
        if (password) password.type = 'password';
        if (showPw) showPw.checked = false;
        clearMessage(message);
        showLogin();
      });
    }

    if (!form) return;
    form.addEventListener('submit', function (e) {
      e.preventDefault();
      clearMessage(message);

      var user = (username.value || '').trim();
      var pass = password.value || '';
      var selectedRole = role.value || '';

      // mirrors: if empty -> "Complete all fields."
      if (!user || !pass || !selectedRole) {
        showError(message, 'Complete all fields.');
        return;
      }

      // lock check
      var locks = lockedUntil();
      var lockTime = locks[user];
      if (lockTime) {
        var lockDate = new Date(lockTime);
        if (new Date() < lockDate) {
          showError(message, 'Account temporarily locked.');
          return;
        }
        clearLocked(user);
        clearFailed(user);
      }

      if (authenticate(user, pass, selectedRole)) {
        clearFailed(user);
        logActivity(user, 'LOGIN SUCCESS');
        openDashboard(user, selectedRole);
        if (form) form.reset();
        if (password) password.type = 'password';
        if (showPw) showPw.checked = false;
      } else {
        var fails = failedAttempts();
        var attempts = (fails[user] || 0) + 1;
        setFailed(user, attempts);
        logActivity(user, 'LOGIN FAILED');

        if (attempts >= MAX_ATTEMPTS) {
          var until = new Date(Date.now() + LOCK_MINUTES * 60 * 1000).toISOString();
          setLocked(user, until);
          showError(message, 'Account locked for 5 minutes.');
        } else {
          showError(message, 'Invalid credentials. Remaining attempts: ' + (MAX_ATTEMPTS - attempts));
        }
        password.value = '';
      }
    });
  });
})();
