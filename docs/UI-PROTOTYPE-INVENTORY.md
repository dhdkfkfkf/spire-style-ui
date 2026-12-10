# 浏览器原型资产与组件盘点

盘点对象：`docs/proposal/`（只读，未修改）
方式：静态阅读全部 HTML/CSS/JS + `versions/` 归档；未运行页面。数字均有文件依据。

---

## 0. 统计概览

| 项 | 数量 |
|---|---|
| HTML | 11（1 个评审板 + 8 个高保真游戏界面 + 2 个风格变体） |
| CSS | 13（无共享 base，除 `scene.css` 被 2 页共用） |
| JS | 11（全部原生，无框架、无构建、无外部库） |
| `versions/` 归档 | 4 套（各带 html/css/js/screenshot） |
| `@keyframes` | 41 个定义 / 32 个唯一名 |
| `transition` | 40+ 处 |
| `clip-path` | 36 处（主目录） |
| `filter` | 30+ 处；`backdrop-filter` 7；`mix-blend-mode` 12；`mask-image` 3；`-webkit-text-stroke` 8 |
| `box-shadow` | 114 处 |
| 渐变 | 160 处（linear 100 / radial 30 / repeating 30） |
| 被引用位图 | 27 张 PNG |
| `assets/` 总文件 | 121（108 PNG + 13 JPG），其中 94 张未被引用 |

---

## 1. 页面清单

### 1.1 高保真游戏界面（1920×1080）

| 文件 | 界面 | CSS | JS |
|---|---|---|---|
| `hero.html` | 主菜单（H1 档案终端） | `hero.css` | `hero.js` + `style-switch.js` |
| `combat.html` | 战斗 HUD | `combat.css` | `combat.js` + `style-switch.js` |
| `map.html` | 地图 | `map.css` | `map.js` + `style-switch.js` |
| `shop.html` | 商店 | `shop.css` | `shop.js` + `style-switch.js` |
| `reward.html` | 战斗奖励 | `reward.css` | `reward.js` + `style-switch.js` |
| `event.html` | 事件 | `event.css` | `event.js` + `style-switch.js` |
| `rest.html` | 休息处 | `scene.css` + `rest.css` | `rest.js` + `style-switch.js` |
| `treasure.html` | 宝箱 | `scene.css` + `treasure.css` | `treasure.js` + `style-switch.js` |

### 1.2 非游戏页

- `index.html`：**评审板/总览**，内嵌 6 个 1280×720 缩略概念屏（主菜单、战斗、卡牌框架、遗物与药水、地图、商店）。卡牌框架页、遗物药水页**只存在于缩略图**，不是独立页面。
- `hero-ef.html`：主菜单 EDGE 静态变体（`hero.css` + `hero-ef.css`）。
- `hero-p5.html`：主菜单 P5 概念稿（独立 `hero-p5.css`）。

### 1.3 未实现（需求预期有、原型没有）

角色选择、图鉴、设置、结算/游戏结束、卡牌详情页、遗物/药水独立页 → **游戏内需新设计**。

### 1.4 可达性缺陷

`index.html` 只链接 `hero / combat / map / shop`。**孤立页面**：`rest.html`、`treasure.html`、`hero-ef.html`、`hero-p5.html` 没有任何页面链接，只能直接输 URL。

### 1.5 `versions/` 归档

`h1-archive-2026-12-09`、`h1-p5-2026-12-09`、`h1-shop-2026-12-09`、`p5-hand`。

- 归档内相对路径 `assets/`、`fonts/` 在归档目录中不存在，直接打开会 404（README 要求复制回主目录）。
- `versions/README.md` 标注的"当前采用"校验值与根目录 live 文件**已不一致**（hero/shop 都被后续修改过）。
- `p5-hand` 与当前 `hero-p5.css` 哈希一致，等于副本。

---

## 2. 文件组织：没有组件体系

- 每页 `<link>` 只加载自己的 CSS，无 `@import`、无 `base.css`。
- 同一套骨架在 8 个 CSS 里各写一遍：`.viewport` 8 份、`.screen` 6 份、`.bg` 8 份、`.shade`/`.scan`/`.noise` 各 7 份、`.toast` 5 份、`.hud` 4 份。
- `scene.css` 是唯一跨页共享（rest/treasure），但两个页仍重写 `.art-slot`、`.spine-label`、`.result` 等相同结构。
- **结论：复用靠复制粘贴。游戏内必须重建组件层，不能按类名翻译。**

---

