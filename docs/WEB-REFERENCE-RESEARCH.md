# Web 参考研究：Persona 5 / 绝区零 → 塔1 UI

研究日期：2026-12-09。  
方法：GitHub API / raw 文件静态阅读 + 官方站点 CSS + 线上 Demo。  
安全边界：**没有**执行任何仓库的 `npm install`、postinstall、Python 或可执行文件；没有复制任何游戏素材。  
标记：**[验证]** 来自实际文件/接口；**[推断]** 为基于结构的判断；**[官方]** 来自官方站点 CSS/页面。

---

## 0. 结论先行

- **纯 P5 不适合塔1全量换皮**：红场 + 网点 + 旋转在菜单/结算极强，但在 40 分钟以上的战斗里会造成视觉疲劳，信息密度也压不住。
- **纯绝区零不适合全量**：黄黑工业语言在 HUD、商店、宝箱极有冲击力，但地图、图鉴、设置会被噪点淹没。
- **推荐 C 系列融合**：深色底承载信息，红只标“当前操作”，蓝只标“战斗信息”，黄只标“奖励/稀有度”。P5 的斜切与网点留在标题层，P3R 的克制排版用于正文，P4 的黄用于奖励高光。
- 代码层面只有 **persona-5-skills** 与 **zenless-ui** 是 MIT，可少量复用；其余仓库无许可证或含游戏素材，只能看效果。

---

## 1. Persona 官方设计语言（硬数据）

### 1.1 Persona 5 / Royal

来源：`persona5.jp`、`p5r.jp` 官方 CSS；Eurogamer 对桥野桂的采访；Wikipedia 引用的 CEDEC / Famitsu 资料。

| 项 | 值 | 性质 |
| --- | --- | --- |
| 主红 | `#E90000`（整块背景，不是细 accent） | [官方] |
| 暗红 | `#BF0000` | [官方] |
| 墨色 | `#393939` | [官方] |
| 纸白 | `#F9F9F9` | [官方] |
| 拉丁标题 | Oswald（condensed grotesque） | [官方] |
| 正文 | Helvetica Neue / Yu Gothic | [官方] |
| 选中态 | `translate(±5px,-3px) rotate(±2deg)` | [官方] |
| 快速反馈 | `0.1s cubic-bezier(.645,.045,.355,1)` | [官方] |
| 全屏淡入 | `0.8s cubic-bezier(.445,.05,.55,.95)` | [官方] |
| 抖动 | `hurueru`：`translate(2px,2px) rotateZ(±2deg)`，高频短促 | [官方] |

设计规则：
- 红、黑、白三色为主，HP/SP 是唯一允许的额外色（[二手，CEDEC/Famitsu]）。
- 斜切、撕纸、网点、叠纸；但桥野桂明确说过早期斜得太狠“太过头了”，后来把正文转回水平（[采访]）。
- **可迁移结论**：装饰只放标题/呼号；卡牌与正文必须水平、可读。

### 1.2 Persona 3 Reload

| 项 | 值 |
| --- | --- |
| 主海军蓝 | `#1D384A`（出现 31 次） |
| 深蓝 / 中蓝 / 浅蓝 | `#034572` / `#5BA4D7` / `#E5EEF6` |
| 信号色 | `#FAF6A6` 黄、`#FF5268` 珊瑚、`#86EDFC` 青、`#93CC96` 绿 |

- 风格是“沉入水中”：深蓝底、浅色文字、半透明信息板、水平细线。
- 动效比 P5 慢、软；导航响应性沿用 P5（[二手，Persona Central 采访]）。
- **结论**：最适合长时间阅读，但个性最弱。

### 1.3 Persona 4 Golden

| 项 | 值 |
| --- | --- |
| 黄 | `#FEFC09` / `#FFF32F` |
| 天蓝边框 | `#4EA7F9`（4px 实线） |
| 墨 / 纸 / 灰 | `#2A2A2A` / `#F4F4F4` / `#707070` |

