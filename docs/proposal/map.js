(function () {
  "use strict";

  var RATIOS = {
    "169": { w: 1920, h: 1080, label: "16:9" },
    "1610": { w: 1920, h: 1200, label: "16:10" }
  };
  var currentRatio = "169";

  var screen = document.getElementById("screen");
  var canvas = document.getElementById("mapCanvas");
  var nodesEl = document.getElementById("nodes");
  var edgesEl = document.getElementById("edges");
  var mapTip = document.getElementById("mapTip");
  var mtKind = document.getElementById("mtKind");
  var mtName = document.getElementById("mtName");
  var mtFloor = document.getElementById("mtFloor");
  var mtDesc = document.getElementById("mtDesc");
  var mtState = document.getElementById("mtState");
  var selectedName = document.getElementById("selectedName");
  var selectedDesc = document.getElementById("selectedDesc");
  var ratioBtn = document.getElementById("ratioBtn");
  var motionBtn = document.getElementById("motionBtn");

  var TYPE = {
    fight: { zh: "战斗", en: "FIGHT", desc: "普通的守卫房间。" },
    elite: { zh: "精英", en: "ELITE", desc: "强敌。击败后获得遗物。" },
    rest: { zh: "休息处", en: "REST", desc: "恢复生命，或升级一张牌。" },
    shop: { zh: "商店", en: "SHOP", desc: "购买卡牌、遗物、药水，或删除卡牌。" },
    event: { zh: "未知", en: "EVENT", desc: "未知事件，可能获得奖励，也可能付出代价。" },
    treasure: { zh: "宝箱", en: "TREASURE", desc: "获得一件遗物。" },
    boss: { zh: "首领", en: "BOSS", desc: "本幕的首领。" }
  };

  var NAMES = {
    fight: ["旧档案室", "纸页回廊", "索引夹层", "封存书架", "纸灰中庭"],
    elite: ["禁书守卫", "朱红审查官"],
    rest: ["修复台", "静默阅览室"],
    shop: ["商店"],
    event: ["未编目区", "涂改页", "空白索引"],
    treasure: ["封存箱"],
    boss: ["首席档案官"]
  };

  var NODES = [
    { id: "n0", x: 240, y: 680, type: "fight", floor: 12 },
    { id: "n1", x: 80, y: 580, type: "fight", floor: 13 },
    { id: "n2", x: 240, y: 580, type: "event", floor: 13 },
    { id: "n3", x: 400, y: 580, type: "fight", floor: 13 },
    { id: "n4", x: 560, y: 580, type: "shop", floor: 13 },
    { id: "n5", x: 720, y: 580, type: "fight", floor: 13 },
    { id: "n6", x: 880, y: 580, type: "rest", floor: 13 },
    { id: "n7", x: 160, y: 480, type: "elite", floor: 14 },
    { id: "n8", x: 320, y: 480, type: "fight", floor: 14 },
    { id: "n9", x: 480, y: 480, type: "event", floor: 14 },
    { id: "n10", x: 640, y: 480, type: "fight", floor: 14 },
    { id: "n11", x: 800, y: 480, type: "rest", floor: 14 },
    { id: "n12", x: 960, y: 480, type: "fight", floor: 14 },
    { id: "n13", x: 240, y: 380, type: "rest", floor: 15 },
    { id: "n14", x: 400, y: 380, type: "fight", floor: 15 },
    { id: "n15", x: 560, y: 380, type: "shop", floor: 15 },
    { id: "n16", x: 720, y: 380, type: "elite", floor: 15 },
    { id: "n17", x: 880, y: 380, type: "fight", floor: 15 },
    { id: "n18", x: 320, y: 280, type: "event", floor: 16 },
    { id: "n19", x: 480, y: 280, type: "fight", floor: 16 },
    { id: "n20", x: 640, y: 280, type: "rest", floor: 16 },
    { id: "n21", x: 800, y: 280, type: "elite", floor: 16 },
    { id: "n22", x: 400, y: 180, type: "fight", floor: 17 },
    { id: "n23", x: 560, y: 180, type: "event", floor: 17 },
    { id: "n24", x: 720, y: 180, type: "fight", floor: 17 },
    { id: "n25", x: 560, y: 80, type: "boss", floor: 18 }
  ];

  var EDGES = [
    ["n0", "n1"], ["n0", "n2"], ["n0", "n3"],
    ["n1", "n7"], ["n1", "n8"],
    ["n2", "n8"], ["n2", "n9"],
    ["n3", "n9"], ["n3", "n10"],
    ["n4", "n10"], ["n4", "n11"],
    ["n5", "n11"], ["n5", "n12"],
    ["n6", "n12"],
    ["n7", "n13"], ["n7", "n14"],
    ["n8", "n14"], ["n8", "n15"],
    ["n9", "n15"], ["n9", "n16"],
    ["n10", "n16"], ["n10", "n17"],
    ["n11", "n17"], ["n12", "n17"],
    ["n13", "n18"], ["n13", "n19"],
    ["n14", "n19"], ["n14", "n20"],
    ["n15", "n19"], ["n15", "n20"],
    ["n16", "n20"], ["n16", "n21"],
    ["n17", "n21"],
    ["n18", "n22"],
    ["n19", "n22"], ["n19", "n23"],
    ["n20", "n23"], ["n20", "n24"],
    ["n21", "n24"],
    ["n22", "n25"], ["n23", "n25"], ["n24", "n25"]
  ];

  var CURRENT = "n15";
  var VISITED = { n0: 1, n3: 1, n9: 1, n15: 1 };
  var AVAILABLE = { n19: 1, n20: 1 };
  var VISITED_EDGES = { "n0-n3": 1, "n3-n9": 1, "n9-n15": 1 };
  var AVAILABLE_EDGES = { "n15-n19": 1, "n15-n20": 1 };

  var byId = {};
  NODES.forEach(function (n, i) {
    n.name = (NAMES[n.type] || ["未命名"])[i % (NAMES[n.type] || ["未命名"]).length];
    byId[n.id] = n;
  });

  function edgeKey(a, b) { return a + "-" + b; }

  function renderEdges() {
    edgesEl.innerHTML = "";
    EDGES.forEach(function (pair) {
      var a = byId[pair[0]];
      var b = byId[pair[1]];
      if (!a || !b) return;
      var line = document.createElementNS("http://www.w3.org/2000/svg", "line");
      line.setAttribute("x1", a.x);
      line.setAttribute("y1", a.y);
      line.setAttribute("x2", b.x);
      line.setAttribute("y2", b.y);
      line.setAttribute("class", "edge");
      var key = edgeKey(pair[0], pair[1]);
      if (VISITED_EDGES[key]) {
        line.classList.add("visited");
        line.setAttribute("pathLength", "1");
      } else if (AVAILABLE_EDGES[key]) {
        line.classList.add("available");
      }
      edgesEl.appendChild(line);
    });
  }

  function renderNodes() {
    nodesEl.innerHTML = "";
    NODES.forEach(function (n, i) {
      var el = document.createElement("div");
      var cls = "node " + n.type;
      if (VISITED[n.id]) cls += " visited";
      if (AVAILABLE[n.id]) cls += " available";
      if (CURRENT === n.id) cls += " current";
      el.className = cls;
      el.dataset.id = n.id;
      el.dataset.type = n.type;
      el.style.left = n.x + "px";
      el.style.top = n.y + "px";
      el.style.animationDelay = (i * 26) + "ms";
      el.innerHTML = '<span class="shape"></span><span class="floor">F' + n.floor + "</span>";
      el.addEventListener("mouseenter", function () { showTip(n, el); });
      el.addEventListener("mousemove", function () { showTip(n, el); });
      el.addEventListener("mouseleave", hideTip);
      el.addEventListener("click", function () { clickNode(n, el); });
      nodesEl.appendChild(el);
    });

    var cur = byId[CURRENT];
    var marker = document.createElement("div");
    marker.className = "player-marker";
    marker.style.left = cur.x + "px";
    marker.style.top = cur.y + "px";
    nodesEl.appendChild(marker);
  }

  function nodeState(n) {
    if (CURRENT === n.id) return "当前位置";
    if (AVAILABLE[n.id]) return "可到达";
    if (VISITED[n.id]) return "已访问";
    return "不可达";
  }

  function showTip(n, el) {
    var t = TYPE[n.type] || TYPE.event;
    mtKind.textContent = t.en + " // " + t.zh;
    mtName.textContent = n.name;
    mtFloor.textContent = "FLOOR " + n.floor;
    mtDesc.textContent = t.desc;
    mtState.textContent = nodeState(n);
    mtState.classList.toggle("locked", nodeState(n) === "不可达");

    var x = el.offsetLeft + 26;
    var y = el.offsetTop - 10;
    if (x + 270 > 1100) x = el.offsetLeft - 286;
    x = Math.max(10, Math.min(1100 - 270, x));
    y = Math.max(10, Math.min(760 - 220, y));
    mapTip.style.left = x + "px";
    mapTip.style.top = y + "px";
    mapTip.classList.add("show");
  }

  function hideTip() {
    mapTip.classList.remove("show");
  }

  var pinnedNode = null;

  function clickNode(n, el) {
    if (!AVAILABLE[n.id]) {
      showTip(n, el);
      return;
    }
    if (pinnedNode === n.id) {
      pinnedNode = null;
      el.classList.remove("pinned");
      clearRoute();
      selectedName.textContent = "未选择";
      selectedDesc.textContent = "点击青色可到达节点";
      return;
    }

    pinnedNode = n.id;
    Array.prototype.slice.call(document.querySelectorAll(".node.pinned")).forEach(function (x) {
      x.classList.remove("pinned");
    });
    el.classList.add("pinned");

    clearRoute();
    var from = byId[CURRENT];
    var line = document.createElementNS("http://www.w3.org/2000/svg", "line");
    line.setAttribute("x1", from.x);
    line.setAttribute("y1", from.y);
    line.setAttribute("x2", n.x);
    line.setAttribute("y2", n.y);
    line.setAttribute("class", "edge route");
    line.setAttribute("pathLength", "1");
    edgesEl.appendChild(line);

    var t = TYPE[n.type] || TYPE.event;
    selectedName.textContent = "F" + n.floor + " " + t.zh;
    selectedDesc.textContent = n.name + " · " + t.desc;
  }

  function clearRoute() {
    Array.prototype.slice.call(edgesEl.querySelectorAll(".route")).forEach(function (x) {
      x.remove();
    });
  }

  var pinnedType = null;

  function highlightType(type) {
    Array.prototype.slice.call(nodesEl.querySelectorAll(".node")).forEach(function (el) {
      if (!type) {
        el.classList.remove("hl", "dim");
        return;
      }
      var match = el.dataset.type === type;
      el.classList.toggle("hl", match);
      el.classList.toggle("dim", !match);
    });
  }

  Array.prototype.slice.call(document.querySelectorAll(".legend-row")).forEach(function (row) {
    row.addEventListener("mouseenter", function () { highlightType(row.dataset.type); });
    row.addEventListener("mouseleave", function () {
      if (!pinnedType) highlightType(null);
    });
    row.addEventListener("click", function () {
      var type = row.dataset.type;
      if (pinnedType === type) {
        pinnedType = null;
        row.classList.remove("pinned");
        highlightType(null);
        return;
      }
      pinnedType = type;
      Array.prototype.slice.call(document.querySelectorAll(".legend-row")).forEach(function (r) {
        r.classList.toggle("pinned", r === row);
      });
      highlightType(type);
    });
  });

  function layout() {
    var r = RATIOS[currentRatio];
    screen.style.width = r.w + "px";
    screen.style.height = r.h + "px";
    var s = Math.min(window.innerWidth / r.w, window.innerHeight / r.h);
    screen.style.transform = "scale(" + s + ")";
  }

  ratioBtn.addEventListener("click", function () {
    currentRatio = currentRatio === "169" ? "1610" : "169";
    ratioBtn.textContent = "RATIO " + RATIOS[currentRatio].label;
    layout();
  });
  motionBtn.addEventListener("click", function () {
    var off = document.body.classList.toggle("no-motion");
    motionBtn.textContent = off ? "MOTION OFF" : "MOTION ON";
  });
  window.addEventListener("resize", layout);

  renderEdges();
  renderNodes();
  layout();
})();
