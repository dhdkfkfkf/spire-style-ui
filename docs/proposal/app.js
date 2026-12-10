(function () {
  "use strict";

  var STAGE_W = 1280;
  var DIR_NAMES = {
    A: "A · P5 红黑",
    B: "B · P3R 蓝黑",
    C: "C · 系列融合",
    D: "D · 自由创作",
    E: "E · P5 深度",
    F: "F · 绝区零"
  };
  var toastTimer = null;

  function fit() {
    var wraps = document.querySelectorAll(".stage-wrap");
    for (var i = 0; i < wraps.length; i++) {
      var wrap = wraps[i];
      var stage = wrap.querySelector(".stage");
      if (!stage) continue;
      var scale = wrap.clientWidth / STAGE_W;
      stage.style.transform = "scale(" + scale + ")";
    }
  }

  function showToast(text) {
    var toast = document.getElementById("toast");
    if (!toast) return;
    toast.textContent = text;
    toast.classList.add("show");
    if (toastTimer) clearTimeout(toastTimer);
    toastTimer = setTimeout(function () {
      toast.classList.remove("show");
    }, 2800);
  }

  function setDir(dir) {
    document.body.dataset.dir = dir;
    var name = DIR_NAMES[dir] || dir;

    var buttons = document.querySelectorAll("#dirbtns button");
    for (var i = 0; i < buttons.length; i++) {
      buttons[i].classList.toggle("on", buttons[i].dataset.dir === dir);
    }
    var cards = document.querySelectorAll(".dir-card");
    for (var j = 0; j < cards.length; j++) {
      cards[j].classList.toggle("on", cards[j].dataset.dir === dir);
    }

    var now = document.getElementById("dirNow");
    if (now) now.textContent = name;

    showToast("已切换：" + name + " — 向下滚动查看六屏");

    try {
      localStorage.setItem("spire-uidir", dir);
    } catch (e) {}
  }

  function wire() {
    var triggers = document.querySelectorAll("[data-dir]");
    for (var i = 0; i < triggers.length; i++) {
      (function (el) {
        if (el.tagName !== "BUTTON") return;
        el.addEventListener("click", function () {
          setDir(el.dataset.dir);
        });
      })(triggers[i]);
    }

    var motion = document.getElementById("motion");
    if (motion) {
      motion.addEventListener("change", function () {
        document.body.classList.toggle("no-motion", !motion.checked);
      });
    }

    var saved = null;
    try {
      saved = localStorage.getItem("spire-uidir");
    } catch (e) {}
    if (saved && DIR_NAMES[saved]) setDir(saved);

    fit();
    window.addEventListener("resize", fit);
    window.addEventListener("load", fit);
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", wire);
  } else {
    wire();
  }
})();