- 黑底、黄前景、蓝边框；电视/午夜频道母题。
- **结论**：黄色只适合做“奖励/高光”，不能铺满信息区。

### 1.4 Catherine: Full Body

- 黑 + 热粉 + 白；粉色作为主场面，营造“性感、kitsch”的氛围（[二手，Dengeki 采访]）。
- 以电视节目《Golden Playhouse》为框架：下三分之一、ON AIR 标签、主持过场。
- 几何来自推箱子：硬 90°、强垂直、对称舞台。
- 字体无公开资料，不要断言具体字体名。

---

## 2. 四个 Persona 仓库（源码级）

### 2.1 `cooperchx-waihei/persona-5-skills` — MIT，纯静态，最安全的视觉规范源

- 许可：`LICENSE` 为标准 MIT，README 另有粉丝免责声明，不含游戏素材。
- 结构：4 个独立 HTML（`ai_2026_persona5_style.html`、`ai_2026_p5r_system_menu.html`、`ai_2026_p5r_horizontal_slides.html`、`ai_2026_persona5_ultimate.html`），无构建、无依赖。
- 实际技法（读源码）：
  - 网点：`radial-gradient(var(--p5-red) 20%, transparent 20%)`，`background-size: 15px 15px`。
  - 红条：`rotate(-5deg) skew(-10deg)` + `box-shadow: 10px 10px 0`。
  - 标题：jagged `clip-path: polygon(...)` + `skewX(-15deg)`。
  - 进场：`scale(3) rotate(20deg) skew(30deg) brightness(5)` → 正常，`cubic-bezier(0.17,0.84,0.44,1)`。
  - 系统菜单：白色斜板 `rotate(-15deg)`、阶梯 `margin-left: 0/2/4/6/4/2vw`、选中 `skewX(-20deg) scale(1.15) translateX(2vw)`。
  - 指针：青色菱形 `clip-path: polygon(50% 0,100% 50%,50% 100%,0 50%)`。
- 问题：两个文件外链 `transparenttextures.com`，离线会缺纹理；CSS 在四个文件里重复。
- **建议**：作为 P5 方向的“设计规范 + CSS 配方”参考；可复用少量 CSS，保留 MIT 声明。

### 2.2 `Hunkak03/persona5-web` — MIT + 免责声明，但构建已断

- 许可：MIT 正文存在，附 Atlus IP 免责声明，GitHub 因此报 `NOASSERTION`。
- 结构：React 19 + Vite 8 + framer-motion；`src/components/P5Menu.jsx`、`P5MenuItem.jsx`、`P5VideoBackground.jsx` 等。
- 可复用点：
  - `P5MenuItem.jsx`：每个字母单独 `<span>`，交替 `--rotation: ±3deg`、`--y-offset: ±2px`；选中时叠两层 SVG 多边形（红 + 青，`mix-blend-mode: screen`）。
  - `App.css`：`clip-path: polygon(4% 0,100% 0,96% 100%,0 100%)` 的行。
- 风险（已验证）：
  - `src/App.jsx` 引用 `src/assets/sounds/{hover,bgm,select}.mp3`，仓库里没有这些文件；Vite 静态导入会在构建时失败。
  - `.claude/settings.local.json` 提交了一个疑似 `sk-or-v1-...` token，**不要复用该文件**。
  - 8.3MB 背景视频；只有两次提交，README 与实际不符。
- **建议**：只读参考逐字错位与双 SVG 选中板；不要作为依赖。

### 2.3 `ant-8/persona-menu` — 无许可证，205MB，游戏素材搬运

