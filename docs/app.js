// TENSIO landing v3 — animaciones, contadores en vivo, toggle ES/EN
(function () {
  "use strict";

  /* ---------- Idioma (textos e imágenes) ---------- */
  const btn = document.getElementById("langToggle");
  let lang = localStorage.getItem("tensio-lang") || "es";

  function applyLang() {
    document.documentElement.lang = lang;
    document.querySelectorAll("[data-es][data-en]").forEach((el) => {
      el.textContent = el.getAttribute("data-" + lang);
    });
    document.querySelectorAll("img[data-src-es]").forEach((img) => {
      img.src = img.getAttribute("data-src-" + lang);
    });
    document.querySelectorAll("audio[data-src-es]").forEach((audio) => {
      const was = !audio.paused;
      audio.src = audio.getAttribute("data-src-" + lang);
      if (was) audio.play().catch(() => {});
    });
    btn.textContent = lang === "es" ? "EN" : "ES";
  }
  btn.addEventListener("click", () => {
    lang = lang === "es" ? "en" : "es";
    localStorage.setItem("tensio-lang", lang);
    applyLang();
  });
  applyLang();

  /* ---------- Reveal on scroll (escalonado, 70ms) ---------- */
  const reveals = document.querySelectorAll(".reveal");
  const io = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          const el = entry.target;
          const siblings = Array.from(el.parentElement.children).filter((c) =>
            c.classList.contains("reveal")
          );
          const idx = Math.max(0, siblings.indexOf(el));
          el.style.transitionDelay = Math.min(idx * 80, 400) + "ms";
          el.classList.add("visible");
          io.unobserve(el);
        }
      });
    },
    { threshold: 0.15, rootMargin: "0px 0px -40px 0px" }
  );
  reveals.forEach((el) => io.observe(el));

  /* ---------- Contadores animados ---------- */
  const counters = document.querySelectorAll("[data-count]");
  const cio = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return;
        const el = entry.target;
        const target = parseInt(el.getAttribute("data-count"), 10) || 0;
        const dur = 1100;
        const t0 = performance.now();
        (function tick(now) {
          const p = Math.min(1, (now - t0) / dur);
          el.textContent = Math.round(target * (1 - Math.pow(1 - p, 3))).toLocaleString();
          if (p < 1) requestAnimationFrame(tick);
        })(t0);
        cio.unobserve(el);
      });
    },
    { threshold: 0.5 }
  );
  counters.forEach((el) => cio.observe(el));

  /* ---------- Contadores REALES en vivo (API de GitHub) ---------- */
  const fmt = (n) => n.toLocaleString();
  const dlEl = document.getElementById("statDownloads");
  const starEl = document.getElementById("statStars");

  fetch("https://api.github.com/repos/erickemj-ctrl/tensio-battery-monitor/releases")
    .then((r) => (r.ok ? r.json() : Promise.reject()))
    .then((releases) => {
      const total = (Array.isArray(releases) ? releases : [])
        .flatMap((rel) => rel.assets || [])
        .reduce((sum, a) => sum + (a.download_count || 0), 0);
      if (dlEl) dlEl.textContent = fmt(total);
    })
    .catch(() => {
      // Fallback: badge shields.io (dato oficial de GitHub, renderizado como imagen)
      if (dlEl)
        dlEl.innerHTML =
          '<img src="https://img.shields.io/github/downloads/erickemj-ctrl/tensio-battery-monitor/total?color=f2ca81&labelColor=282d30" alt="Descargas totales" height="28" />';
    });

  fetch("https://api.github.com/repos/erickemj-ctrl/tensio-battery-monitor")
    .then((r) => (r.ok ? r.json() : Promise.reject()))
    .then((repo) => {
      if (starEl) starEl.textContent = fmt(repo.stargazers_count || 0);
    })
    .catch(() => {
      if (starEl)
        starEl.innerHTML =
          '<img src="https://img.shields.io/github/stars/erickemj-ctrl/tensio-battery-monitor?color=f2ca81&labelColor=282d30&style=flat" alt="Estrellas en GitHub" height="28" />';
    });

  /* ---------- Barra de progreso + nav compacta + sticky download ---------- */
  const progress = document.getElementById("progress");
  const header = document.getElementById("header");
  const sticky = document.getElementById("stickyDl");
  const onScroll = () => {
    const h = document.documentElement;
    const max = h.scrollHeight - h.clientHeight;
    progress.style.width = (max > 0 ? (h.scrollTop / max) * 100 : 0) + "%";
    header.classList.toggle("scrolled", h.scrollTop > 24);
    if (sticky) sticky.classList.toggle("show", h.scrollTop > 700);
  };
  window.addEventListener("scroll", onScroll, { passive: true });
  onScroll();

  /* ---------- Copiar SHA-256 ---------- */
  const copyBtn = document.getElementById("copySha");
  if (copyBtn) {
    copyBtn.addEventListener("click", () => {
      const sha = document.getElementById("shaValue").textContent.trim();
      const done = () => {
        const t = copyBtn.textContent;
        copyBtn.textContent = "✓";
        setTimeout(() => (copyBtn.textContent = t), 1400);
      };
      if (navigator.clipboard && navigator.clipboard.writeText) {
        navigator.clipboard.writeText(sha).then(done, done);
      } else {
        const ta = document.createElement("textarea");
        ta.value = sha;
        document.body.appendChild(ta);
        ta.select();
        try { document.execCommand("copy"); } catch (e) { /* noop */ }
        document.body.removeChild(ta);
        done();
      }
    });
  }

  /* ---------- Voces: Sarah / James (un solo reproductor activo) ---------- */
  const players = {};
  function setVoiceState(id, playing) {
    const btn = document.querySelector('[data-voice="' + id + '"]');
    const card = document.getElementById("card-" + id);
    if (btn) btn.textContent = playing ? "⏸" : "▶";
    if (card) card.classList.toggle("playing", playing);
  }
  document.querySelectorAll("[data-voice]").forEach((btn) => {
    const id = btn.getAttribute("data-voice");
    const audio = document.getElementById("voice-" + id);
    if (!audio) return;
    players[id] = audio;
    btn.addEventListener("click", () => {
      Object.keys(players).forEach((k) => {
        if (k !== id && !players[k].paused) {
          players[k].pause();
          players[k].currentTime = 0;
          setVoiceState(k, false);
        }
      });
      if (audio.paused) {
        audio.play().then(() => setVoiceState(id, true)).catch(() => {});
      } else {
        audio.pause();
        audio.currentTime = 0;
        setVoiceState(id, false);
      }
    });
    audio.addEventListener("ended", () => setVoiceState(id, false));
    audio.addEventListener("pause", () => {
      if (audio.currentTime === 0 || audio.ended) setVoiceState(id, false);
    });
  });

  /* ---------- Galería: pestañas esferas / animaciones ---------- */
  document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.addEventListener("click", () => {
      document.querySelectorAll(".tab-btn").forEach((b) => b.classList.remove("active"));
      btn.classList.add("active");
      document.querySelectorAll(".tab-panel").forEach((p) => p.classList.add("hidden"));
      const panel = document.getElementById("tab-" + btn.getAttribute("data-tab"));
      if (panel) panel.classList.remove("hidden");
    });
  });

  /* ---------- Marquee: duplicar contenido para bucle continuo ---------- */
  const marquee = document.getElementById("marquee");
  if (marquee) marquee.innerHTML += marquee.innerHTML;
})();

