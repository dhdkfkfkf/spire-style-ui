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
  var goldTop = document.getElementById("goldTop");
  var eventState = document.getElementById("eventState");
  var resultText = document.getElementById("resultText");
  var resultSub = document.getElementById("resultSub");
  var logText = document.getElementById("logText");
  var proceed = document.getElementById("proceed");
  var choices = Array.prototype.slice.call(document.querySelectorAll(".choice"));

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

  function choose(el, index) {
    if (resolved) return;
    resolved = true;
    choices.forEach(function (c) {
      c.classList.toggle("on", c === el);
      c.classList.toggle("dim", c !== el);
    });

    var dh = Number(el.dataset.hp) || 0;
    var dg = Number(el.dataset.gold) || 0;
    hp = Math.max(0, hp + dh);
    gold += dg;
    hpTop.textContent = String(hp);
    goldTop.textContent = String(gold);

    eventState.textContent = "RESOLVED";
    resultText.textContent = "已选择 · " + el.dataset.title;
    resultSub.textContent = el.dataset.effect;
    logText.textContent = "BRANCH " + String(index + 1).padStart(2, "0") + " // " + el.dataset.title;
    proceed.disabled = false;
    toast("EVENT CHOICE // " + el.dataset.effect);
  }

  choices.forEach(function (el, i) {
    el.addEventListener("click", function () { choose(el, i); });
  });

  document.getElementById("proceed").addEventListener("click", function () {
    if (!resolved) {
      toast("先选择一条分支");
      return;
    }
    toast("EVENT RECORDED // 返回地图");
    setTimeout(function () { window.location.href = "map.html"; }, 900);
  });

  document.addEventListener("keydown", function (e) {
    if (e.key === "1" || e.key === "2" || e.key === "3") {
      var el = choices[Number(e.key) - 1];
      if (el) choose(el, Number(e.key) - 1);
    }
    if (e.key === "Enter") proceed.click();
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
