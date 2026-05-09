/* ============================================================
   SECUREME — GLOBAL JAVASCRIPT
   Interactions, animations, theme, scroll behaviors
   ============================================================ */

(function () {
  'use strict';

  /* ============================================================
     1. PAGE LOADER
     ============================================================ */
  function injectLoader() {
    const loader = document.createElement('div');
    loader.id = 'page-loader';
    loader.innerHTML = `
      <div class="loader-inner">
        <div class="loader-logo">Secure<strong>Me</strong></div>
        <div class="loader-bar">
          <div class="loader-bar-fill"></div>
        </div>
      </div>`;
    document.body.prepend(loader);
  }

  function dismissLoader() {
    const loader = document.getElementById('page-loader');
    if (!loader) return;
    // Use a short timeout so the loader is always removed,
    // even if earlier init functions throw errors.
    setTimeout(() => {
      loader.classList.add('loaded');
      setTimeout(() => loader.remove(), 600);
    }, 400);
  }

  /* ============================================================
     2. THEME TOGGLE
     ============================================================ */
  const THEME_KEY = 'secureme-theme';

  function getTheme() {
    return localStorage.getItem(THEME_KEY) ||
      (window.matchMedia('(prefers-color-scheme: light)').matches ? 'light' : 'dark');
  }

  function applyTheme(theme) {
    document.documentElement.setAttribute('data-theme', theme);
    localStorage.setItem(THEME_KEY, theme);
    document.querySelectorAll('.btn-theme-toggle').forEach(btn => {
      const icon = btn.querySelector('i');
      if (icon) {
        icon.className = theme === 'dark' ? 'bi bi-sun-fill' : 'bi bi-moon-stars-fill';
      }
      btn.setAttribute('aria-label', theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode');
    });
  }

  function toggleTheme() {
    const current = getTheme();
    const next = current === 'dark' ? 'light' : 'dark';
    // Flash overlay for smooth transition feel
    const flash = document.createElement('div');
    flash.style.cssText = `
      position:fixed; inset:0; background:${next === 'light' ? '#f4f2ff' : '#0a0a0f'};
      opacity:0; z-index:9998; pointer-events:none;
      transition: opacity 0.25s ease;
    `;
    document.body.appendChild(flash);
    requestAnimationFrame(() => {
      flash.style.opacity = '0.35';
      setTimeout(() => {
        applyTheme(next);
        flash.style.opacity = '0';
        setTimeout(() => flash.remove(), 300);
      }, 100);
    });
  }

  function injectThemeToggle() {
    // Add toggle button to navbar right side
    const navRight = document.querySelector('.navbar-nav.ms-auto');
    if (!navRight) return;
    const li = document.createElement('li');
    li.className = 'nav-item d-flex align-items-center';
    li.innerHTML = `
      <button class="btn-theme-toggle" id="themeToggleBtn" aria-label="Toggle theme">
        <i class="bi bi-sun-fill"></i>
      </button>`;
    navRight.prepend(li);
    li.querySelector('#themeToggleBtn').addEventListener('click', toggleTheme);
  }

  /* ============================================================
     3. NAVBAR SCROLL BEHAVIOR
     ============================================================ */
  function initNavbarScroll() {
    const navbar = document.querySelector('.secure-navbar');
    if (!navbar) return;

    let lastScroll = 0;
    let ticking = false;

    window.addEventListener('scroll', () => {
      if (!ticking) {
        requestAnimationFrame(() => {
          const scrollY = window.scrollY;
          if (scrollY > 50) {
            navbar.classList.add('scrolled');
          } else {
            navbar.classList.remove('scrolled');
          }
          lastScroll = scrollY;
          ticking = false;
        });
        ticking = true;
      }
    }, { passive: true });
  }

  /* ============================================================
     4. SCROLL REVEAL
     ============================================================ */
  function initScrollReveal() {
    const selectors = [
      '.reveal', '.reveal-left', '.reveal-right', '.reveal-scale', '.stagger-children',
      '.card', '.tool-card', '.topic-card', '.about-component-card',
      '.hero-stat-chip', '.philosophy-step', '.tech-badge', '.topic-pill',
      '.cta-card', '.ecosystem-platform-card', '.footer-ecosystem-card'
    ].join(', ');

    // Auto-add reveal class to major sections
    document.querySelectorAll('section > .container, .container > .row, .section-header').forEach(el => {
      if (!el.closest('#page-loader') && !el.classList.contains('reveal')) {
        el.classList.add('reveal');
      }
    });

    // Cards get stagger effect
    document.querySelectorAll('.row.g-4, .row.g-3').forEach(row => {
      if (!row.closest('#page-loader')) {
        row.classList.add('stagger-children');
      }
    });

    const observerOptions = {
      threshold: 0.08,
      rootMargin: '0px 0px -50px 0px'
    };

    const observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          entry.target.classList.add('visible');
          observer.unobserve(entry.target);
        }
      });
    }, observerOptions);

    document.querySelectorAll(selectors).forEach(el => {
      if (!el.closest('#page-loader')) {
        observer.observe(el);
      }
    });
  }

  /* ============================================================
     5. BUTTON RIPPLE EFFECT
     ============================================================ */
  function initRipple() {
    document.addEventListener('click', (e) => {
      const btn = e.target.closest('.btn');
      if (!btn) return;
      const rect = btn.getBoundingClientRect();
      const x = e.clientX - rect.left;
      const y = e.clientY - rect.top;
      const size = Math.max(rect.width, rect.height) * 2;

      const ripple = document.createElement('span');
      ripple.className = 'ripple';
      ripple.style.cssText = `
        width: ${size}px; height: ${size}px;
        left: ${x - size / 2}px; top: ${y - size / 2}px;
      `;
      btn.appendChild(ripple);
      setTimeout(() => ripple.remove(), 700);
    });
  }

  /* ============================================================
     6. ADMIN SIDEBAR TOGGLE
     ============================================================ */
  function initSidebar() {
    const toggleBtn = document.getElementById('sidebarToggle');
    const sidebar   = document.getElementById('adminSidebar');
    if (!toggleBtn || !sidebar) return;

    const SIDEBAR_KEY = 'secureme-sidebar';
    const collapsed = localStorage.getItem(SIDEBAR_KEY) === 'true';
    if (collapsed) sidebar.classList.add('collapsed');

    toggleBtn.addEventListener('click', () => {
      sidebar.classList.toggle('collapsed');
      localStorage.setItem(SIDEBAR_KEY, sidebar.classList.contains('collapsed'));
    });
  }

  /* ============================================================
     7. AUTO-DISMISS FLOATING ALERTS
     ============================================================ */
  function initAlerts() {
    document.querySelectorAll('.alert-floating').forEach((alert, i) => {
      setTimeout(() => {
        const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
        if (bsAlert) bsAlert.close();
      }, 5000 + i * 500);
    });
  }

  /* ============================================================
     8. SMOOTH SCROLL
     ============================================================ */
  function initSmoothScroll() {
    document.querySelectorAll('a[href^="#"]').forEach(link => {
      link.addEventListener('click', (e) => {
        const target = document.querySelector(link.getAttribute('href'));
        if (!target) return;
        e.preventDefault();
        target.scrollIntoView({ behavior: 'smooth', block: 'start' });
      });
    });
  }

  /* ============================================================
     9. CARD TILT EFFECT (subtle)
     ============================================================ */
  function initCardTilt() {
    document.querySelectorAll('.tool-card, .about-component-card').forEach(card => {
      card.addEventListener('mousemove', (e) => {
        const rect = card.getBoundingClientRect();
        const x = (e.clientX - rect.left) / rect.width  - 0.5;
        const y = (e.clientY - rect.top)  / rect.height - 0.5;
        card.style.transform = `
          translateY(-6px)
          rotateX(${-y * 5}deg)
          rotateY(${x * 5}deg)
        `;
      });
      card.addEventListener('mouseleave', () => {
        card.style.transform = '';
        card.style.transition = 'transform 0.4s ease';
        setTimeout(() => (card.style.transition = ''), 400);
      });
    });
  }

  /* ============================================================
     10. COUNTER ANIMATION
     ============================================================ */
  function animateCounter(el) {
    const target = parseInt(el.textContent.replace(/\D/g, ''), 10);
    if (isNaN(target) || target === 0) return;
    const suffix = el.textContent.replace(/[\d]/g, '');
    let current = 0;
    const step = target / 40;
    const timer = setInterval(() => {
      current = Math.min(current + step, target);
      el.textContent = Math.floor(current) + (suffix.includes('+') ? '+' : suffix.replace(/\s+/g, ' ').trim());
      if (current >= target) clearInterval(timer);
    }, 30);
  }

  function initCounters() {
    const statEls = document.querySelectorAll('.hero-stat-chip span, .about-visual .fw-bold.fs-4');
    if (!statEls.length) return;

    const obs = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          animateCounter(entry.target);
          obs.unobserve(entry.target);
        }
      });
    }, { threshold: 0.5 });

    statEls.forEach(el => obs.observe(el));
  }

  /* ============================================================
     11. CONFIRM DELETE MODAL HELPER
     ============================================================ */
  function initDeleteModal() {
    const modal = document.getElementById('confirmDeleteModal');
    if (!modal) return;

    modal.addEventListener('show.bs.modal', (e) => {
      const trigger = e.relatedTarget;
      if (!trigger) return;
      const itemId   = trigger.dataset.itemId   || '';
      const itemName = trigger.dataset.itemName || 'this item';

      const nameEl = modal.querySelector('#deleteItemName');
      const form   = modal.querySelector('#deleteForm');

      if (nameEl) nameEl.textContent = itemName;
      if (form && itemId) {
        form.action = form.action.replace(/\/\d+$/, '') + '/' + itemId;
      }
    });
  }

  /* ============================================================
     12. EXAMPLE URL BUTTONS (Link Checker)
     ============================================================ */
  function initExampleUrls() {
    document.querySelectorAll('.example-url').forEach(btn => {
      btn.addEventListener('click', () => {
        const input = document.querySelector('input[name="url"]');
        if (input) {
          input.value = btn.dataset.url;
          input.focus();
          // Trigger a brief flash on the input
          input.style.borderColor = 'var(--neon-cyan)';
          input.style.boxShadow = '0 0 0 3px rgba(0,212,255,0.2)';
          setTimeout(() => {
            input.style.borderColor = '';
            input.style.boxShadow = '';
          }, 800);
        }
      });
    });
  }

  /* ============================================================
     13. CHAR COUNTER (Email form)
     ============================================================ */
  function initCharCounter() {
    const textarea = document.getElementById('emailContent');
    const counter  = document.getElementById('charCount');
    if (!textarea || !counter) return;

    textarea.addEventListener('input', () => {
      const len = textarea.value.length;
      counter.textContent = len;
      counter.style.color = len < 20 ? 'var(--color-accent-red)' : 'var(--text-muted)';
    });
  }

  /* ============================================================
     14. NAVBAR MOBILE — CLOSE ON LINK CLICK
     ============================================================ */
  function initMobileNav() {
    const collapse = document.getElementById('mainNav');
    if (!collapse) return;
    collapse.querySelectorAll('.nav-link:not(.dropdown-toggle)').forEach(link => {
      link.addEventListener('click', () => {
        const bsCollapse = bootstrap.Collapse.getInstance(collapse);
        if (bsCollapse) bsCollapse.hide();
      });
    });
  }

  /* ============================================================
     15. HERO PARTICLE EFFECT
     ============================================================ */
  function initHeroParticles() {
    const hero = document.querySelector('.hero-section');
    if (!hero) return;

    const canvas = document.createElement('canvas');
    canvas.style.cssText = `
      position:absolute; inset:0; pointer-events:none; z-index:1; opacity:0.35;
    `;
    hero.appendChild(canvas);

    const ctx = canvas.getContext('2d');
    let W, H, particles;

    function resize() {
      W = canvas.width  = hero.offsetWidth;
      H = canvas.height = hero.offsetHeight;
    }

    function createParticles() {
      particles = Array.from({ length: 60 }, () => ({
        x: Math.random() * W,
        y: Math.random() * H,
        r: Math.random() * 1.5 + 0.5,
        dx: (Math.random() - 0.5) * 0.4,
        dy: (Math.random() - 0.5) * 0.4,
        alpha: Math.random() * 0.6 + 0.2,
        color: Math.random() > 0.5 ? '111,66,193' : '0,212,255'
      }));
    }

    function draw() {
      ctx.clearRect(0, 0, W, H);
      particles.forEach(p => {
        ctx.beginPath();
        ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
        ctx.fillStyle = `rgba(${p.color},${p.alpha})`;
        ctx.fill();

        p.x += p.dx;
        p.y += p.dy;

        if (p.x < 0 || p.x > W) p.dx *= -1;
        if (p.y < 0 || p.y > H) p.dy *= -1;
      });

      // Draw connecting lines between nearby particles
      for (let i = 0; i < particles.length; i++) {
        for (let j = i + 1; j < particles.length; j++) {
          const dx = particles[i].x - particles[j].x;
          const dy = particles[i].y - particles[j].y;
          const dist = Math.sqrt(dx * dx + dy * dy);
          if (dist < 100) {
            ctx.beginPath();
            ctx.moveTo(particles[i].x, particles[i].y);
            ctx.lineTo(particles[j].x, particles[j].y);
            ctx.strokeStyle = `rgba(111,66,193,${0.15 * (1 - dist / 100)})`;
            ctx.lineWidth = 0.5;
            ctx.stroke();
          }
        }
      }

      requestAnimationFrame(draw);
    }

    resize();
    createParticles();
    draw();

    window.addEventListener('resize', () => { resize(); createParticles(); }, { passive: true });
  }

  /* ============================================================
     16. ACTIVE NAV LINK (highlight current page)
     ============================================================ */
  function initActiveNav() {
    const path = window.location.pathname;
    document.querySelectorAll('.secure-navbar .nav-link').forEach(link => {
      const href = link.getAttribute('href') || '';
      if (href === path || (path !== '/' && href !== '/' && path.startsWith(href))) {
        link.classList.add('active');
      }
    });
  }

  /* ============================================================
     17. ANIMATED GRADIENT BORDER on focused inputs
     ============================================================ */
  function initInputFocus() {
    document.querySelectorAll('.form-control, .form-select').forEach(input => {
      input.addEventListener('focus', () => {
        input.closest('.input-group')?.classList.add('focused');
      });
      input.addEventListener('blur', () => {
        input.closest('.input-group')?.classList.remove('focused');
      });
    });
  }

  /* ============================================================
     18. SCORE CIRCLE ANIMATION
     ============================================================ */
  function initScoreCircle() {
    const circle = document.querySelector('.score-circle');
    if (!circle) return;
    const score = parseInt(circle.dataset.score || '0', 10);
    const colorMap = { STRONG: '#20c997', MEDIUM: '#ffc107', WEAK: '#dc3545' };
    const level = document.querySelector('.badge.fs-6')?.textContent?.trim();
    const color = colorMap[level] || '#9b6dff';
    circle.style.borderColor = color;
    circle.style.boxShadow = `0 0 30px ${color}55`;
  }

  /* ============================================================
     19. GLITCH EFFECT on brand logo (subtle, on hover)
     ============================================================ */
  function initLogoGlitch() {
    const brand = document.querySelector('.navbar-brand');
    if (!brand) return;

    brand.addEventListener('mouseenter', () => {
      brand.classList.add('glitch-active');
      setTimeout(() => brand.classList.remove('glitch-active'), 400);
    });
  }

  /* ============================================================
     20. PAGE TRANSITION
     ============================================================ */
  function initPageTransition() {
    const overlay = document.createElement('div');
    overlay.style.cssText = `
      position:fixed; inset:0; background:var(--bg-primary);
      z-index:9998; opacity:0; pointer-events:none;
      transition: opacity 0.3s ease;
    `;
    document.body.appendChild(overlay);

    document.querySelectorAll('a:not([href^="#"]):not([href^="javascript"]):not([target="_blank"])').forEach(link => {
      link.addEventListener('click', (e) => {
        const href = link.getAttribute('href');
        if (!href || href.startsWith('#') || href.startsWith('javascript') || e.ctrlKey || e.metaKey) return;
        e.preventDefault();
        overlay.style.opacity = '0.6';
        setTimeout(() => { window.location.href = href; }, 250);
      });
    });
  }

  /* ============================================================
     21. TYPING EFFECT for hero section
     ============================================================ */
  function initTypingEffect() {
    const el = document.querySelector('.hero-badge');
    if (!el) return;
    // Just add a blinking cursor vibe via CSS class
    el.style.borderRightColor = 'var(--neon-cyan)';
  }

  /* ============================================================
     INIT
     ============================================================ */
  function init() {
    // Inject loader first
    injectLoader();

    // Apply saved theme immediately
    applyTheme(getTheme());

    // DOM-ready tasks
    document.addEventListener('DOMContentLoaded', () => {
      // Wrap each init in try/catch so one failure never blocks dismissLoader
      const inits = [
        injectThemeToggle, initNavbarScroll, initSidebar, initAlerts,
        initSmoothScroll, initExampleUrls, initCharCounter, initMobileNav,
        initActiveNav, initDeleteModal, initInputFocus, initScoreCircle,
        initLogoGlitch, initRipple, initScrollReveal, initCardTilt,
        initCounters, initHeroParticles
      ];
      inits.forEach(fn => { try { fn(); } catch (e) { console.warn('[SecureMe] init error in ' + fn.name + ':', e); } });

      // Always dismiss the loader no matter what failed above
      dismissLoader();

      // initPageTransition removed: it created a stuck full-screen dark
      // overlay that blocked the page after any navigation click.
    });
  }

  init();

})();