- 许可：根目录无 `LICENSE`；`package.json` 写 ISC 但没有授权文本；GitHub `license: null`。仓库已归档。
- 结构：自定义 `uni` 框架；真正的入口是预构建的 `build/index.html`，可直接用 `python -m http.server` 在 `build/` 里起。
- 实现：菜单动效不是 CSS/JS 画的，而是**整屏视频换场**；`MenuGameScreen.uni` 等叠 base 循环视频 + 4 个转场视频，`z-index` 切换，`ended` 后复位；CSS 只补 `slide-in/out`、`wiggle`、`spin`。
- 风险：README 明说“Background scenes are used from the original game”；仓库含约 35MB 游戏视频/音频、UI sprites、游戏字体；无许可证。
- **建议**：只看转场节奏与 1280×720 舞台缩放；**不要复用任何文件**。

### 2.4 `acomarcho/persona-5-chatbot` — 无许可证，动效工程最强

- 许可：无 `LICENSE`，GitHub `license: null`。字体 `optima_nova_black.ttf` 是商业字体。
- 结构：TanStack Start + Router + Query、React 19、Tailwind v4、GSAP 3.14；`src/components/{ChatBubble,UserChatBubble,ImProfile,BubbleConnectors,SakuraField}.tsx`。
- 可借鉴（读源码）：
  - `BubbleConnectors.tsx`：callback ref + `ResizeObserver` 量 DOM，画 SVG `<line>`，`stroke-width: 30`，投影 `drop-shadow(12px 12px 0 #880000)`。
  - `clip-path: polygon(0% min(10%,12px), 100% 0%, 100% 100%, 0% max(97%, calc(100% - 12px)))`：像素上限的斜切，避免小尺寸下切太多。
  - GSAP：气泡 `scaleX 0.5→1`，`back.out(1.7)`，0.5s；图片 `scale 0→1` 0.5s；花瓣 20–34s 线性循环。
- 风险：无许可证、角色立绘/字体可能未授权、运行时需要 `FIREWORKS_API_KEY`。
- **建议**：只读学习动画组织与 DOM 测量；不要复制代码/素材。

---

## 3. 四个绝区零仓库（源码级）

### 3.1 `ChrisChan13/zenless-ui` — MIT，代码复用性最高

- 许可：MIT，`package.json` 一致。
- 结构：Vue 3.4 + Vite 5 + SCSS；`packages/` 下约 30 个组件；`packages/theme/var.scss` 是唯一 token 源。
- 关键 token：
  - `$--color-primary: #008bff`
  - ether `#fe427e`、fire `#ff5522`、electric `#2eb6ff`、ice `#98eff0`、physical `#f0d12a`
  - 渐变黄绿 `#ffea00 → #91bc00`
  - 尺寸缓动 `0.33s cubic-bezier(1,0,0.5,1)`；flash `0.07s linear ×3`；胶囊圆角 `9999px`
- 图案 mixin：`chessboard-background`、`grid-pattern-background`、`linear-pattern-background`、`button-border`（多层 inset）、`widget-knob`（conic-gradient）。
- 动效：
  - `packages/theme/animation.scss`：`z_ani_skew_size`（`skew(-20deg)`）、`z_ani_size`、`z_ani_color`、`z_ani_border_color`、`z_ani_loading`。
  - `src/utils/animate-sync.js`：requestAnimationFrame 按 `startTime` 排序 `document.getAnimations()`，把同名 ZZZ 动画的 `currentTime` 锁到同一相位——**全页按钮同步闪烁**。
  - `tabs.scss`：选中 Tab 用 `::before` + `skew(-20deg)`。
  - `modal.scss`：`scaleY 0→1` 0.14s、`translateX 100%→0` 0.14s、0.07s 白闪。
- 可复用：`theme/var.scss`、`theme/animation.scss`、`button/button.scss`、`tabs/tabs.scss`、`pattern/pattern.scss`、`modal/modal.scss`。
- 风险：文档页 `examples/layouts/default.vue` 外链 miHoYo 官方 MP4/封面；仓库本身很小，无大量盗用素材。
- **建议**：唯一可以“读 + 少量复用”的 ZZZ 代码库；保留 MIT 声明。

### 3.2 `KawaYiLab/InterKnot-Web` — 不存在

