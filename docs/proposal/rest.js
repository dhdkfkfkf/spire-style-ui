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
  var hpTop = document.getElementById("hpTop");
  var resultText = document.getElementById("resultText");
  var resultSub = document.getElementById("resultSub");
  var logText = document.getElementById("logText");
  var proceed = document.getElementById("proceed");
  var options = Array.prototype.slice.call(document.querySelectorAll(".option"));
  var modal = document.getElementById("upgradeModal");
  var closeUpgrade = document.getElementById("closeUpgrade");
  var ucards = Array.prototype.slice.call(document.querySelectorAll(".ucard"));

  var hp = 62;
  var gold = 248;
  var resolved = false;

  function layout() {
    var r = RATIOS[currentRatio];
    screen.style.width = r.w + "px";
    screen.style.height = r.h + "px";
    var s = Math.min(window.innerWidth / r.w, window.innerHeight / r.h);
    screen.style.transform = "scale(" + s + ")";
  }

  var toastEl = document.getElementById("toast");
  var toastTimer = 0;
  function toast(text) {
    toastEl.textContent = text;
    toastEl.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () { toastEl.classList.remove("show"); }, 1900);
  }

  function setOptions(active) {
    options.forEach(function (o) {
      o.classList.toggle("on", o.dataset.choice === active);
      o.classList.toggle("dim", active !== null && o.dataset.choice !== active);
    });
  }

  function rest() {
    if (resolved) return;
    resolved = true;
    hp = 80;
    hpTop.textContent = String(hp);
    setOptions("rest");
    resultText.textContent = "休息 · 生命恢复";
    resultSub.textContent = "HP " + hp + " / 80";
    logText.textContent = "REST // HP 80 / 80";
    proceed.disabled = false;
    toast("RESTED // HP 80 / 80");
  }

  function openSmith() {
    if (resolved) return;
    modal.classList.add("open");
  }

  function closeSmith() {
    modal.classList.remove("open");
  }

  options.forEach(function (o) {
    o.addEventListener("click", function () {
      if (o.dataset.choice === "rest") rest();
      else openSmith();
    });
  });

  ucards.forEach(function (card) {
    card.addEventListener("click", function () {
      if (resolved) return;
      resolved = true;
      setOptions("smith");
      resultText.textContent = "锻造 · " + card.dataset.name;
      resultSub.textContent = "卡牌已升级";
      logText.textContent = "SMITH // " + card.dataset.name;
      closeSmith();
      proceed.disabled = false;
      toast("UPGRADED // " + card.dataset.name);
    });
  });

  closeUpgrade.addEventListener("click", closeSmith);
  modal.addEventListener("click", function (e) {
    if (e.target === modal) closeSmith();
  });
  document.addEventListener("keydown", function (e) {
    if (e.key === "Escape") closeSmith();
    if (e.key === "Enter") proceed.click();
  });

  proceed.addEventListener("click", function () {
    if (!resolved) {
      toast("先选择休息或锻造");
      return;
    }
    toast("REST RECORDED // 返回地图");
    setTimeout(function () { window.location.href = "map.html"; }, 900);
  });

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

  proceed.disabled = true;
  gold = Number(document.getElementById("goldTop").textContent) || gold;
  window.addEventListener("resize", layout);
  layout();
})();
