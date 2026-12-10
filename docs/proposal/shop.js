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
  var goldEl = document.getElementById("gold");
  var goldBig = document.getElementById("goldBig");
  var hint = document.getElementById("hint");

  var gold = 248;
  var sold = 0;
  var stock = 8;
  var stockEl = document.getElementById("stockCount");
  var soldEl = document.getElementById("soldCount");

  if (location.search.indexOf("still") !== -1) {
    document.body.classList.add("no-motion");
  }

  function layout() {
    var r = RATIOS[currentRatio];
    screen.style.width = r.w + "px";
    screen.style.height = r.h + "px";
    var s = Math.min(window.innerWidth / r.w, window.innerHeight / r.h);
    screen.style.transform = "scale(" + s + ")";
  }

  function updateGold() {
    goldEl.textContent = String(gold);
    goldBig.textContent = String(gold);
  }

  /* ---------- toast ---------- */

  var toastEl = document.getElementById("toast");
  var toastTimer = 0;
  function toast(text) {
    toastEl.textContent = text;
    toastEl.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () {
      toastEl.classList.remove("show");
    }, 1900);
  }

  /* ---------- tooltip ---------- */

  var tip = document.getElementById("shopTip");
  var stKind = document.getElementById("stKind");
  var stName = document.getElementById("stName");
  var stPrice = document.getElementById("stPrice");
  var stDesc = document.getElementById("stDesc");

  function moveTip(e) {
    var r = screen.getBoundingClientRect();
    var scale = r.width / RATIOS[currentRatio].w;
    var tw = tip.offsetWidth || 300;
    var th = tip.offsetHeight || 180;
    var x = (e.clientX - r.left) / scale + 16;
    var y = (e.clientY - r.top) / scale + 16;
    if (x + tw > RATIOS[currentRatio].w - 12) {
      x = (e.clientX - r.left) / scale - tw - 16;
    }
    if (y + th > RATIOS[currentRatio].h - 12) {
      y = (e.clientY - r.top) / scale - th - 16;
    }
    tip.style.left = Math.max(12, x) + "px";
    tip.style.top = Math.max(12, y) + "px";
  }

  function showTip(item, e) {
    stKind.textContent = item.dataset.kind || "ITEM";
    stName.textContent = item.dataset.name || "";
    stPrice.textContent = (item.dataset.price || "0") + " G";
    stDesc.textContent = item.dataset.desc || "";
    tip.classList.add("show");
    moveTip(e);
    if (hint) {
      hint.textContent = (item.dataset.kind || "") + " · " + (item.dataset.name || "") + " · " + (item.dataset.price || "0") + " G";
    }
  }

  function hideTip() {
    tip.classList.remove("show");
    if (hint) hint.textContent = "点击商品购买 · 悬停查看详情";
  }

  /* ---------- buy ---------- */

  var items = Array.prototype.slice.call(document.querySelectorAll(".shop-item"));

  function buy(item) {
    if (item.classList.contains("sold")) {
      toast("已经售出");
      return;
    }
    var price = Number(item.dataset.price) || 0;
    if (gold < price) {
      toast("金币不足 · 需要 " + price + " G");
      return;
    }
    gold -= price;
    item.classList.add("sold");
    stock = Math.max(0, stock - 1);
    sold += 1;
    if (stockEl) stockEl.textContent = String(stock).padStart(2, "0");
    if (soldEl) soldEl.textContent = String(sold).padStart(2, "0");
    updateGold();
    toast("已购买 · " + (item.dataset.name || "ITEM") + " · -" + price + " G");
  }

  items.forEach(function (item) {
    item.addEventListener("click", function () { buy(item); });
    item.addEventListener("mouseenter", function (e) { showTip(item, e); });
    item.addEventListener("mousemove", moveTip);
    item.addEventListener("mouseleave", hideTip);
  });

  /* ---------- remove service ---------- */

  var modal = document.getElementById("modal");
  var removeService = document.getElementById("removeService");
  var removeBtn = document.getElementById("removeBtn");
  var cancelRemove = document.getElementById("cancelRemove");
  var confirmRemove = document.getElementById("confirmRemove");

  function openModal() {
    if (removeService.classList.contains("done")) return;
    modal.classList.add("open");
  }
  function closeModal() {
    modal.classList.remove("open");
  }

  removeBtn.addEventListener("click", openModal);
  cancelRemove.addEventListener("click", closeModal);
  modal.addEventListener("click", function (e) {
    if (e.target === modal) closeModal();
  });
  document.addEventListener("keydown", function (e) {
    if (e.key === "Escape") closeModal();
  });

  confirmRemove.addEventListener("click", function () {
    if (removeService.classList.contains("done")) return;
    if (gold < 75) {
      closeModal();
      toast("金币不足 · 删除需要 75 G");
      return;
    }
    gold -= 75;
    updateGold();
    removeService.classList.add("done");
    removeBtn.textContent = "已删除";
    removeBtn.disabled = true;
    closeModal();
    toast("已移除一张卡 · -75 G");
  });

  /* ---------- controls ---------- */

  ratioBtn.addEventListener("click", function () {
    currentRatio = currentRatio === "169" ? "1610" : "169";
    ratioBtn.textContent = "RATIO " + RATIOS[currentRatio].label;
    hideTip();
    layout();
  });

  motionBtn.addEventListener("click", function () {
    var off = document.body.classList.toggle("no-motion");
    motionBtn.textContent = off ? "MOTION OFF" : "MOTION ON";
  });

  window.addEventListener("resize", function () {
    hideTip();
    layout();
  });

  updateGold();
  layout();
})();