- `GET /repos/KawaYiLab/InterKnot-Web` → 404。
- 用户 `KawaYiLab` 存在，但公开仓库里没有这个项目；没有重命名跳转，也没有 Wayback 快照。
- **结论**：已删除或转私有；不要把它当依据。同名替代 `HKLHaoBin/InterKnot-Web`（MIT，21MB）未核验，只能作为候选。

### 3.3 `AKindWorld/ZZZ-Chat` — 无许可证，视觉参考强

- 许可：无 `LICENSE`；`package.json` 写 ISC，README 称开源，实际无授权文本。
- 结构：React 18 + Vite 5 + Tailwind 3.4；`src/App.jsx` 1187 行（110KB）承载全部 UI。
- 视觉：
  - 黄 `#FFD613` / `#fadc00`、蓝 `#1c55e3`、红 `#BF2005`；`rounded-full` 胶囊、`rounded-xl` 面板、`border-4` 粗边。
  - 背景：三层 `-rotate-[30deg]` 的超大 “ZERO ZONE / ZENLESS” 文字，`#scroll-text` 30s 无限循环，`cubic-bezier(0.62,1.82,1,-0.27)`（过冲缓动）。
  - `public/font/inpinhongmengti.ttf` 1.9MB；素材多为游戏图。
- 风险：无许可证；单体 JSX、未使用 `gsap` 依赖、编辑系统消息会污染模块级数组；1.9MB 字体。
- **建议**：只读参考 DM 版式与斜向跑马灯；不要复用代码/素材/字体。

### 3.4 `RainmeoX/zzz-yixuan-webui` — 无许可证，静态但名不副实

- 许可：无 `LICENSE`，README 声称 MIT；实际 all rights reserved。
- 结构：原生 HTML/CSS/JS，零依赖；`index.html` + `css/style.css` + `js/app.js`；可直接 `python -m http.server`。
- Token（`css/style.css`）：
  - `--zzz-yellow #FFD100`、`--zzz-yellow-bright #FFE600`、`--zzz-yellow-dim #B89B00`
  - `--zzz-black #0A0A0A`、`--zzz-dark #141414`、`--zzz-gray #1F1F1F`
  - `--zzz-cream #F5F5F5`、`--zzz-red #FF3D00`、`--zzz-cyan #00E5FF`
- 布局：三栏（头像/聊天/右栏），1200px 折两栏、768px 折单栏 + 抽屉；50px 网格、`backdrop-filter: blur(10px)` 顶栏。
- 动效：`fadeIn 0.3s`、`slideInLeft/Right 0.4s`、`glow 3s`、`pulse 2s`、`bounce 1.4s`、按钮扫光 0.5s。
- 风险：README 声称流式/Markdown/RAG 开关，但代码里是 `await response.json()`、无 Markdown 渲染、开关未进请求体；两张角色图字节完全相同（重复 713KB）；无授权文件。
- **建议**：只读参考 token 与三栏响应式；不要复用。

---

## 4. 视觉参考 vs 技术复用

| 仓库 | 视觉参考 | 技术复用 | 许可 |
| --- | --- | --- | --- |
| persona-5-skills | 高 | 中（少量 CSS） | MIT |
| persona5-web | 中高 | 低（构建断、含 token） | MIT + 免责 |
| persona-menu | 高（原版转场） | 无 | 无 |
| persona-5-chatbot | 高（动画） | 无 | 无 |
| zenless-ui | 中高 | 高 | MIT |
| InterKnot-Web | — | — | 不存在 |
| ZZZ-Chat | 高（DM 版式） | 低 | 无 |
| zzz-yixuan | 中 | 低 | 无 |

**Web 代码 ≠ 塔1模组实现。** 以上只能提供视觉规则、动效曲线、组件结构；塔1最终要落在 Java 8 + ModTheSpire 补丁 + libGDX 绘制上（见 `SPEC.md` 与技术可行性报告）。

---

## 5. 两套塔1概念设计

### 5.1 E · Persona 5 深度（提案中可切换）

