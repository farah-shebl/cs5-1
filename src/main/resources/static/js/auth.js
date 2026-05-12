/* ============================================================
   SECUREME — AUTH PAGE JAVASCRIPT
   Used by: login.html, register.html
   ============================================================ */

(function () {
  'use strict';

  /* ============================================================
     1. PASSWORD VISIBILITY TOGGLE — login page
     ============================================================ */
  function initPasswordToggle(inputId, toggleId, iconId) {
    const input  = document.getElementById(inputId);
    const toggle = document.getElementById(toggleId);
    const icon   = iconId ? document.getElementById(iconId) : toggle?.querySelector('i');
    if (!input || !toggle) return;

    toggle.addEventListener('click', () => {
      const isText = input.type === 'text';
      input.type = isText ? 'password' : 'text';
      if (icon) {
        icon.className = isText ? 'bi bi-eye' : 'bi bi-eye-slash';
      }
    });
  }

  // Login page toggle
  initPasswordToggle('password', 'togglePassword', 'togglePasswordIcon');

  // Register page toggles
  initPasswordToggle('regPassword', 'toggleRegPassword');

  /* ============================================================
     2. REGISTER — LIVE PASSWORD STRENGTH BAR
     ============================================================ */
  const regPassword = document.getElementById('regPassword');
  const strengthBar   = document.getElementById('strengthBar');
  const strengthLabel = document.getElementById('strengthLabel');

  if (regPassword && strengthBar) {
    regPassword.addEventListener('input', function () {
      const pwd = this.value;
      const result = evalPasswordStrength(pwd);

      strengthBar.style.width    = result.pct + '%';
      strengthBar.style.background = result.color
        ? `linear-gradient(90deg, ${result.color}88, ${result.color})`
        : 'transparent';

      if (strengthLabel) {
        strengthLabel.textContent = result.label;
        strengthLabel.style.color = result.color || 'var(--text-muted)';
      }
    });
  }

  function evalPasswordStrength(pwd) {
    if (!pwd) return { pct: 0, label: '', color: '' };

    let score = 0;
    if (pwd.length >= 8)  score += 20;
    if (pwd.length >= 12) score += 10;
    if (/[A-Z]/.test(pwd)) score += 15;
    if (/[a-z]/.test(pwd)) score += 15;
    if (/[0-9]/.test(pwd)) score += 15;
    if (/[^A-Za-z0-9]/.test(pwd)) score += 25;
    score = Math.min(score, 100);

    if (score < 30) return { pct: Math.max(score, 10), label: 'Too weak',  color: '#dc3545' };
    if (score < 55) return { pct: score, label: 'Weak',       color: '#fd7e14' };
    if (score < 75) return { pct: score, label: 'Fair',       color: '#ffc107' };
    if (score < 90) return { pct: score, label: 'Good',       color: '#20c997' };
    return              { pct: score, label: 'Strong',         color: '#20c997' };
  }

  /* ============================================================
     3. REGISTER — PASSWORD MATCH VALIDATION
     ============================================================ */
  const confirmPwd = document.getElementById('confirmPassword');
  if (regPassword && confirmPwd) {
    function validateMatch() {
      if (confirmPwd.value && regPassword.value !== confirmPwd.value) {
        confirmPwd.setCustomValidity('Passwords do not match.');
        confirmPwd.classList.add('is-invalid');
        confirmPwd.classList.remove('is-valid');
      } else {
        confirmPwd.setCustomValidity('');
        if (confirmPwd.value) {
          confirmPwd.classList.remove('is-invalid');
          confirmPwd.classList.add('is-valid');
        }
      }
    }
    confirmPwd.addEventListener('input', validateMatch);
    regPassword.addEventListener('input', validateMatch);
  }

  /* ============================================================
     4. BOOTSTRAP FORM VALIDATION (HTML5 native)
     ============================================================ */
  // document.querySelectorAll('.needs-validation').forEach(form => {
  //   form.addEventListener('submit', function (e) {
  //     if (!this.checkValidity()) {
  //       e.preventDefault();
  //       e.stopPropagation();
  //     }
  //     this.classList.add('was-validated');
  //   });
  // });

  /* ============================================================
     5. AUTO-FOCUS first empty input on auth forms
     ============================================================ */
  const firstInput = document.querySelector('.auth-form-box input:not([type="hidden"])');
  if (firstInput && !firstInput.value) {
    firstInput.focus();
  }

})();
