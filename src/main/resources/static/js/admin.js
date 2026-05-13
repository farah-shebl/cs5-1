/* ============================================================
   SECUREME — ADMIN PANEL JAVASCRIPT
   Used by: layouts/admin.html (all admin pages)
   ============================================================ */

(function () {
  'use strict';

  /* ============================================================
     1. SIDEBAR TOGGLE — persistent with localStorage
     ============================================================ */
  const SIDEBAR_KEY = 'secureme-admin-sidebar';

  const toggleBtn = document.getElementById('sidebarToggle');
  const sidebar   = document.getElementById('adminSidebar');
  const topbar    = document.querySelector('.admin-topbar');
  const mainArea  = document.querySelector('.admin-main');

  function applySidebarState(collapsed) {
    if (!sidebar) return;
    if (collapsed) {
      sidebar.classList.add('collapsed');
      if (topbar) topbar.style.left = '0';
      if (mainArea) mainArea.style.marginLeft = '0';
    } else {
      sidebar.classList.remove('collapsed');
      if (topbar) topbar.style.left = '250px';
      if (mainArea) mainArea.style.marginLeft = '250px';
    }
    localStorage.setItem(SIDEBAR_KEY, collapsed ? '1' : '0');
  }

  // Restore state on load
  // BUG FIX: localStorage returns null on first visit → null === '1' is false
  // so savedCollapsed was false (correct), BUT applySidebarState(false) was still
  // called which wrote '0' to localStorage AND set inline styles — causing a
  // flash/race on load. Now: only apply a saved state if one actually exists.
  // On desktop with no saved state → sidebar stays visible (CSS default).
  // On mobile → always start collapsed.
  const saved = localStorage.getItem(SIDEBAR_KEY);

  // BUG FIX: also clear any stale '1' (collapsed) saved from a previous
  // buggy session so the sidebar isn't permanently hidden on desktop.
  if (window.innerWidth >= 992 && saved === '1') {
    localStorage.removeItem(SIDEBAR_KEY);
  }

  if (window.innerWidth >= 992) {
    if (saved !== null && saved !== '1') {
      applySidebarState(false);
    }
    // No saved state or was collapsed → leave CSS default (sidebar visible)
  } else {
    applySidebarState(true);
  }

  if (toggleBtn) {
    toggleBtn.addEventListener('click', () => {
      const isCollapsed = sidebar?.classList.contains('collapsed');
      applySidebarState(!isCollapsed);

      // Mobile: add overlay
      if (window.innerWidth < 992) {
        if (isCollapsed) {
          sidebar?.classList.add('mobile-open');
          createOverlay();
        } else {
          sidebar?.classList.remove('mobile-open');
          removeOverlay();
        }
      }
    });
  }

  // Mobile overlay
  function createOverlay() {
    if (document.getElementById('sidebarOverlay')) return;
    const overlay = document.createElement('div');
    overlay.id = 'sidebarOverlay';
    overlay.style.cssText =
      'position:fixed;inset:0;background:rgba(0,0,0,0.5);z-index:199;backdrop-filter:blur(2px);';
    overlay.addEventListener('click', () => {
      applySidebarState(true);
      sidebar?.classList.remove('mobile-open');
      removeOverlay();
    });
    document.body.appendChild(overlay);
  }

  function removeOverlay() {
    document.getElementById('sidebarOverlay')?.remove();
  }

  /* ============================================================
     2. DELETE MODAL — wire up dynamic item name and form action
     ============================================================ */
  const deleteModal = document.getElementById('confirmDeleteModal');
  if (deleteModal) {
    deleteModal.addEventListener('show.bs.modal', (e) => {
      const trigger = e.relatedTarget;
      if (!trigger) return;

      const itemName  = trigger.dataset.itemName  || 'this item';
      const deleteUrl = trigger.dataset.deleteUrl || '';

      const nameEl = deleteModal.querySelector('#deleteItemName');
      const form   = deleteModal.querySelector('#deleteForm');

      if (nameEl) nameEl.textContent = itemName;
      if (form && deleteUrl) form.action = deleteUrl;
    });
  }

  /* ============================================================
     3. TABLE SEARCH HIGHLIGHT
     (client-side highlight for the users search results)
     ============================================================ */
  function highlightSearch() {
    const searchInput = document.querySelector('input[name="q"]');
    if (!searchInput || !searchInput.value) return;

    const query = searchInput.value.trim().toLowerCase();
    if (!query) return;

    document.querySelectorAll('tbody td').forEach(td => {
      const text = td.textContent;
      const lower = text.toLowerCase();
      if (lower.includes(query)) {
        const regex = new RegExp(`(${query})`, 'gi');
        td.innerHTML = td.innerHTML.replace(regex, '<mark>$1</mark>');
      }
    });
  }

  highlightSearch();

  /* ============================================================
     4. ANIMATED NUMBER COUNTERS on admin stat cards
     ============================================================ */
  document.querySelectorAll('.admin-stat-card .fw-bold.fs-3').forEach(el => {
    const target = parseInt(el.textContent.replace(/\D/g, ''), 10);
    if (!target || isNaN(target)) return;

    const suffix = el.textContent.replace(/[\d,]/g, '').trim();
    let current = 0;
    const step = Math.ceil(target / 30);
    const timer = setInterval(() => {
      current = Math.min(current + step, target);
      el.textContent = current.toLocaleString() + (suffix || '');
      if (current >= target) clearInterval(timer);
    }, 30);
  });

  /* ============================================================
     5. FORM VALIDATION for admin content form
     ============================================================ */
  document.querySelectorAll('.needs-validation').forEach(form => {
    form.addEventListener('submit', (e) => {
      if (!form.checkValidity()) {
        e.preventDefault();
        e.stopPropagation();
      }
      form.classList.add('was-validated');
    });
  });

  /* ============================================================
     6. AUTO-EXPAND textarea for content body
     ============================================================ */
  const contentBody = document.getElementById('contentBody');
  if (contentBody) {
    contentBody.addEventListener('input', function () {
      this.style.height = 'auto';
      this.style.height = Math.max(280, this.scrollHeight) + 'px';
    });
  }

  /* ============================================================
     7. ROLE PROMOTION CONFIRM
     ============================================================ */
  document.querySelectorAll('form[action*="/role"]').forEach(form => {
    form.addEventListener('submit', (e) => {
      const btn   = form.querySelector('[type="submit"]');
      const title = btn?.getAttribute('title') || 'Change role?';
      if (!confirm(title + '\nAre you sure?')) {
        e.preventDefault();
      }
    });
  });

})();
