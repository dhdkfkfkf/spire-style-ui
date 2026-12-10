(function () {
  "use strict";

  var RATIOS = {
    "169": { w: 1920, h: 1080, label: "16:9" },
    "1610": { w: 1920, h: 1200, label: "16:10" }
  };
  var currentRatio = "169";

  var screen = document.getElementById("screen");
  var ratioBtn = document.getElementById("ratioBtn");
  var motionBtn = document.getElementById("motionBtn");
  var goldTop = document.getElementById("goldTop");
  var manifestGold = document.getElementById("manifestGold");
  var manifestCard = document.getElementById("manifestCard");
  var cardCount = document.getElementById("cardCount");
  var cardState = document.getElementById("cardState");
  var cardsWrap = document.getElementById("cards");
  var cardEls = Array.prototype.slice.call(document.querySelectorAll(".reward-card"));
  var gold = 248;
  var claimed = { gold: false, relic: false, potion: false };
  var picked = null;

  function layout() {
    var r = RATIOS[currentRatio];
    screen.style.width = r.w + "px";
    screen.style.height = r.h + "px";
    var s = Math.min(window.innerWidth / r.w, window.innerHeight / r.h);
    screen.style.transform = "scale(" + s + ")";
  }

  function updateGold() {
    goldTop.textContent = String(gold);
  }

  var toastEl = document.getElementById("toast");
  var toastTimer = 0;
  function toast(text) {
    toastEl.textContent = text;
    toastEl.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () { toastEl.classList.remove("show"); }, 1900);
  }

  /* ---------- card choice ---------- */

  function setPick(i) {
    picked = (picked === i) ? null : i;
    cardEls.forEach(function (el, j) {
      el.classList.toggle("on", picked === j);
    });
    cardsWrap.classList.toggle("has-pick", picked !== null);
    if (picked === null) {
      cardCount.textContent = "0 / 1";
      cardState.textContent = "未选择";
      if (manifestCard) manifestCard.textContent = "CARD 0 / 1";
    } else {
      cardCount.textContent = "1 / 1";
      cardState.textContent = "已选择 · " + cardEls[picked].dataset.name;
      if (manifestCard) manifestCard.textContent = "CARD 1 / 1";
    }
  }

  cardEls.forEach(function (el, i) {
    el.addEventListener("click", function () { setPick(i); });
  });

  document.getElementById("skipCard").addEventListener("click", function () {
    picked = null;
    cardEls.forEach(function (el) { el.classList.remove("on"); });
    cardsWrap.classList.remove("has-pick");
    cardCount.textContent = "0 / 1";
    cardState.textContent = "已跳过卡牌";
    if (manifestCard) manifestCard.textContent = "CARD SKIPPED";
    toast("CARD SKIPPED // 跳过卡牌");
  });

  /* ---------- loot ---------- */

  var lootRows = Array.prototype.slice.call(document.querySelectorAll(".loot-row"));
  var claimAll = document.getElementById("claimAll");

  function claim(row) {
    var kind = row.dataset.kind;
    if (claimed[kind]) return;
    claimed[kind] = true;
    row.classList.add("claimed");
    var em = row.querySelector("em");
    if (em) em.textContent = "CLAIMED";
    if (kind === "gold") {
      gold += Number(row.dataset.value) || 0;
      updateGold();
      manifestGold.textContent = "GOLD +0";
    }
    toast("CLAIMED // " + (row.querySelector("b") ? row.querySelector("b").textContent : kind));
    if (lootRows.every(function (r) { return r.classList.contains("claimed"); })) {
      claimAll.disabled = true;
      claimAll.textContent = "ALL CLAIMED // 已领取";
    }
  }

  lootRows.forEach(function (row) {
    row.addEventListener("click", function () { claim(row); });
  });

  claimAll.addEventListener("click", function () {
    lootRows.forEach(function (row) { claim(row); });
  });

  /* ---------- proceed ---------- */

  document.getElementById("proceed").addEventListener("click", function () {
    toast(picked === null ? "REWARDS SKIPPED // 前往地图" : "REWARDS CLAIMED // 前往地图");
    setTimeout(function () { window.location.href = "map.html"; }, 900);
  });

  document.addEventListener("keydown", function (e) {
    if (e.key === "1" || e.key === "2" || e.key === "3") {
      setPick(Number(e.key) - 1);
    }
    if (e.key === "Enter") {
      document.getElementById("proceed").click();
    }
    if (e.key === "Escape") {
      document.getElementById("skipCard").click();
    }
  });

  /* ---------- controls ---------- */

  ratioBtn.addEventListener("click", function () {
    currentRatio = currentRatio === "169" ? "1610" : "169";
    ratioBtn.textContent = "RATIO " + RATIOS[currentRatio].label;
    layout();
  });

  motionBtn.addEventListener("click", function () {
    var off = document.body.classList.toggle("no-motion");
    motionBtn.textContent = off ? "MOTION OFF" : "MOTION ON";
  });

  if (location.search.indexOf("still") !== -1) {
    document.body.classList.add("no-motion");
  }

  window.addEventListener("resize", layout);
  updateGold();
  layout();
})();
