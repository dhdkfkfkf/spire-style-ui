# UI 基础框架设计（草案 v0.1）

前置事实全部来自 `docs/STS1-UI-TECH-REPORT.md` 的【实测】结论，不引用未经确认的 API。

设计目标：**一页一页接管**，任何一页都可以退回原版；框架自身不承担"重写游戏逻辑"。

---

## 1. 设计约束（由已确认事实推导）

1. 绘制只能在 BaseMod 的两个订阅里，或 patch `CardCrawlGame.render`；
   两者都在 `SpriteBatch.begin()` 之后 → **框架不自己 begin/end**（仅自建 batch 的离屏/遮罩例外）。
2. `receiveRender` 位于原版界面之上、popup/光标之下 → **页面内容画在这里**，弹窗类画在 `receivePostRender`。
3. `Settings.WIDTH/HEIGHT` 是玩家分辨率，设计稿是 1920×1080 → 框架必须有**设计坐标 → 世界坐标**的转换层。
4. `Hitbox` 直接吃 `InputHelper.mX/mY`，与绘制同空间 → 输入层必须复用 `Hitbox`，不自造坐标换算。
5. 原版 `render` 与 `update` 解耦 → **接管可视区 ≠ 接管输入**；每个页面必须声明原版输入策略。
6. `BaseMod` 其他模组也在同一订阅里画 → 框架**不得假设自己最顶层**，也不得全屏拦截鼠标。

---

## 2. 模块划分

```
spirestyle/
├─ SpireStyleMod            @SpireInitializer，装配
├─ ui/
│  ├─ UiBootstrap           implements PostUpdateSubscriber, RenderSubscriber
│  │                        唯一的 BaseMod 接线点：update → UiManager.update()，render → UiManager.render()
│  ├─ UiManager             页面栈 + 场景识别 + 输入分发 + 绘制分发
│  ├─ UiPage                页面基类（生命周期/构建/更新/绘制/输入策略）
│  ├─ UiComponent           组件基类（bounds/visible/enabled/z/update/render/hitTest）
│  ├─ UiInput               命中测试、悬停/按下/点击/拖动/滚轮、焦点、消费标记
│  ├─ UiLayout              1920×1080 设计空间 → 世界坐标；锚点、边距、等比缩放
│  ├─ UiRenderer            SpriteBatch 包装：贴图/区域/九宫格/纯色/文字/多边形
│  ├─ UiAssets              Texture/BitmapFont/Atlas 缓存（按 key，幂等 dispose）
│  ├─ UiTheme               颜色、字体、间距、组件样式（接现有 StylePalette）
│  ├─ UiAnimation           时间轴 + Tween + Easing（无第三方依赖）
│  └─ widgets/              UiPanel / UiButton / UiLabel / UiImage / UiBar / UiScrollList
├─ ui/pages/                每个游戏界面一个 Page（MainMenuPage、CombatHudPage…）
├─ ui/adapters/             每个页面配一个 Adapter：负责隐藏原版元素、接管原版输入
└─ patches/                 贴图接管（现有 ImageMasterPatches）+ 逐界面 render/update 补丁
```

**只有 `UiBootstrap` 认识 BaseMod。** 其余模块是纯 Java/LibGDX，可单测（除 GL 调用）。

---

## 3. 关键类职责与调用关系

```
BaseMod(PostUpdate) → UiBootstrap → UiManager.update()
                                    ├─ UiInput.beginFrame()      // 读 InputHelper
                                    ├─ sceneRouter: 当前是 MainMenuScreen 还是 AbstractDungeon
                                    ├─ activePage.update(dt)     // 内含组件 update
                                    └─ UiInput.endFrame()        // 消费标记复位

BaseMod(Render)     → UiBootstrap → UiManager.render(sb)
                                    ├─ UiRenderer.begin(sb)      // 记录并复位颜色/混合
                                    ├─ page.render(sb)           // 组件按 z 排序
                                    └─ UiRenderer.end(sb)        // 还原 Color.WHITE、shader
```

### UiManager

- `push/pop/replace(page)`，页面进入/退出调用 `onEnter/onExit`。
- `resolveScene()`：读 `CardCrawlGame.mode` / `AbstractDungeon.screen` / `MainMenuScreen.screen`
  决定当前该激活哪个 Page（未实现 → 不激活，原版照常显示）。
- 绘制分两层：`renderBelowPopups`（页面）与 `renderTop`（模态/提示）。
- 不直接持有 Texture/BitmapFont，全部经 `UiAssets`。

### UiPage

- `void build()`：一次性构建组件树；`void refreshFromGameState()`：从原版读数据填 UI。
- `void update(float dt)` / `void render(SpriteBatch sb)`。
- `InputPolicy originalInput()`：`KEEP | DISABLE | MIGRATE`，由 Adapter 落实。
- 页面不写 patch 代码；patch 只在 Adapter 里。