## 3. 组件语义（同名不同义，迁移时不能合并）

| 类名 | 不同实现 |
|---|---|
| `.card` | combat 210×294 / reward 300×420 / shop 270×378 / rest 210×294 / styles 126×178 |
| `.cost` | 36px 外挂圆 / 38px 卡内 / 40px / 34px |
| `.top` | `.topbar`（combat）、`.rail.top`（hero）、`.map-top`、`.shop-top`、`.top`（scene/event/reward 各写） |
| `.relic` | combat 38px 格 / styles 概念版 / treasure 用 `.relic-locked` 系列 |
| `.toast` | styles 是 fixed 右下；其余 absolute 底部居中 |
| `.kicker` | hero 带红线小标题 / styles 概念板 / map、shop 幕标题上方 |

可参考的"组件语义"清单（Java 侧按语义抽象，不继承类名）：
面板/舞台、背景四层（bg/shade/scan/noise）、页头（幕名+大数字+拉丁副标题）、顶部数值栏、底部日志+主按钮、提示 toast、弹窗 modal、卡牌（费用/卡图/名称/类型/描述/稀有度）、商品条目、遗物格、血条/格挡/能量球/意图/状态、地图节点+连线+图例、事件分支行、休息选项、宝箱与遗物揭示。

---

## 4. 交互状态

- **`:hover`**：41 处，覆盖主菜单行/导航、卡牌、遗物、地图节点、商品、奖励卡、战利品、事件分支、休息选项、开箱按钮等。
- **`:active`：0 处**。原型没有按压态（无缩放/位移/变色反馈）。
- **`:focus` / `:focus-visible`：0 处**；`shop.css` 还有 `outline: none`，键盘焦点完全不可见。
- **禁用态**：`#removeBtn:disabled`、`#claimAll:disabled`、`#proceed:disabled`、`#openChest:disabled`、`.shop-item.sold`、`.loot-row.claimed`、`.choice.dim`、`.option.dim`、`.node.dim`、`.card.played`、`.energy.empty`。
- **选中态**：`hero` 的 `.row.on`、`.subj.on`；`.ratio-btn.on`；地图 `.node.current/.available/.visited/.pinned`；商店 `.modal.open`；奖励 `.reward-card.on` + `.taken` 章；事件 `.choice.on`；休息 `.option.on`；宝箱 `.chest.open`、`.relic-reveal.show`。
- JS 状态类：`on`、`dim`、`show`、`sold`、`done`、`open`、`claimed`、`has-pick`、`visited/available/current/pinned`、`played`、`enemy-turn`、`no-motion`。

**迁移结论**：按下态、禁用态、焦点态在原型里不存在或不完整，属于**需要新设计**，不是迁移。

---

## 5. 动画

- 全部 CSS `@keyframes` + `transition`；**0 处 `requestAnimationFrame`、0 处 `setInterval`、无任何动画库**。
- 41 个 keyframes：`rise`×4、`float`×3、`pulse`×3、`bgDrift`×2，其余 25 个各 1 次（`cardIn`、`bob`、`orbPulse`、`drawEdge`、`dashMove`、`availPulse`、`nodeIn`、`flicker`、`scanBeam`、`titleWipe`、`handDrift`、`slashIn`、`enemyJitter`、`dmgFloat`、`logIn`…）。
- `transition` 集中在 0.12–0.35s，缓动多为 `ease` / `ease-out` / `cubic-bezier(.2,.8,.2,1)`；EDGE 主题统一为 `cubic-bezier(.7,0,.2,1)`。
- JS 只做延时状态切换与跳转：13 处 `setTimeout`（toast 1.9s 隐藏、出牌 260ms、伤害飘字 950ms、敌方回合 1.4s、页面跳转 900ms）。
- `body.no-motion` 手动开关；`prefers-reduced-motion` 只在 `styles.css`/`hero.css`/`combat.css` 有。

**迁移结论**：动画全部由 Tween 重写，无库依赖；`titleWipe`（`clip-path: inset` 动画）需特殊处理。

---

## 6. 设计变量与主题

### 6.1 变量只有颜色

| 文件 | 内容 |
|---|---|
| `styles.css` | `--page/--page-2/--text/--dim/--hair/--maxw` |
| `hero.css` | `--paper/--ink/--red/--line/--dim` |
| `combat.css` | 10 个颜色 token（含 `--blue/--cyan/--gold/--green`） |
| `map.css` | 9 个颜色 token |
| `shop.css` | 10 个颜色 token |
| `reward/event/scene.css` | 各 8 个颜色 token |
| `hero-p5.css` | 5 个颜色 token |
| `hero-ef.css` | 仅 `--ef-cut:12px` |