**设计命题**：让玩家一眼认出“这是 P5”，但只在需要情绪爆发的界面使用。

- 色板：红场 `#E90000`、黑 `#393939`、纸白 `#F9F9F9`、信号黄 `#FEFC09`；HP 绿是唯一功能色。
- 字体：Oswald / Impact 级别窄体标题 + Helvetica Neue 正文；标题全大写、紧字距；正文不倾斜。
- 版式：斜切红条、撕纸白板、网点圆、阶梯菜单、±2° 旋转；正文与卡牌文字保持 0°。
- 六屏：
  - 主菜单：红场 + 黑色阶梯菜单 + 白色纸片标题。
  - 战斗 HUD：白顶栏、黑字、绿色 HP；红场只做背景，降低网点密度。
  - 卡牌：白纸卡 + 黑边 + 红/黄类型条；稀有度整圈描边。
  - 遗物/药水：白底黑线图标 + 黄/红稀有度；tooltip 像档案卡。
  - 地图：红场 + 黑色节点 + 白色路径；节点类型用形状而非颜色。
  - 商店：白纸货架 + 黑色价签 + 黄色折扣贴纸。
- 动效：0.1s 选择；面板 0.25–0.3s；全屏淡入 0.8s；`hurueru` 只用于暴击/弱点。
- 优点：辨识度最高，菜单/结算/奖励极强。
- 缺点：红场长时间战斗疲劳；信息密度高的界面需要大量对比度补丁；与塔1暖色卡面冲突最大。

### 5.2 F · 绝区零（提案中可切换）

**设计命题**：把塔1的战斗与商店做成“绳网终端 / 工业 HUD”，地图与百科退回低噪线框。

- 色板：黄 `#FFD100`、黑 `#0A0A0A`、奶油 `#F5F5F5`、青 `#00E5FF`、红 `#FF3D00`。
- 字体：重型斜体无衬线（Arial Black / Impact 级）+ 系统中文黑体；数字用窄体。
- 版式：圆角厚板、胶囊 Tab、黄黑警示条、胶带/条码、TV 扫描线；卡片 12–14px 圆角、粗边。
- 六屏：
  - 主菜单：深色底 + 黄色巨型斜块 + 圆角菜单板 + 粉色贴纸。
  - 战斗 HUD：黄黑顶栏、青色信息、红色意图；扫描线只做 4–5% 透明。
  - 卡牌：深色厚板 + 黄边 + 青色类型条；费用为黄色圆牌。
  - 遗物/药水：深色圆角底座 + 霓虹描边；药水液体保留功能色。
  - 地图：低饱和线框 + 黄色当前路径；不要全屏扫描线。
  - 商店：黄黑货架 + 条码价签 + 圆角商品卡。
- 动效：按钮 0.07s 闪 3 次、Tab 斜切、面板 0.14s 切入；可做全局相位同步，但必须可关。
- 优点：HUD/商店/宝箱冲击力最强；黄黑状态色非常清晰。
- 缺点：地图/百科/设置容易噪；长时间高饱和黄色也会疲劳；与塔1的羊皮纸/暖色差异大。

---

## 6. 与 A–D 的对比（回答“哪套能覆盖全部界面”）

| 方案 | 六屏覆盖 | 一致性 | 长时舒适 | 辨识度 | 成本 | 结论 |
| --- | --- | --- | --- | --- | --- | --- |
| A P5 红黑 | 6/6 | 高 | 中低 | 极高 | 中 | 菜单/结算/奖励最佳 |
| B P3R 蓝黑 | 6/6 | 高 | 高 | 中 | 低 | 最耐看，个性最弱 |
| **C 系列融合** | **6/6** | **高** | **高** | **高** | **中** | **推荐主方案** |
| D 自由创作 | 6/6 | 高 | 高 | 中高 | 中高 | 最贴塔1 |
| E P5 深度 | 6/6 | 高 | 低 | 极高 | 中 | 只做局部高光 |
| F 绝区零 | 6/6 | 中高 | 中 | 高 | 中高 | HUD/商店最佳 |

