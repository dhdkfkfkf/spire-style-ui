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
  var chest = document.getElementById("chest");
  var openChest = document.getElementById("openChest");
  var relicLocked = document.getElementById("relicLocked");
  var relicReveal = document.getElementById("relicReveal");
  var treasureState = document.getElementById("treasureState");
  var resultText = document.getElementById("resultText");
  var resultSub = document.getElementById("resultSub");
  var logText = document.getElementById("logText");
  var takeRelic = document.getElementById("takeRelic");
  var leaveRelic = document.getElementById("leaveRelic");
  var proceed = document.getElementById("proceed");

  var opened = false;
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

  openChest.addEventListener("click", function () {
    if (opened) return;
    opened = true;
    chest.classList.add("open");
    relicLocked.style.display = "none";
    relicReveal.classList.add("show");
    treasureState.textContent = "OPEN";
    openChest.disabled = true;
    openChest.textContent = "OPENED // 已打开";
    resultText.textContent = "封存箱已打开";
    resultSub.textContent = "遗物：罗盘";
    logText.textContent = "CHEST OPEN // RELIC REVEALED";
    toast("CHEST OPEN // 罗盘");
  });

  function finish(claim) {
    if (!opened || resolved) return;
    resolved = true;
    takeRelic.disabled = true;
    leaveRelic.disabled = true;
    resultText.textContent = claim ? "已取得 · 罗盘" : "已离开 · 未取得遗物";
    resultSub.textContent = claim ? "遗物已写入档案" : "封存箱留在原地";
    logText.textContent = claim ? "RELIC TAKEN // 罗盘" : "RELIC LEFT // 罗盘";
    proceed.disabled = false;
    toast(claim ? "RELIC TAKEN // 罗盘" : "RELIC LEFT // 罗盘");
  }

  takeRelic.addEventListener("click", function () { finish(true); });
  leaveRelic.addEventListener("click", function () { finish(false); });

  proceed.addEventListener("click", function () {
    if (!resolved) {
      toast(opened ? "先取走或留下遗物" : "先打开封存箱");
      return;
    }
    toast("TREASURE RECORDED // 返回地图");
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
  window.addEventListener("resize", layout);
  layout();
})();
