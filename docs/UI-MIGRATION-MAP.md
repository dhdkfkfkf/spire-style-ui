# 浏览器原型 → 塔1 迁移映射表

定位：浏览器版是**视觉标准**，不是代码来源。游戏内用 Java + LibGDX 重新实现绘制与交互。
所有"塔1 实现"列以 `docs/STS1-UI-TECH-REPORT.md` 的【实测】结论为前提。

## 1. 通用映射

| 浏览器实现 | 塔1 实现方向 | 具体做法 | 风险 |
|---|---|---|---|
| HTML 页面结构 | `UiPage` + 组件树 | 每个游戏界面一个 Page；结构在 Java 里重建，不解析 HTML | 低 |
| CSS 布局（flex/grid/absolute） | `UiLayout` | 设计坐标 1920×1080，锚点 + 边距 + 行/列容器；等比缩放 `min(scale,yScale)` | 中：16:10 下需安全区 |
| CSS 背景 `background-image` | `Texture` | `UiRenderer.drawTexture`；全屏背景按 cover 计算裁切 | 低 |
| CSS 背景 `linear-gradient/radial-gradient` | 烘焙 PNG 或程序绘制 | 首选预烘焙 PNG（一次生成，运行时零成本）；动态渐变用 `ShapeRenderer` 顶点色 | 低/中 |
| 纯色块 | `ImageMaster.WHITE_SQUARE_IMG` + `setColor` | 原版同款做法，零资源 | 低 |
| 边框 `border` | 九宫格贴图 | 预烘焙 9-patch PNG；`UiRenderer.drawNinePatch` | 低 |
| `border-radius` | 圆角九宫格 | 同上；不要用 shader 做圆角 | 低 |
| `box-shadow` | 预烘焙阴影 PNG | 半透明黑/彩色扩散图，按九宫格拉伸；不要逐帧模糊 | 低 |
| `filter: blur()` | 预烘焙模糊图 | 或降级为多层半透明描边；实时高斯不可行 | **需妥协** |
| `filter: brightness/saturate` | `sb.setColor` 染色 | 亮度/饱和度用染色近似；复杂调色需 shader | 中 |
| `backdrop-filter` | 无直接等价 | 用不透明底板替代，或截屏纹理 + 模糊（成本高，不建议） | **需妥协** |
| `mix-blend-mode` | `SpriteBatch` 混合模式 | LibGDX 默认 alpha 混合；加色/正片叠底需 `sb.setBlendFunction`，用完必须还原 | 中（【待验证】还原点） |
| `clip-path: polygon()` | 预烘焙多边形贴图 / `ShapeRenderer` 三角化 | 静态斜切一律烘焙成 PNG（含透明边）；动态遮罩用 `ScissorStack`（仅矩形） | **斜切必须烘焙** |
| SVG 图标 | 导出 PNG（多倍图） | 矢量在 LibGDX 无原生支持；导出 1x/2x 保证缩放清晰 | 低 |
| 内联 SVG 装饰 | 导出 PNG 或程序绘制 | 重复线条/网格用程序绘制更省显存 | 中 |
| Web Font (`@font-face`) | `FontHelper` 内置 CJK 字体 | 优先复用 `FontHelper.charDescFont` 等；自有字体用 `FreeTypeFontGenerator`，只生成实际字符 | 中（字重/字距受限） |
| 字重/字间距/行高 | 字体生成参数 + `GlyphLayout` | `FreeTypeFontParameter` 控字重；字距需自绘逐字（成本高） | **需妥协** |
| CSS `transition` | `UiAnimation` Tween | `Gdx.graphics.getDeltaTime()` 驱动，缓动函数内置 | 低 |
| `@keyframes` 循环动画 | `UiAnimation` 循环 Tween | 扫描线/呼吸光用时间函数直接算，不必建动画对象 | 低 |
| JS `requestAnimationFrame` 手写动画 | 同上 | 统一进 Tween 或 `update(dt)` | 低 |
| React/Vue 状态 | `UiPage.refreshFromGameState()` | 每帧或在关键事件后从原版对象读值；不做双向绑定 | 低 |
| DOM 事件 | `Hitbox` + `UiInput` | 悬停/点击用原版 `Hitbox`（读 `InputHelper.mX/mY`） | 低 |
| CSS `:hover` | `Hitbox.hovered` | 组件状态切换（贴图/染色/位移） | 低 |
| CSS `:active` | `Hitbox.clickStarted` | 按下态 | 低 |
| CSS `:disabled` | 组件 `enabled=false` | 不参与命中测试 + 置灰贴图 | 低 |
| CSS 弹出层 `z-index` | `UiManager` 分层 | 页面层（receiveRender）/ 顶层（receivePostRender）；组件内部按 z 排序 | 中：不能保证高于其他模组 |
| 页面切换动画 | `UiPage.onEnter/onExit` + Tween | 页面级淡入淡出/位移 | 低 |
| 响应式媒体查询 | 运行时判断宽高比 | `Settings.isSixteenByTen / isFourByThree / isLetterbox` 分支 + 安全区 | 中 |
| 滚动容器 | 自绘滚动列表 | `scrolledUp/Down` + 内容裁剪；裁剪用 `ScissorStack`（矩形） | 中：裁剪坐标需转换 |
| 拖拽 | `InputHelper.isMouseDown` + Hitbox | 仅用于自定义面板（如地图拖拽）；**不用于卡牌** | 高（卡牌走原版） |

