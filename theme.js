"use strict";
(function () {
  const root = document.documentElement;
  const themeToggle = document.getElementById("themeToggle");
  const accentSelect = document.getElementById("accentSelect");

  // Theme initialization
  const storedTheme = localStorage.getItem("theme");
  const systemPrefersDark = window.matchMedia("(prefers-color-scheme: dark)");
  let theme = storedTheme || (systemPrefersDark.matches ? "dark" : "light");
  root.setAttribute("data-theme", theme);
  if (themeToggle) themeToggle.checked = theme === "light";

  // Persist and react to changes
  themeToggle?.addEventListener("change", () => {
    theme = themeToggle.checked ? "light" : "dark";
    root.setAttribute("data-theme", theme);
    localStorage.setItem("theme", theme);
  });

  systemPrefersDark.addEventListener("change", (e) => {
    // Only auto-update if user hasn't explicitly chosen
    if (!localStorage.getItem("theme")) {
      const next = e.matches ? "dark" : "light";
      root.setAttribute("data-theme", next);
      if (themeToggle) themeToggle.checked = next === "light";
    }
  });

  // Accent initialization
  const storedAccent = localStorage.getItem("accent");
  const defaultAccent = root.getAttribute("data-accent") || "violet";
  let accent = storedAccent || defaultAccent;
  root.setAttribute("data-accent", accent);
  if (accentSelect) accentSelect.value = accent;

  accentSelect?.addEventListener("change", () => {
    accent = accentSelect.value;
    root.setAttribute("data-accent", accent);
    localStorage.setItem("accent", accent);
  });

  // Sync across tabs
  window.addEventListener("storage", (evt) => {
    if (evt.key === "theme" && evt.newValue) {
      root.setAttribute("data-theme", evt.newValue);
      if (themeToggle) themeToggle.checked = evt.newValue === "light";
    }
    if (evt.key === "accent" && evt.newValue) {
      root.setAttribute("data-accent", evt.newValue);
      if (accentSelect) accentSelect.value = evt.newValue;
    }
  });
})();
