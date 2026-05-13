/* ============================================================
   SECUREME — EMAIL SCAM DETECTOR TOOL JS
   ============================================================ */

(function () {
  'use strict';

  /* ── Character counter ── */
  const textarea = document.getElementById('emailContent');
  const counter  = document.getElementById('charCount');

  if (textarea && counter) {
    const update = () => {
      const len = textarea.value.length;
      counter.textContent = len;
      counter.style.color = len < 20 ? '#dc3545' : 'var(--text-muted)';
    };
    textarea.addEventListener('input', update);
    update();
  }

  /* ── Submit animation ── */
  const form = document.querySelector('form[action*="email"]');
  if (form) {
    form.addEventListener('submit', (e) => {
      const txt = textarea?.value.trim() || '';
      if (txt.length < 20) {
        e.preventDefault();
        textarea.style.borderColor = '#dc3545';
        textarea.style.boxShadow = '0 0 0 3px rgba(220,53,69,0.2)';
        setTimeout(() => {
          textarea.style.borderColor = '';
          textarea.style.boxShadow = '';
        }, 1500);
        return;
      }
      const btn = form.querySelector('[type="submit"]');
      if (btn) {
        btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Analyzing...';
        btn.disabled = true;
      }
    });
  }

  /* ── FIX: Re-enable button on browser back/forward cache restore.
        When user hits browser Back after submitting, bfcache restores the
        DOM with the button still disabled=true and showing "Analyzing...".
        pageshow fires on bfcache restore (e.persisted === true) — reset it. ── */
  window.addEventListener('pageshow', (e) => {
    if (e.persisted) {
      const btn = form && form.querySelector('[type="submit"]');
      if (btn) {
        btn.innerHTML = '<i class="bi bi-search me-2"></i>Scan Email';
        btn.disabled = false;
      }
    }
  });

})();