### UiLayout（核心）

- 设计空间固定 `1920×1080`（与 `Settings.scale/yScale` 的基准一致）。
- `float sx = Settings.WIDTH / 1920f; float sy = Settings.HEIGHT / 1080f; float s = min(sx, sy);`
- 提供 `Rect design(float x, float y, float w, float h)` → 世界坐标 `Rect`：
  - x/y 按左上角语义书写，内部转成 LibGDX 左下角；
  - 等比模式下统一乘 `s`，并以设计安全区中心对齐（避免 16:10 拉伸）。
- 提供锚点：`ANCHOR_TL/TC/TR/CL/CC/CR/BL/BC/BR` + 偏移。
- 所有组件坐标只写设计值；**禁止在组件里直接写 `Settings.scale`**。

### UiInput

- 每个组件持一个 `Hitbox`（复用原版类，坐标已是世界坐标）。
- `beginFrame()`：缓存 `InputHelper.justClickedLeft / justReleasedClickLeft / isMouseDown / scrolledUp/Down`。
- 命中顺序：按 `z` 从高到低；命中即 `consumed=true`。
- `consumed` 只影响**框架内部**（弹窗吃掉下层点击）；对原版输入不做拦截（见约束 6）。
- 拖动：`UiComponent.draggable` + `dragStart/dragMove/dragEnd`，仅在页面声明 `DISABLE` 原版输入时启用。

### UiRenderer

- `drawTexture(Texture, Rect, Color)`、`drawRegion(TextureRegion, Rect, ...)`、`drawNinePatch(...)`。
- `drawText(BitmapFont, String, Rect, Align, Color)`：内部转 `FontHelper.renderFont*` 或 `GlyphLayout` 居中。
- `drawPolygon(float[] xy, Color)`：用 `ShapeRenderer` 或预烘焙贴图；**二选一由阶段 5 实测决定**。
- `pushClip/popClip`：`ScissorStack`（【待验证】与 FitViewport 的配合）。
- 进入时保存 `sb.getColor()`，退出时恢复 `Color.WHITE`，绝不留下脏状态。

### UiAssets

- `Texture texture(String key, Supplier<Texture>)`：进程级缓存；失败返回 null 且记录一次，不反复重试。
- 字体：默认复用 `FontHelper` 的 CJK 字体；自定义字体懒加载，只生成用到的字符。
- `dispose()` 幂等，供热重载/退出时调用。

### UiAnimation

- `UiTween.of(target, property).to(value).duration(ms).easing(Easing.outCubic).start()`
- 时间源统一 `Gdx.graphics.getDeltaTime()`（与游戏帧同步）。
- 支持 `delay / loop / yoyo / onComplete`；动画对象由 Page 持有，页面退出时统一 kill。

### UiTheme

- 颜色/字体/间距来自 `StylePalette`（已有 SURVEY/DARKWOOD/AMBER）+ 新增 UI 专用 token。
- 组件样式：`ButtonStyle { normal, hover, pressed, disabled, font, fontScale, textColor... }`。

---

## 4. 接管模型（Adapter：每页一个）

```java
interface ScreenAdapter {
    boolean isActive();                 // 当前游戏状态是否归我管
    void onActivate();                  // 隐藏原版元素 / 迁移 hitbox
    void onDeactivate();                // 恢复原版
    InputPolicy originalInput();
}
```

规则：

1. **先视觉、后输入**：第一阶段只换贴图/叠绘；确认视觉后再动 hitbox。
2. 隐藏原版元素时，只 patch **具体子绘制**（如 `TitleBackground.render`、`MenuButton.render`），
   不 patch 整个 `MainMenuScreen.render`，以免连带隐藏其他模组注入的按钮。
3. 需要整体接管时，`onActivate()` 必须显式处理原版输入（禁用/迁移），并在 `onDeactivate()` 还原。
4. 其他模组的 UI 一律不动、不遮；框架不注册全屏鼠标拦截。

---

## 5. 目录结构与现有代码的关系

- 保留：`StyleTheme/StyleConfig/StyleModules/StylePalette/ImageMasterPatches`。
- `ImageMasterPatches` 继续做"独立贴图"层（能量球、顶栏、按钮板）。
- 新增 `patches/cards/CardRegionPatches`：**替换 `ImageMaster` 的 public static `AtlasRegion` 字段**
  （`CARD_ATTACK_BG_*`、`CARD_*_ORB`…），这是卡框换皮最省事的路线（已在技术报告确认字段可见）。
- 新增 `ui/` 与 `ui/pages|adapters`。

---

## 6. 明确不做的事

- 不引入第三方 UI 框架（scene2d.ui 不接管原版输入，且与 Hitbox/相机体系冲突，成本大于收益）。
- 不把 HTML/CSS 逐条翻译成 Java。
- 不在框架层重写战斗逻辑（拖牌、目标选择、结算）。
- 不做全屏鼠标拦截。