没有 `--space-*` / `--size-*` / `--radius-*`；间距、字号、尺寸全部写死 px。

### 6.2 四套主题体系并存

1. `index.html` 的 A–F 六方向（`styles.css` 变量 + `body[data-dir]` + `app.js` 切换 + localStorage）——**只作用于 index**。
2. H1/EDGE：`style-switch.js` 动态注入 `ef.css`，改字体、切角、过渡、扫描线强度、部分文案。
3. `hero-ef.css`：EDGE 的静态重复实现（与 `ef.css` 大量重复）。
4. `hero-p5.css`：完全独立的 P5 主题。
5. 其余 8 个高保真页各自固定红黑档案主题，不参与切换。

**结论**：没有主题注册表、没有 token 生成。游戏内需自建 `UiTheme`，与现有 `StylePalette` 重新对齐。

---

## 7. 资源

### 7.1 字体

| 文件 | 大小 | 用法 |
|---|---|---|
| `fonts/smiley-sans.woff2` | 1.15 MB | 中文标题/卡名；只有 400 字重，却被 700/800/900 调用（浏览器合成粗体） |
| `fonts/oswald.woff2` | 21 KB | 拉丁标签/数字，200–900 可变 |
| `fonts/Saira.ttf` | 484 KB | EDGE 拉丁（`font-stretch:112%/125%`） |
| `fonts/barlow-condensed-500/700.woff2` | 21/22 KB | index B 方向 |
| `fonts/archivo-black.woff2` | 18 KB | index F 方向 |
| `fonts/bebas-neue.woff2` | 13 KB | **声明未使用** |

字体授权只有 `Saira-OFL.txt` 一份明确；其余需确认。

### 7.2 被引用位图（27 张）

- 背景 3 张：`terminal-bg.png`、`combat-bg.png`、`map-bg-blue.png`（均 **1216×832**，在 1920 画布中约 1.58× 上采样）。
- 角色：`char-{chatgpt,claude,deepseek,gemini,glm,kimi,qwen}.png`（338×626 RGBA，7 套）+ 对应 `-red` 残影 + `-q` Q 头像（450×559）。
- P5：`p5-hand.png`（832×1216）、`char-chatgpt-p5.png`、`char-chatgpt-p5-shadow.png`。
- 人物图显示高度 960px，相对 338×626 源图约 1.53× 上采样。

### 7.3 未引用文件

`assets/` 中 94 个未被任何 HTML/CSS/JS 引用（`h1-*`、`menu-*`、`compare-*`、`silhouette-*`、`ai-girl-*`、`_test-*` 等过程稿），**不应进运行时包**。

### 7.4 SVG 与 CSS 生成视觉

- 内联 `<svg>` 共 14 个：index 12（1 人物剪影 + 8 遗物线稿 + 2 商店遗物 + 1 地图线稿）、combat 1（猎犬线稿）、map 1（空容器，连线由 JS 生成）。
- 8 个 CSS 共用同一段 data URI `feTurbulence` 噪点纹理。
- 扫描线/网格/网点/斜纹/纸纹/暗角全部 CSS 生成（`repeating-linear-gradient`、`radial-gradient`、多层渐变、伪元素）。
- 发光/硬阴影全部 `box-shadow`（114 处），个别 `filter: drop-shadow`（19 处）。

---

## 8. 布局

| 页面 | 设计尺寸 | 缩放方式 |
|---|---|---|
| `index` | 1280×720 stage | JS `wrap.clientWidth/1280` |
| 8 个游戏页 | **1920×1080**，可切 **1920×1200**（16:10） | JS `min(innerW/1920, innerH/1080)` + `transform: scale` |
| `hero-p5` | 1920×1080 | 同上 |

- `position:absolute` 259 处方；flex 151、grid 54。
- 只有 `styles.css` 有真正的宽度断点；游戏页无媒体查询，靠整体缩放。
- 单位几乎全为 `px`（无 `rem`、无 `vh`，仅 1 处 `vw`）。
- 16:10 版在 `combat/map/shop/reward/event/rest/treasure` 的 JS 里通过 `data-ratio` + 高度 1200 实现；`combat.js` 里定义了 21:9 但不可达（死配置）。

**迁移结论**：1920×1080 基准与塔1 天然对齐；16:10 稿可直接作为安全区参考。

---