**推荐：C 系列融合。** 理由：

1. **覆盖完整**：深色底 + 三层信息结构能同时容纳主菜单、战斗、卡牌、地图、商店、奖励，不需要为某一屏换一套底色。
2. **一致性强**：红=操作/焦点，蓝=信息/战斗，黄=奖励/稀有度；三色分工固定，跨界面可迁移。
3. **长时舒适**：没有全屏红场或全屏黄黑；强调色只占 10–15%，正文保持水平、低饱和。
4. **保留塔1原画**：深色底 + 暖色卡面/遗物不冲突；P5 的红只做强调，不会压过卡图。
5. **可扩展**：以后要加 P5 红场主题或 ZZZ 黄黑主题，可以作为“皮肤包”叠加，而不是重做骨架。

**P5 深度的正确用法**：主菜单、结算、Boss 登场、奖励揭晓、抽到稀有卡。  
**绝区零的正确用法**：战斗 HUD、商店、宝箱、按钮反馈、连击/暴击提示。  
**不要把两者铺满全量界面**——这是长期游玩舒适度的关键。

---

## 7. 长期舒适度规则

1. 正文与卡牌文字 0°；旋转只用于标题、贴纸、呼号。
2. 全屏强调色不超过 15%；红场/黄场只做短时界面。
3. 网点/扫描线透明度 ≤ 8%；可全局关闭。
4. 动效预算：选择 0.1s、面板 0.25–0.3s、全屏 0.8s；战斗内不做持续动画。
5. 状态色保留：HP 绿、格挡蓝、意图红、稀有度金；主题色不得覆盖功能色。
6. 所有装饰层 `pointer-events: none`；不改变点击热区。
7. 低配/晕动开关：关闭网点、扫描线、背景漂移。

---

## 8. 下一步

1. 在提案页选 C 为默认，E/F 作为可切换皮肤验证。
2. 技术切片：主菜单 + 顶栏，验证贴图路径覆盖、缩放、与 BaseMod/StSLib 共存。
3. 建立 token 文件（颜色/字体/间距/线宽/动效），代码与主题包共用。
4. 素材生产：AI 只做背景/纹理/剪影/光效；边框、按钮、图标、文字用 SVG/代码。
5. 先做 1920×1080 与 1280×720 两档验收，再补 16:10/4K。

---

## 9. 来源

- Persona 5 官方站与 CSS：https://persona5.jp/ 、https://persona5.jp/resources/css/pc_top.min.0b5b1863.css
- P5R 官方站与 CSS：https://p5r.jp/ 、https://p5r.jp/resources/css/index.04013140a5676614ea7d.css
- Eurogamer 采访：https://www.eurogamer.net/lets-talk-about-persona-5s-menus
- P3R 官方站与 CSS：https://p3re.jp/ 、https://p3re.jp/resources/css/top.0c2cecef7446eb034674.css
- P4G 官方站与 CSS：https://p-ch.jp/remaster/p4g/ 、https://p-ch.jp/remaster/p4g/resources/css/top.aa99e37769aa78783921.css
- Wikipedia Persona 5 / 3 Reload / 4 / Catherine（含其引用来源）
- persona-5-skills：https://github.com/cooperchx-waihei/persona-5-skills
- persona5-web：https://github.com/Hunkak03/persona5-web
- persona-menu：https://github.com/ant-8/persona-menu
- persona-5-chatbot：https://github.com/acomarcho/persona-5-chatbot
- zenless-ui：https://github.com/ChrisChan13/zenless-ui 、https://chrischan13.github.io/zenless-ui/
- ZZZ-Chat：https://github.com/AKindWorld/ZZZ-Chat 、https://zzz-chat.auraa.moe
- zzz-yixuan-webui：https://github.com/RainmeoX/zzz-yixuan-webui
- InterKnot-Web：`https://github.com/KawaYiLab/InterKnot-Web`（404）
