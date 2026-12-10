(function () {
  "use strict";

  var W = 1920, H = 1080;
  var stage = document.getElementById("stage");
  var rows = Array.prototype.slice.call(document.querySelectorAll(".p5-row"));
  var motionBtn = document.getElementById("motionBtn");

  function fit() {
    var s = Math.min(window.innerWidth / W, window.innerHeight / H);
    stage.style.transform = "scale(" + s + ")";
  }

  rows.forEach(function (row, i) {
    row.addEventListener("click", function () {
      rows.forEach(function (r) { r.classList.remove("on"); });
      row.classList.add("on");
    });
  });

  if (motionBtn) {
    motionBtn.addEventListener("click", function () {
      var off = document.body.classList.toggle("no-motion");
      motionBtn.textContent = off ? "MOTION OFF" : "MOTION ON";
    });
  }

  window.addEventListener("resize", fit);
  fit();
})();
