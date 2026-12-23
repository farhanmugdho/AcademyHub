/**
 * Academy Hub - White / Dark Theme (web mirror of theme.java)
 * Java source of truth: theme.java
 *
 * Storage key: academyhub_theme_v1 ("light" | "dark")
 * Sets <html data-theme="..."> and class="theme-light" | "theme-dark"
 * and updates every [data-theme-toggle] button.
 */
(function () {
  'use strict';

  var STORAGE_KEY = 'academyhub_theme_v1'; // same key as theme.java
  var VALID = { light: true, dark: true };

  function get() {
    var saved = null;
    try { saved = localStorage.getItem(STORAGE_KEY); } catch (e) {}
    return VALID[saved] ? saved : 'light';
  }

  function set(mode) {
    var m = VALID[mode] ? mode : 'light';
    try { localStorage.setItem(STORAGE_KEY, m); } catch (e) {}
    apply(m);
    return m;
  }

  function toggle() {
    return set(get() === 'light' ? 'dark' : 'light');
  }

  function apply(mode) {
    var m = VALID[mode] ? mode : 'light';
    var root = document.documentElement;
    root.setAttribute('data-theme', m);
    root.classList.remove('theme-light', 'theme-dark');
    root.classList.add(m === 'dark' ? 'theme-dark' : 'theme-light');

    var buttons = document.querySelectorAll('[data-theme-toggle]');
    for (var i = 0; i < buttons.length; i++) {
      var btn = buttons[i];
      var isDark = m === 'dark';
      btn.setAttribute('aria-pressed', isDark ? 'true' : 'false');
      btn.setAttribute('title', isDark ? 'Switch to White theme' : 'Switch to Dark theme');
      var label = btn.querySelector('.theme-label');
      if (label) label.textContent = isDark ? 'Dark' : 'White';
    }
    return m;
  }

  // Apply immediately (before paint) to avoid a flash of the wrong theme.
  apply(get());

  function bind() {
    var buttons = document.querySelectorAll('[data-theme-toggle]');
    for (var i = 0; i < buttons.length; i++) {
      (function (btn) {
        if (btn.getAttribute('data-theme-bound') === 'true') return;
        btn.setAttribute('data-theme-bound', 'true');
        btn.addEventListener('click', function () {
          toggle();
        });
      })(buttons[i]);
    }
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', bind);
  } else {
    bind();
  }

  window.AcademyTheme = { get: get, set: set, toggle: toggle, apply: apply };
})();
