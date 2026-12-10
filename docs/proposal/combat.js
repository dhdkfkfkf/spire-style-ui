(function () {
  "use strict";

  var RATIOS = {
    "169": { w: 1920, h: 1080, label: "16:9" },
    "1610": { w: 1920, h: 1200, label: "16:10" },
    "219": { w: 2560, h: 1080, label: "21:9" }
  };
  var current = "169";

  var screen = document.getElementById("screen");
  var safe = document.getElementById("safeArea");
  var ratioBtn = document.getElementById("ratioBtn");
  var safeToggle = document.getElementById("safeToggle");

  function updateSafe(r) {
    var s = Math.min(r.w / 1920, r.h / 1080);
    var w = 1920 * s;
    var h = 1080 * s;
    safe.style.left = ((r.w - w) / 2) + "px";
    safe.style.top = ((r.h - h) / 2) + "px";
    safe.style.width = w + "px";
    safe.style.height = h + "px";
  }

  function layout() {
    var r = RATIOS[current];
    screen.style.width = r.w + "px";
    screen.style.height = r.h + "px";
    var s = Math.min(window.innerWidth / r.w, window.innerHeight / r.h);
    screen.style.transform = "scale(" + s + ")";
    updateSafe(r);
  }

  function cycleRatio() {
    current = current === "169" ? "1610" : "169";
    ratioBtn.textContent = "RATIO " + RATIOS[current].label;
    layout();
  }

  ratioBtn.addEventListener("click", cycleRatio);
  safeToggle.addEventListener("click", function () {
    safe.classList.toggle("show");
    safeToggle.classList.toggle("on");
  });
  window.addEventListener("resize", layout);
  layout();

  /* ---------- combat log ---------- */

  var combatLog = document.getElementById("combatLog");
  function log(text) {
    var line = document.createElement("div");
    line.textContent = "> " + text;
    combatLog.appendChild(line);
    while (combatLog.children.length > 5) {
      combatLog.removeChild(combatLog.firstChild);
    }
  }

  /* ---------- energy + cards ---------- */

  var energy = 3;
  var energyEl = document.getElementById("energy");
  var energyNum = energyEl.querySelector("b");
  var cards = Array.prototype.slice.call(document.querySelectorAll(".card"));

  function updateEnergy() {
    energyNum.textContent = String(energy);
    energyEl.style.borderColor = energy > 0 ? "var(--red)" : "#3a3f47";
    energyEl.classList.toggle("empty", energy <= 0);
  }

  cards.forEach(function (card) {
    card.addEventListener("click", function () {
      if (card.classList.contains("played")) return;
      var cost = parseInt(card.dataset.cost, 10) || 0;
      var name = card.dataset.name || "卡牌";
      if (cost > energy) {
        log("能量不足 // " + name + " 需要 " + cost);
        return;
      }
      energy -= cost;
      updateEnergy();
      log("打出 " + name + " // -" + cost + " 能量");
      card.classList.add("played");
      playFx(name);
      window.setTimeout(function () {
        card.style.display = "none";
      }, 260);
    });
  });

  var player = document.getElementById("player");

  function fxPositionTo(el, text, color) {
    var br = battlefield.getBoundingClientRect();
    var er = el.getBoundingClientRect();
    var scale = screen.getBoundingClientRect().width / screen.offsetWidth;
    var cx = (er.left - br.left) / scale + er.width / (2 * scale);
    var cy = (er.top - br.top) / scale + er.height * 0.35 / scale;
    var d = document.createElement("div");
    d.className = "dmg";
    d.textContent = text;
    d.style.left = cx + "px";
    d.style.top = cy + "px";
    d.style.color = color;
    battlefield.appendChild(d);
    window.setTimeout(function () { d.remove(); }, 950);
  }

  function playFx(name) {
    if (!locked && enemies.length) {
      // default to the first enemy for attack feedback
    }
    if (name === "打击") fxPositionTo(locked || enemies[0], "-6", "var(--red)");
    if (name === "重击") fxPositionTo(locked || enemies[0], "-14", "var(--red)");
    if (name === "防御") fxPositionTo(player, "+5", "var(--cyan)");
    if (name === "燃烧") fxPositionTo(player, "+2", "var(--gold)");
    if (name === "壁垒") fxPositionTo(player, "BLOCK", "var(--cyan)");
  }

  /* ---------- hover preview / tooltips ---------- */

  var previewWrap = document.getElementById("previewWrap");
  var cardPreview = document.getElementById("cardPreview");
  var hoverTip = document.getElementById("hoverTip");
  var tipKind = document.getElementById("tipKind");
  var tipName = document.getElementById("tipName");
  var tipRarity = document.getElementById("tipRarity");
  var tipDesc = document.getElementById("tipDesc");
  var tipFlavor = document.getElementById("tipFlavor");

  function screenScale() {
    return screen.getBoundingClientRect().width / screen.offsetWidth;
  }

  function showPreview(card) {
    var kind = card.classList.contains("attack") ? "attack" :
               card.classList.contains("skill") ? "skill" : "power";
    cardPreview.className = "card preview-card " + kind;
    cardPreview.innerHTML = card.innerHTML;

    var sr = screen.getBoundingClientRect();
    var cr = card.getBoundingClientRect();
    var scale = screenScale();
    var x = (cr.left - sr.left) / scale + cr.width / (2 * scale) - 132;
    var y = (cr.top - sr.top) / scale - 400;
    x = Math.max(20, Math.min(screen.offsetWidth - 284, x));
    y = Math.max(20, y);
    previewWrap.style.left = x + "px";
    previewWrap.style.top = y + "px";
    previewWrap.classList.add("show");
  }

  function hidePreview() {
    previewWrap.classList.remove("show");
  }

  cards.forEach(function (card) {
    card.addEventListener("mouseenter", function () { showPreview(card); });
    card.addEventListener("mouseleave", hidePreview);
  });

  function showTip(kind, el) {
    tipKind.textContent = kind;
    tipName.textContent = el.dataset.name || "?";
    tipRarity.textContent = el.dataset.rarity || "";
    tipDesc.textContent = el.dataset.desc || "";
    tipFlavor.textContent = el.dataset.flavor || "";

    var sr = screen.getBoundingClientRect();
    var er = el.getBoundingClientRect();
    var scale = screenScale();
    var x, y;
    if (kind.indexOf("POTION") === 0) {
      x = (er.left - sr.left) / scale + er.width / (2 * scale) - 160;
      y = (er.bottom - sr.top) / scale + 12;
    } else {
      x = (er.left - sr.left) / scale + er.width / scale + 10;
      y = (er.top - sr.top) / scale + 4;
      if (x + 340 > screen.offsetWidth - 20) {
        x = (er.left - sr.left) / scale - 340;
      }
    }
    x = Math.max(20, Math.min(screen.offsetWidth - 340, x));
    y = Math.max(20, Math.min(screen.offsetHeight - 280, y));
    hoverTip.style.left = x + "px";
    hoverTip.style.top = y + "px";
    hoverTip.classList.add("show");
  }

  function hideTip() {
    hoverTip.classList.remove("show");
  }

  Array.prototype.slice.call(document.querySelectorAll(".relic")).forEach(function (el) {
    el.addEventListener("mouseenter", function () { showTip("RELIC // 遗物", el); });
    el.addEventListener("mouseleave", hideTip);
  });
  Array.prototype.slice.call(document.querySelectorAll(".slot")).forEach(function (el) {
    el.addEventListener("mouseenter", function () { showTip("POTION // 药水", el); });
    el.addEventListener("mouseleave", hideTip);
  });

  /* ---------- end turn ---------- */

  var banner = document.getElementById("turnBanner");
  var endTurn = document.getElementById("endTurn");
  var enemyTurn = false;

  endTurn.addEventListener("click", function () {
    if (enemyTurn) return;
    enemyTurn = true;
    screen.classList.add("enemy-turn");
    banner.classList.add("enemy");
    banner.innerHTML = "ENEMY TURN <b>// 敌方回合</b>";
    endTurn.classList.add("enemy");
    log("敌方回合 // 意图执行中");

    window.setTimeout(function () {
      banner.classList.remove("enemy");
      banner.innerHTML = "PLAYER TURN <b>// 你的回合</b>";
      endTurn.classList.remove("enemy");
      screen.classList.remove("enemy-turn");
      energy = 3;
      updateEnergy();
      cards.forEach(function (card) {
        card.classList.remove("played");
        card.style.display = "";
      });
      log("新回合 // 能量恢复至 3");
      enemyTurn = false;
    }, 1400);
  });

  /* ---------- targeting ---------- */

  var battlefield = document.getElementById("battlefield");
  var reticle = document.getElementById("reticle");
  var enemies = Array.prototype.slice.call(document.querySelectorAll(".enemy"));
  var locked = null;

  function placeReticle(enemy) {
    var br = battlefield.getBoundingClientRect();
    var er = enemy.getBoundingClientRect();
    var scale = screen.getBoundingClientRect().width / screen.offsetWidth;
    var cx = (er.left - br.left) / scale + er.width / (2 * scale);
    var cy = (er.top - br.top) / scale + er.height / (2 * scale);
    reticle.style.left = (cx - 100) + "px";
    reticle.style.top = (cy - 100) + "px";
  }

  enemies.forEach(function (enemy) {
    enemy.addEventListener("mouseenter", function () {
      if (locked) return;
      placeReticle(enemy);
      reticle.classList.add("show");
    });
    enemy.addEventListener("mousemove", function () {
      if (locked) return;
      placeReticle(enemy);
    });
    enemy.addEventListener("mouseleave", function () {
      if (locked) return;
      reticle.classList.remove("show");
    });
    enemy.addEventListener("click", function () {
      if (locked === enemy) {
        locked = null;
        enemy.classList.remove("locked");
        reticle.classList.remove("show", "locked");
        log("解除锁定");
        return;
      }
      locked = enemy;
      enemies.forEach(function (e) { e.classList.toggle("locked", e === enemy); });
      placeReticle(enemy);
      reticle.classList.add("show", "locked");
      log("目标锁定 // " + enemy.dataset.name);
    });
  });

  /* ---------- keyboard ---------- */

  document.addEventListener("keydown", function (e) {
    if (e.key >= "1" && e.key <= "5") {
      var idx = parseInt(e.key, 10) - 1;
      if (cards[idx]) cards[idx].click();
    } else if (e.code === "Space") {
      e.preventDefault();
      endTurn.click();
    } else if (e.key === "r" || e.key === "R") {
      cycleRatio();
    } else if (e.key === "s" || e.key === "S") {
      safeToggle.click();
    }
  });

  var motionBtn = document.getElementById("motionBtn");
  if (motionBtn) {
    motionBtn.addEventListener("click", function () {
      var off = document.body.classList.toggle("no-motion");
      motionBtn.textContent = off ? "MOTION OFF" : "MOTION ON";
    });
  }

  updateEnergy();
})();
