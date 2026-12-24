// TENSIO landing — toggle ES/EN (textos e imágenes)
(function () {
  const btn = document.getElementById("langToggle");
  let lang = localStorage.getItem("tensio-lang") || "es";

  function apply() {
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
    apply();
  });

  apply();
})();
