/* ============================================================
   SECUREME — LINK CHECKER TOOL JS
   ============================================================ */

(function () {
  'use strict';

  /* ── Example URL buttons ── */
  document.querySelectorAll('.example-url').forEach(btn => {
    btn.addEventListener('click', () => {
      const input = document.getElementById('urlInput');
      if (!input) return;
      input.value = btn.dataset.url;
      input.focus();
      // Animate
      input.classList.add('is-valid');
      setTimeout(() => input.classList.remove('is-valid'), 1000);
    });
  });

  /* ── URL auto-prefix ── */
  const urlInput = document.getElementById('urlInput');
  if (urlInput) {
    urlInput.addEventListener('blur', () => {
      let val = urlInput.value.trim();
      if (val && !val.startsWith('http://') && !val.startsWith('https://')) {
        urlInput.value = 'https://' + val;
      }
    });
  }

  /* ── Scan animation on submit ── */
  const form = document.querySelector('form[action*="link"]');
  if (form) {
    form.addEventListener('submit', () => {
      const btn = form.querySelector('[type="submit"]');
      if (btn) {
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Scanning...';
        btn.disabled = true;
      }
    });
  }

})();