## 9. `clip-path` 复杂度

| 复杂度 | 例子 | 建议 |
|---|---|---|
| 4–6 点 | 切角按钮/面板（`.endturn`、`.btn`、`.p5-row`、`.relic`、六边形格挡、斜带） | 9-patch 或 `PolygonSpriteBatch` |
| 7–9 点 | 玩家/敌人身体、商人袍形 | 预渲染 PNG |
| 12–14 点 | P5 笔刷边缘（`.brush-top/bottom`）、篝火火焰（`.flame`） | 预渲染 PNG |
| 50+ 点 | 仅 `versions/h1-p5` 的撕纸标题（主文件已弃用） | 导出 PNG |

**宽度相关的 `calc()` 切角**（`.endturn`、`.p5-row`、`.btn`、`ef` 系列）不能用一个静态图覆盖所有尺寸 → 必须 9-patch 或按宽高重算顶点。

---

## 10. 文字

- 字体分工：Oswald（拉丁标签/数字）、Smiley Sans（中文标题）、Saira（EDGE）、系统字体栈（正文：Segoe UI → Microsoft YaHei → Noto Sans SC）。
- 字号跨度 6px–177px；大量 6/7/8/9px 微型标签。
- 字距：大写拉丁 `.12em–.34em`，超大标题负字距 `-.03em–-.055em`。
- 中文文案量：HTML 源码 CJK 约 4785 字，其中 index 评审文案 3147，8 个游戏页合计约 1638。
- `-webkit-text-stroke` 8 处（镂空拉丁标题）→ 游戏内需 FreeType 描边或导出 PNG。
- 竖排 `writing-mode: vertical-rl` 6 处（侧注、书脊、商人标签）→ 需逐字绘制或旋转。

---

## 11. 三类清单

### 可直接导出复用

- 3 张背景（建议重新导出 1920×1080 或更高，当前源图偏小）
- 7 套角色 + 残影 + Q 头像、P5 巨手/人物/投影
- 内联 SVG 可导出为 PNG（遗物线稿、猎犬）
- `Saira.ttf`（OFL）

### 纯 CSS，需 Java 重画或烘焙

- 全部 `clip-path` 面板/切角/火焰/笔刷（36 处）
- 扫描线/网格/网点/斜纹/噪点/暗角（背景氛围层）
- 渐变与 `box-shadow`（160 + 114 处）
- hover/transition 交互
- 卡牌框、血条分段、能量球、六边形格挡
- 地图节点/连线、图例
- 竖排文字与镂空标题

### 依赖浏览器能力，需替换方案

| 能力 | 用量 | 游戏内方案 |
|---|---|---|
| `clip-path: polygon` | 36 | 9-patch / 预渲染 PNG / 多边形绘制 |
| `filter: blur/drop-shadow/grayscale/brightness` | 30+ | 预烘焙；实时模糊放弃 |
| `backdrop-filter: blur` | 7 | 不透明/半透明底板替代 |
| `mix-blend-mode` | 12 | 预合成纹理或 `setBlendFunction` 近似 |
| `mask-image: linear-gradient` | 3 | alpha 渐变纹理叠加 |
| `-webkit-text-stroke` | 8 | FreeType `borderWidth` 或导出 PNG |
| 渐变 | 160 | 1px 拉伸 / Pixmap / 平铺纹理 |
| `writing-mode: vertical-rl` | 6 | 逐字绘制或旋转 |
| `@keyframes`/`transition` | 41/40+ | Tween |

---

## 12. 原型自身缺陷（迁移时要修，不是照抄）

1. `hero.js` 键盘 ↑ 从第 0 项回绕时传入 `-1`，选中态丢失（视觉 bug）。
2. `combat.js` 21:9 配置不可达。
3. 点击元素全是 `div`、无 `tabindex` → 键盘不可达。
4. 无 `:active` / `:focus` 状态。
5. `versions/README.md` 的"当前采用"与 live 文件哈希不一致。
6. 背景/人物源图分辨率低于展示尺寸，游戏内会糊。

---

## 13. 对迁移的影响

- 视觉标准以 8 个高保真页为准；`index` 只作参考，不是界面。
- 卡牌框架、遗物药水的"独立页"不存在，战斗页里已有 HUD 级视觉，可作基础。
- 角色素材属于原型自有装饰（AI 娘/Q 助手），与"不改角色原画"的项目边界不冲突，但**是否进游戏需要单独确认**。
- 背景与人物必须重新导出高分辨率，否则 1920 下会明显上采样。
