// TENSIO landing v2 — animaciones + toggle ES/EN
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
    btn.textContent = lang === "es" ? "EN" : "ES";
  }
  btn.addEventListener("click", () => {
    lang = lang === "es" ? "en" : "es";
    localStorage.setItem("tensio-lang", lang);
    applyLang();
  });
  applyLang();

  /* ---------- Reveal on scroll (con escalonado) ---------- */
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
          el.style.transitionDelay = Math.min(idx * 70, 420) + "ms";
          el.classList.add("visible");
          io.unobserve(el);
        }
      });
    },
    { threshold: 0.12, rootMargin: "0px 0px -40px 0px" }
  );
  reveals.forEach((el) => io.observe(el));

  /* ---------- Contadores del hero ---------- */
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
          el.textContent = Math.round(target * (1 - Math.pow(1 - p, 3)));
          if (p < 1) requestAnimationFrame(tick);
        })(t0);
        cio.unobserve(el);
      });
    },
    { threshold: 0.5 }
  );
  counters.forEach((el) => cio.observe(el));

  /* ---------- Barra de progreso + nav compacta ---------- */
  const progress = document.getElementById("progress");
  const header = document.getElementById("header");
  const onScroll = () => {
    const h = document.documentElement;
    const max = h.scrollHeight - h.clientHeight;
    progress.style.width = (max > 0 ? (h.scrollTop / max) * 100 : 0) + "%";
    header.classList.toggle("scrolled", h.scrollTop > 24);
  };
  window.addEventListener("scroll", onScroll, { passive: true });
  onScroll();

  /* ---------- Marquee: duplicar contenido para bucle continuo ---------- */
  const marquee = document.getElementById("marquee");
  if (marquee) marquee.innerHTML += marquee.innerHTML;
})();
