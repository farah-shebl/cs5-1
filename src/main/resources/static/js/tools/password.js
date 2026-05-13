/* ============================================================
   SECUREME — PASSWORD ANALYZER TOOL JS
   ============================================================ */

(function () {
  'use strict';

  /* ── Elements ── */
  const input      = document.getElementById('passwordInput');
  const toggleBtn  = document.getElementById('togglePwd');
  const toggleIcon = document.getElementById('togglePwdIcon');
  const strengthBar   = document.getElementById('liveStrengthBar');
  const strengthLabel = document.getElementById('liveStrengthLabel');
  const lengthDisplay = document.getElementById('pwdLength');

  const CRIT = {
    length: document.getElementById('crit-length'),
    upper:  document.getElementById('crit-upper'),
    lower:  document.getElementById('crit-lower'),
    number: document.getElementById('crit-number'),
    symbol: document.getElementById('crit-symbol'),
  };

  if (!input) return;

  /* ── Password visibility toggle ── */
  if (toggleBtn) {
    toggleBtn.addEventListener('click', () => {
      const isText = input.type === 'text';
      input.type = isText ? 'password' : 'text';
      toggleIcon.className = isText ? 'bi bi-eye' : 'bi bi-eye-slash';
    });
  }

  /* ── Strength evaluation ── */
  function evalStrength(pwd) {
    const checks = {
      length: pwd.length >= 8,
      upper:  /[A-Z]/.test(pwd),
      lower:  /[a-z]/.test(pwd),
      number: /[0-9]/.test(pwd),
      symbol: /[^A-Za-z0-9]/.test(pwd),
    };

    const passed = Object.values(checks).filter(Boolean).length;
    let score = 0;

    if (pwd.length >= 8)  score += 20;
    if (pwd.length >= 12) score += 10;
    if (pwd.length >= 16) score += 10;

    if (checks.upper)  score += 15;
    if (checks.lower)  score += 15;
    if (checks.number) score += 15;
    if (checks.symbol) score += 15;

    if (passed >= 4) score = Math.min(score + 10, 100);
    if (passed === 5 && pwd.length >= 12) score = Math.min(score + 5, 100);

    let label, color, barWidth;
    if (pwd.length === 0) {
      label = ''; color = ''; barWidth = 0;
    } else if (score < 40) {
      label = 'Weak';   color = '#dc3545'; barWidth = Math.max(score, 15);
    } else if (score < 70) {
      label = 'Fair';   color = '#fd7e14'; barWidth = score;
    } else if (score < 85) {
      label = 'Good';   color = '#ffc107'; barWidth = score;
    } else {
      label = 'Strong'; color = '#20c997'; barWidth = score;
    }

    return { checks, score, label, color, barWidth };
  }

  /* ── Update UI ── */
  function updateUI(pwd) {
    const { checks, label, color, barWidth } = evalStrength(pwd);

    if (lengthDisplay) lengthDisplay.textContent = pwd.length;

    if (strengthBar) {
      strengthBar.style.width = barWidth + '%';
      strengthBar.style.background = color
        ? `linear-gradient(90deg, ${color}99, ${color})`
        : 'transparent';
    }

    if (strengthLabel) {
      strengthLabel.textContent = label;
      strengthLabel.style.color = color || 'var(--text-muted)';
    }

    Object.entries(checks).forEach(([key, met]) => {
      const el = CRIT[key];
      if (!el) return;
      const icon = el.querySelector('i');
      if (met) {
        el.classList.add('met');
        if (icon) icon.className = 'bi bi-check-circle-fill text-success me-2';
      } else {
        el.classList.remove('met');
        if (icon) icon.className = 'bi bi-circle text-muted me-2';
      }
    });
  }

  /* ── Live input ── */
  input.addEventListener('input', () => updateUI(input.value));

  /* ── Init with existing value (after POST) ── */
  if (input.value) updateUI(input.value);

  /* ── FIX 1: Submit spinner — password tool had NO loading feedback at all.
        User clicked Analyze and nothing happened visually while waiting for
        Java → Python round-trip. Now shows a spinner + disables button. ── */
  const form = document.getElementById('passwordForm');
  if (form) {
    form.addEventListener('submit', () => {
      const btn = form.querySelector('[type="submit"]');
      if (btn) {
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Analyzing...';
        btn.disabled = true;
      }
    });
  }

  /* ── FIX 2: Re-enable button on browser back/forward cache restore.
        Without this, if the user presses the browser Back button after
        submitting, the button stays permanently disabled (bfcache restores
        the DOM snapshot including disabled=true). ── */
  window.addEventListener('pageshow', (e) => {
    if (e.persisted) {
      const btn = form && form.querySelector('[type="submit"]');
      if (btn) {
        btn.innerHTML = '<i class="bi bi-search me-2"></i>Analyze Password';
        btn.disabled = false;
      }
    }
  });

})();
