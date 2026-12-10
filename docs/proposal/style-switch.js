(function () {
  "use strict";

  var KEY = "spire-ui-style";
  var MODE_H1 = "h1";
  var MODE_EDGE = "edge";
  var forced = new URLSearchParams(location.search).get("style");
  var mode = MODE_H1;

  try {
    mode = localStorage.getItem(KEY) || MODE_H1;
  } catch (e) {
    mode = MODE_H1;
  }
  if (forced === MODE_H1 || forced === MODE_EDGE) {
    mode = forced;
  }

  function setHTML(el, key, html) {
    if (!el) return;
    if (el.dataset[key] === undefined) el.dataset[key] = el.innerHTML;
    el.innerHTML = html;
  }

  function restoreHTML(el, key) {
    if (el && el.dataset[key] !== undefined) el.innerHTML = el.dataset[key];
  }

  function applyEdgeData() {
    // Hero: fake terminal/seed/run -> real archive metadata.
    var railDims = document.querySelectorAll(".rail.top .dim");
    if (railDims[0]) setHTML(railDims[0], "efRail0", "MAIN DIRECTORY");
    if (railDims[1]) setHTML(railDims[1], "efRail1", "ARCHIVE // 2026.12.09");

    var meta = document.querySelectorAll(".meta > span");
    if (meta.length >= 3) {
      setHTML(meta[1], "efMeta1", "FLOOR <b>15</b>");
      setHTML(meta[2], "efMeta2", "GOLD <b>248</b>");
    }

    // Combat: real enemy count, consistent floor.
    var stats = document.querySelectorAll(".stats > div");
    for (var i = 0; i < stats.length; i++) {
      var label = stats[i].querySelector("span");
      if (label && label.textContent.trim() === "FLOOR") {
        var b = stats[i].querySelector("b");
        if (b) { setHTML(b, "efFloor", "15"); }
      }
    }
    var threat = document.querySelector(".threat");
    if (threat) setHTML(threat, "efThreat", "ENEMIES <b>03</b>");
    var log = document.querySelector(".combat-log");
    if (log) {
      var lines = log.querySelectorAll("div");
      for (var j = 0; j < lines.length; j++) {
        if (lines[j].textContent.indexOf("威胁等级") !== -1) {
          setHTML(lines[j], "efLog" + j, "&gt; 敌人数量 03");
        }
      }
    }

    // Map: replace seed/integrity/threat with real counts.
    var mapStats = document.querySelectorAll(".top-stats > div");
    if (mapStats.length >= 3) {
      setHTML(mapStats[2], "efMapStat2", "<span>ROOMS</span><b>28</b>");
    }
    var mapStatus = document.querySelectorAll(".top-status > span");
    if (mapStatus[0]) setHTML(mapStatus[0], "efMapStatus0", "VISITED <b>11 / 28</b>");
    if (mapStatus[1]) setHTML(mapStatus[1], "efMapStatus1", "ELITES <b>03</b>");

    // Shop: price index -> actual gold.
    var sm = document.querySelectorAll(".sm-cell");
    if (sm.length >= 4) {
      setHTML(sm[3], "efSm3", "<span>GOLD</span><b>248 G</b>");
    }
  }

  function restoreData() {
    document.querySelectorAll("[data-ef-rail0],[data-ef-rail1],[data-ef-meta1],[data-ef-meta2],[data-ef-floor],[data-ef-threat],[data-ef-mapstat2],[data-ef-mapstatus0],[data-ef-mapstatus1],[data-ef-sm3]").forEach(function (el) {
      ["efRail0","efRail1","efMeta1","efMeta2","efFloor","efThreat","efMapStat2","efMapStatus0","efMapStatus1","efSm3"].forEach(function (k) {
        restoreHTML(el, k);
      });
    });
    var logLines = document.querySelectorAll(".combat-log div");
    logLines.forEach(function (el) {
      Object.keys(el.dataset).forEach(function (k) {
        if (k.indexOf("efLog") === 0) restoreHTML(el, k);
      });
    });
  }

  function ensureStyle() {
    var link = document.getElementById("ef-style");
    if (mode === MODE_EDGE) {
      document.body.classList.add("ef");
      if (!link) {
        link = document.createElement("link");
        link.id = "ef-style";
        link.rel = "stylesheet";
        link.href = "ef.css?v=1";
        document.head.appendChild(link);
      }
      applyEdgeData();
    } else {
      document.body.classList.remove("ef");
      if (link) link.remove();
      restoreData();
    }
  }

  var btn;

  function updateLabel() {
    if (!btn) return;
    btn.textContent = "STYLE // " + (mode === MODE_EDGE ? "EDGE" : "H1");
    btn.title = mode === MODE_EDGE ? "切换回档案原版" : "切换为工业切角版";
  }

  function toggle() {
    mode = mode === MODE_EDGE ? MODE_H1 : MODE_EDGE;
    try { localStorage.setItem(KEY, mode); } catch (e) { /* ignore */ }
    ensureStyle();
    updateLabel();
  }

  function mount() {
    var target = document.querySelector(".proto-controls")
      || document.querySelector(".map-controls")
      || document.querySelector(".shop-controls")
      || document.querySelector(".rail.bottom");
    btn = document.createElement("button");
    btn.type = "button";
    btn.className = "style-btn";
    btn.addEventListener("click", toggle);
    if (target) {
      if (target.classList.contains("proto-controls")
        || target.classList.contains("map-controls")
        || target.classList.contains("shop-controls")) {
        target.appendChild(btn);
      } else {
        var spacer = target.querySelector(".spacer");
        if (spacer) target.insertBefore(btn, spacer);
        else target.insertBefore(btn, target.lastElementChild);
      }
    } else {
      btn.style.position = "fixed";
      btn.style.right = "14px";
      btn.style.bottom = "14px";
      btn.style.zIndex = "100";
      document.body.appendChild(btn);
    }
    updateLabel();
  }

  var css = document.createElement("style");
  css.textContent = ".style-btn{background:rgba(5,8,12,.82);color:#b9c8d6;border:1px solid rgba(160,190,215,.25);padding:6px 9px;font:600 8px 'Saira','Oswald',sans-serif;letter-spacing:.12em;cursor:pointer;clip-path:polygon(0 0,100% 0,100% calc(100% - 7px),calc(100% - 7px) 100%,0 100%);}.style-btn:hover{color:#fff;border-color:#e90000;}body.ef .barcode,body.ef .coords{display:none;}";
  document.head.appendChild(css);

  ensureStyle();
  mount();
})();
