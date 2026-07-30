/*
 * Appearance / theme switcher (Work Orders WO-02, WO-03)
 * REQ-CTUTTB-002
 *
 * Reads the available themes from theme/themes.json and drives the document's
 * [data-theme] attribute. Selecting a theme applies it immediately with no page
 * reload (AC-CTUTTB-002.2) and persists the choice to localStorage as a
 * fast-path cache (per the theme ADR). Switching to another theme reverts the
 * previous theme's styling because every rule reads var(--color-*) (AC-002.3).
 */
(function () {
  "use strict";

  var STORAGE_KEY = "lms.theme";
  var CONFIG_URL = "../theme/themes.json";

  function applyTheme(id) {
    document.documentElement.setAttribute("data-theme", id);
    try { localStorage.setItem(STORAGE_KEY, id); } catch (e) { /* private mode */ }
    var sel = document.querySelector(".appearance-select");
    if (sel && sel.value !== id) sel.value = id;
  }

  function storedTheme() {
    try { return localStorage.getItem(STORAGE_KEY); } catch (e) { return null; }
  }

  function populate(select, config) {
    select.innerHTML = "";
    config.themes
      .filter(function (t) { return t.selectable; })
      .forEach(function (t) {
        var opt = document.createElement("option");
        opt.value = t.id;
        opt.textContent = t.name;      // e.g. "Blue & White" (AC-CTUTTB-002.1)
        select.appendChild(opt);
      });
  }

  function init() {
    var select = document.querySelector(".appearance-select");
    fetch(CONFIG_URL)
      .then(function (r) { return r.json(); })
      .then(function (config) {
        var initial = storedTheme() || config.default || config.active;
        if (select) {
          populate(select, config);
          select.value = initial;
          select.addEventListener("change", function () { applyTheme(select.value); });
        }
        applyTheme(initial);
      })
      .catch(function () {
        // Config unreachable (e.g. opened via file://): fall back to the default.
        applyTheme(storedTheme() || "blue-white");
      });
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