/* ===== Carrusel fondos AMOLED ===== */
(function () {
  const root = document.getElementById("wpCarousel");
  if (!root) return;
  const track = root.querySelector(".wp-track");
  const slides = Array.from(track.children);
  const dotsWrap = document.getElementById("wpDots");
  let i = 0, timer = null;

  slides.forEach((_, n) => {
    const b = document.createElement("button");
    b.className = "wp-dot" + (n === 0 ? " active" : "");
    b.type = "button";
    b.setAttribute("aria-label", "Fondo " + (n + 1));
    b.addEventListener("click", () => { go(n); restart(); });
    dotsWrap.appendChild(b);
  });
  const dots = Array.from(dotsWrap.children);

  function go(n) {
    i = (n + slides.length) % slides.length;
    track.style.transform = "translateX(" + (-i * 100) + "%)";
    dots.forEach((d, k) => d.classList.toggle("active", k === i));
  }
  function restart() {
    if (timer) clearInterval(timer);
    timer = setInterval(() => go(i + 1), 7000);
  }

  root.querySelector(".wp-prev").addEventListener("click", () => { go(i - 1); restart(); });
  root.querySelector(".wp-next").addEventListener("click", () => { go(i + 1); restart(); });
  root.addEventListener("mouseenter", () => { if (timer) clearInterval(timer); });
  root.addEventListener("mouseleave", restart);

  // arrastre tactil
  let x0 = null;
  root.addEventListener("touchstart", (e) => { x0 = e.touches[0].clientX; }, { passive: true });
  root.addEventListener("touchend", (e) => {
    if (x0 === null) return;
    const dx = e.changedTouches[0].clientX - x0;
    if (Math.abs(dx) > 40) { go(i + (dx < 0 ? 1 : -1)); restart(); }
    x0 = null;
  });

  restart();
})();
