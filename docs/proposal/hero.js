(function () {
  "use strict";
  var W = 1920, H = 1080;
  var stage = document.getElementById("stage");
  var bg = document.getElementById("bg");
  var fig = document.getElementById("figureWrap");
  var status = document.getElementById("statusText");
  var rows = Array.prototype.slice.call(document.querySelectorAll(".row"));
  var figureImg = document.getElementById("figureImg");
  var ghostImg = document.getElementById("ghostImg");
  var figureTag = document.getElementById("figureTag");
  var qImg = document.getElementById("qImg");
  var subjects = Array.prototype.slice.call(document.querySelectorAll(".subj"));
  var current = 0;

  // deterministic static render for screenshots / reduced motion
  if (location.search.indexOf("noboot") !== -1) {
    document.body.classList.add("no-motion");
  }

  function fit() {
    var s = Math.min(window.innerWidth / W, window.innerHeight / H);
    stage.style.transform = "scale(" + s + ")";
  }

  function select(i) {
    current = (i + rows.length) % rows.length;
    rows.forEach(function (r, j) {
      r.classList.toggle("on", i === current && j === current);
    });
    if (status) {
      status.textContent = "DOSSIER " + String(current + 1).padStart(2, "0") + " // " + (rows[current].dataset.en || "SELECTED");
    }
  }

  function pickSubject(i) {
    subjects.forEach(function (s, j) { s.classList.toggle("on", i === j); });
    var s = subjects[i];
    if (!s) return;
    if (figureImg) figureImg.src = s.dataset.src;
    if (ghostImg) ghostImg.src = s.dataset.ghost;
    if (figureTag) figureTag.textContent = "SUBJECT 007 · " + s.dataset.tag;
    if (qImg) qImg.src = s.dataset.q;
    if (status) status.textContent = "SUBJECT 007 // " + s.dataset.tag;
  }

  subjects.forEach(function (s, i) {
    s.addEventListener("click", function () { pickSubject(i); });
  });

  rows.forEach(function (row, i) {
    row.addEventListener("click", function () { select(i); });
    row.addEventListener("mouseenter", function () { select(i); });
  });

  document.addEventListener("keydown", function (e) {
    if (e.key === "ArrowDown") { e.preventDefault(); select(current + 1); }
    if (e.key === "ArrowUp") { e.preventDefault(); select(current - 1); }
    if (e.key === "Enter") {
      e.preventDefault();
      if (status) status.textContent = "LOADING // " + (rows[current].dataset.en || "SELECTED");
    }
  });

  stage.addEventListener("mousemove", function (e) {
    var r = stage.getBoundingClientRect();
    var x = (e.clientX - r.left) / r.width - 0.5;
    var y = (e.clientY - r.top) / r.height - 0.5;
    if (bg) bg.style.transform = "scale(1.06) translate(" + (x * 10) + "px," + (y * 6) + "px)";
    if (fig) fig.style.transform = "translate(" + (x * -8) + "px," + (y * -5) + "px)";
  });

  stage.addEventListener("mouseleave", function () {
    if (bg) bg.style.transform = "scale(1.04)";
    if (fig) fig.style.transform = "none";
  });

  var motionBtn = document.getElementById("motionBtn");
  if (motionBtn) {
    motionBtn.addEventListener("click", function () {
      var off = document.body.classList.toggle("no-motion");
      motionBtn.textContent = off ? "MOTION OFF" : "MOTION ON";
    });
  }

  window.addEventListener("resize", fit);
  fit();
})();