## 2. 必须"重新实现"而非迁移的部分

| 项 | 原因 |
|---|---|
| 页面路由/状态机 | 浏览器是原生 DOM 页面跳转；游戏内要跟 `MainMenuScreen.screen` / `AbstractDungeon.screen` 同步 |
| 所有 hover/click 逻辑 | 浏览器事件模型不存在；改用 Hitbox |
| 文字自动换行/省略号 | CSS 排版能力无等价物；需按 `GlyphLayout` 计算并手动断行（中文按字断行，英文按词） |
| 滚动与裁剪 | 需自己做 scissor + 偏移 |
| 图层与遮罩 | CSS stacking context 无等价物；用绘制顺序 + 预烘焙遮罩 |
| 动画串联（delay/sequence） | 需自建时间轴（框架已含） |

## 3. 可以直接复用的资源

| 类型 | 内容 | 处理 |
|---|---|---|
| 背景 | `terminal-bg.png`、`combat-bg.png`、`map-bg-blue.png`（均 1216×832） | **必须重导出 1920×1080+**，现状约 1.58× 上采样 |
| 角色装饰 | 7 套 `char-*.png` + `-red` 残影 + `-q` 头像（338×626 / 450×559） | 需重导出到展示尺寸 1:1；是否进游戏待确认 |
| P5 素材 | `p5-hand.png`、`char-chatgpt-p5*.png` | 仅 P5 概念稿使用，默认风格不打包 |
| 字体 | `Saira.ttf`（OFL）、Oswald/Smiley Sans 等 woff2 | woff2 不能直接用；需转 ttf/otf 或子集化，并确认授权 |
| 线稿图标 | index/combat 内联 SVG（遗物、猎犬、剪影） | 导出 PNG；地图连线改为 `ShapeRenderer` |
| 烘焙图 | 由 CSS 导出的面板/斜切/阴影/噪点 | 需写导出脚本，目前不存在现成资源 |

## 4. 需要替换方案的效果（视觉上必须妥协或换做法）

| 能力 | 原型用量 | 处理 |
|---|---|---|
| `clip-path: polygon` | 36 处 | 静态烘焙 PNG；宽度相关切角用 9-patch |
| `filter: blur/drop-shadow/grayscale/brightness` | 30+ 处 | 预烘焙阴影/灰度图；实时模糊放弃 |
| `backdrop-filter` | 7 处 | 不透明底板替代 |
| `mix-blend-mode` | 12 处 | 预合成纹理，或 `setBlendFunction` 近似并还原 |
| `mask-image: linear-gradient` | 3 处 | alpha 渐变纹理叠加 |
| `-webkit-text-stroke` | 8 处 | FreeType `borderWidth` 或标题导出 PNG |
| `writing-mode: vertical-rl` | 6 处 | 逐字绘制或旋转 90° |
| 渐变 / `box-shadow` | 160 / 114 处 | 1px 拉伸、Pixmap、平铺纹理、预烘焙阴影 |
| `@keyframes` / `transition` | 41 / 40+ | Tween / 时间函数 |
| `:hover` | 41 条 | `Hitbox.hovered` |

补充说明：

1. **实时高斯模糊 / backdrop-filter**：改为预烘焙模糊贴图（静态场景）或放弃。
2. **复杂 `clip-path` 斜切**：改为 PNG 烘焙；代价是缩放时边缘质量与显存。
3. **`mix-blend-mode` 正片叠底/滤色**：可用混合函数近似，但要控制状态恢复。
4. **任意字重 + 精确字距**：只能用有限字体组合近似。
5. **CSS 动画曲线（cubic-bezier）**：可精确复刻，成本低（Tween 支持任意贝塞尔）。
6. **原型缺口**：`:active`/`:focus` 为 0 处，按下态、禁用态、焦点态需**新设计**而非迁移。

## 5. 资源导出规范（给后续美术/导出脚本用）

- 设计基准：1920×1080，导出 1x 与 2x（3840×2160）。
- 九宫格面板：标注 4 条切分线（左/右/上/下），导出时保留 1px 透明边避免采样溢出。
- 所有带斜切/圆角/发光的面板：**必须连同阴影一起烘焙进 PNG**，不要在游戏里实时合成。
- 图标：正方形，1x 尺寸取 8 的倍数（便于对齐）。
- 字体：中文优先不打包；确有需要时只打包用到的子集（subset）。
