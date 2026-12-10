# 塔1 UI 绘制与接管技术调查报告

调查时间：2026-12-09
调查方式：直接读取本机 jar（javap 字节码 + 常量池），**不是**网上教程推断。
证据等级：

- 【实测】= 已从字节码/注解/常量确认
- 【待验证】= 尚未在游戏内运行验证，仅有静态依据

---

## 0. 环境

| 项 | 值 | 来源 |
|---|---|---|
| 游戏 | Slay the Spire 12-18-2022 | `desktop-1.0.jar`，`ModTheSpire.json` 声明 |
| BaseMod | 5.56.0 | `BaseMod.jar!/ModTheSpire.json` 【实测】 |
| ModTheSpire | 3.30.0 | BaseMod 声明依赖；`SpireReturn.Return()`（void 版）存在 【实测】 |
| StSLib | 已安装 | `1609158507/StSLib.jar` |
| JDK | jdk8u512-b09（含 javap） | 本机 |
| 反编译手段 | `javap -p -c` / `javap -v` + 常量池扫描 | 本报告全部证据 |

---

## 1. 如何在游戏内绘制自定义 UI

### 1.1 BaseMod 提供的绘制订阅（已确认）

| 接口 | 方法 | 实际插入点 | SpriteBatch 状态 | 层级 |
|---|---|---|---|---|
| `basemod.interfaces.RenderSubscriber` | `receiveRender(SpriteBatch)` | `CardCrawlGame.render` 中、`DrawMaster.draw(sb)` 调用**之前** | 已 `begin()`，投影矩阵已设 | 原版界面之上、DrawMaster/popup/光标之下 |
| `basemod.interfaces.PostRenderSubscriber` | `receivePostRender(SpriteBatch)` | `CardCrawlGame.render` 中、`sb.end()` 调用**之前** | 已 `begin()`，进入前写入 `Color.WHITE` | 最上层（连光标/黑边都在其下） |
| `basemod.interfaces.PreRenderSubscriber` | `receiveCameraRender(OrthographicCamera)` | `CardCrawlGame.render` 方法头 Prefix | 尚未 begin | 只能改相机，不能画 |

证据：

- `basemod/patches/com/megacrit/cardcrawl/core/CardCrawlGame/RenderHooks$RenderHook$Locator`
  使用 `Matcher.MethodCallMatcher(DrawMaster, "draw")` 【实测】
- `...$PostRenderHook$Locator` 使用 `Matcher.MethodCallMatcher(SpriteBatch, "end")`；
  `PostRenderHook.Insert` 里在 `publishPostRender` 前后各写一次 `sb.setColor(Color.WHITE)` 【实测】
- `CardCrawlGame.render()` 字节码顺序：`TimeHelper.update` → `update()` → `sb.setProjectionMatrix(camera.combined)` → `psb.setProjectionMatrix` → `glClear` → `sb.begin()` → 按 `GameMode` 渲染 `SplashScreen / MainMenuScreen / DungeonTransitionScreen / AbstractDungeon` → `DrawMaster.draw(sb)` → `cardPopup`/`relicPopup` → `TipHelper.render` → 淡出遮罩 → `GameCursor.render` → letterbox 黑边 → `sb.end()` 【实测】

**结论：两个订阅都不需要自己 `begin()/end()`；`receiveRender` 不是"最底层"，它画在当帧界面之上。**

### 1.2 其他可用绘制入口

| 入口 | 说明 | 证据 |
|---|---|---|
| `com.megacrit.cardcrawl.helpers.DrawMaster.queue(Texture, x, y, z, color)` | 把 Sprite 塞进游戏自己的绘制列表，`DrawMaster.draw` 按 z 排序后画完即清空 | `DrawMaster.draw` 字节码：`Collections.sort(drawList)` → 逐个 `render(sb)` → `drawList.clear()` 【实测】 |
| `DrawMaster.queue(Texture, x, y, z, width, color)` | 同上，可指定宽度 | 【实测】 |
| `@SpirePatch(clz=CardCrawlGame, method="render")` + `@SpirePostfixPatch` | 在 `sb.end()` **之后**执行，必须自己 `begin/end` | 【实测】 |
| `@SpireInsertPatch` + 自定义 Locator | 可插到任意调用点之间 | MTS 能力 【实测】 |
| `basemod.interfaces.ScreenPostProcessor` | 整屏后处理（shader），适合扫描线/辉光 | 接口 `postProcess(sb, region, camera)` + `priority()` 【实测】 |
| `basemod.abstracts.CustomScreen` | 局内自定义"屏"，由 BaseMod 接入 `AbstractDungeon` 的 CurrentScreen 分支，自带 `update/render/open/close` | `basemod/patches/.../AbstractDungeon/CustomScreenPatches$Render` 【实测】 |

### 1.3 绘制能力边界（LibGDX 通用能力，需游戏内验证）

- 自定义 `Texture`：`sb.draw(texture, x, y, w, h)` —— 【实测】原版就这么画（例如 letterbox 用 `ImageMaster.WHITE_SQUARE_IMG`）。
- `TextureRegion` 裁切 / 旋转 / 缩放：`SpriteBatch.draw(region, ...)` 重载可用，属 LibGDX 标准 API 【待验证：本模组内实际调用】。
- `BitmapFont`：`FontHelper.renderFont / renderSmartText / renderWrappedText` 均是 public static 【实测】签名，中文可用（见第 6 节）。
- 透明度：`sb.setColor(r,g,b,a)`；旋转：`sb.draw(..., rotation)` 或 `draw(region, x,y,originX,originY,w,h,scaleX,scaleY,rotation)`。
- 混合模式：`SpriteBatch` 默认开启混合（LibGDX 默认行为）【待验证：本工程内显式测试加色/正片叠底效果】。
- 自定义 shader：`sb.setShader(...)`，可用于发光/扫描线；注意在 `receiveRender` 里改完要还原，避免污染原版绘制 【待验证】。

### 1.4 最小绘制示例（结构已按签名核对，尚未进游戏）

```java
@SpireInitializer
public class DemoMod implements PostRenderSubscriber {
    private static Texture bg;
    private static BitmapFont font;

    public static void initialize() {
        BaseMod.subscribe(new DemoMod());
        // 初始化期加载，绝不在 render 里 new Texture
        bg = new Texture(Gdx.files.internal("demo/bg.png")); // 或外置主题路径
        font = FontHelper.charDescFont;                      // 复用游戏 CJK 字体
    }

    @Override
    public void receivePostRender(SpriteBatch sb) {
        sb.setColor(1f, 1f, 1f, 1f);
        sb.draw(bg, 0f, 0f, Settings.WIDTH, Settings.HEIGHT); // 世界坐标 = 分辨率
        FontHelper.renderFont(sb, font, "尖塔风格 UI", 100f, 900f, Color.WHITE);
        sb.setColor(Color.WHITE);
    }
}
```

注意：`receivePostRender` 在 `sb.end()` 前执行，所以**不要**再 `begin()`。

---

## 2. 如何接管原版界面

### 2.1 主菜单的绘制结构（已确认）

`MainMenuScreen.render(sb)` 按固定顺序：

1. `TitleBackground.render(sb)` —— 背景、云、logo（`TitleBackground` 内部有 `titleLogoImg`、`mg3Top/Bot`、`topGlow` 等 atlas region 字段）
2. `MenuCancelButton.render(sb)`
3. `renderNameEdit(sb)`
4. 遍历 `buttons`（`ArrayList<MenuButton>`）逐个 `MenuButton.render(sb)`
5. `ConfirmPopup.render`
6. 按 `screen`（`MainMenuScreen.CurScreen`）switch 到子界面：`CharacterSelectScreen` / `MenuPanelScreen` / `CardLibraryScreen` / `CustomModeScreen` / `DailyScreen` / `RelicViewScreen` / `PotionViewScreen` / `LeaderboardScreen` / `StatsScreen` / `RunHistoryScreen` / `InputSettingsScreen` / `CreditsScreen` / `DoorUnlockScreen` / `NeowNarrationScreen` / `PatchNotesScreen` / `SaveSlotScreen` / `SyncMessage` / `EarlyAccessPopup`
7. 末尾还有 `SyncMessage.render`、`EarlyAccessPopup.render` 等叠加层
【实测：`MainMenuScreen.render` 字节码调用序列】

关键类：

| 类 | 作用 |
|---|---|
| `com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen` | 主菜单总入口，字段 `buttons`、`panelScreen`、`screen`、`bg` |
| `com.megacrit.cardcrawl.scenes.TitleBackground` | 背景/云/logo/火焰特效 |
| `com.megacrit.cardcrawl.screens.mainMenu.MenuButton` | 文字按钮，含 `Hitbox hb`、`render`、`update`、`buttonEffect` |
| `com.megacrit.cardcrawl.screens.mainMenu.MenuPanelScreen` | 子菜单（新游戏/继续/设置…）面板 |
| `com.megacrit.cardcrawl.screens.mainMenu.MenuCancelButton` | 返回按钮 |

### 2.2 绘制与交互是否耦合：**不耦合，这是可接管的前提**

- 【实测】`MenuButton.update()` 内部自己做 `hb.update()`，命中后调用 `buttonEffect()`；
  `MenuButton.buttonEffect()` 才真正切换 `MainMenuScreen.screen`、开 `panelScreen`、`resumeGame()` 等。
- 【实测】`Hitbox.update(float x, float y)` 用 `InputHelper.mX / mY` 做矩形命中；`Hitbox.update()`
  在 `clickStarted && InputHelper.justReleasedClickLeft && hovered` 时置 `clicked = true`。

**因此：只屏蔽 `render` 会留下"看不见但可点"的按钮**，必须同时处理 `update`（或把 `hb` 移出屏幕/禁用）。

### 2.3 可用的隐藏/覆盖手段（按侵入度排序）

| 手段 | 做法 | 风险 |
|---|---|---|
| A. 只替换贴图 | 现有 `ImageMasterPatches` 路径镜像（已生效） | 最低，覆盖不了文字/布局/代码绘制 |
| B. 局部取消子绘制 | `@SpirePatch(MainMenuScreen.class, "render")` Prefix 里按状态 `SpireReturn.Return()`；或单独 patch `TitleBackground.render` / `MenuButton.render` | 中；同屏其他模组内容会一起消失 |
| C. 整体取消 + 自绘 | Prefix 直接跳过 `MainMenuScreen.render`，自绘完整页面 | 高；输入仍活着，且其他模组接在这里的界面全部消失 |
| D. 叠绘 | 不动原版，只在上层画自定义 UI | 最低风险；但原版仍可见，除非用不透明底板盖住 |

【实测】`SpireReturn.Return()`（void 版）存在，可用于取消 void 方法。

### 2.4 层级与重复绘制

- `receiveRender`：原版界面之上 → 自定义 UI 在这里画，天然"覆盖"。
- `receivePostRender`：最上层，连 `TipHelper`、光标、letterbox 都在其下。
- `DrawMaster.drawList`：同一帧内按 z 排序，适合做"装饰层"。
- 重复绘制控制：若原版已画且我们不隐藏，就不要再画同一元素；混合会发灰/发亮。

### 2.5 兼容性注意（重要）

- 【实测】BaseMod 自己的模组徽章/面板走 `ModBadge.receiveRender` + `receivePreUpdate`，**不经过** `MainMenuScreen`。
  所以整体取消 `MainMenuScreen.render` 不会让 BaseMod 徽章消失，但它会浮在自定义菜单上。
- 其他模组如果通过 `MainMenuScreen.buttons` 加按钮，整体取消会被一起隐藏 → 必须提供替代入口或保留原按钮绘制。
- `receiveRender` 的订阅者按注册顺序执行，等于**模组加载顺序**；没有全局 z 值。多层模组 UI 的叠放不确定。

---

## 3. 交互实现

### 3.1 输入源（已确认）

| 字段 | 含义 | 证据 |
|---|---|---|
| `InputHelper.mX / mY` | 已经换算到游戏世界坐标的鼠标位置（int） | `updateFirst()`：`mX = Gdx.input.getX()`（扣 letterbox）；`mY = Settings.HEIGHT - Gdx.input.getY()` 【实测】 |
| `InputHelper.isMouseDown / _R` | 左右键按住 | 【实测】 |
| `InputHelper.justClickedLeft / justReleasedClickLeft` | 本帧按下/抬起 | 【实测】 |
| `InputHelper.scrolledUp / scrolledDown / scrollY` | 滚轮 | 【实测】 |
| `Hitbox` | `x,y` 左下角，`width,height`；`hovered/justHovered/clickStarted/clicked` | 【实测】 |

### 3.2 自定义按钮的标准做法

1. 自己持有 `Hitbox`，放在设计坐标换算后的世界坐标上。
2. 每帧在 update 钩子里调 `hb.update()`（它自动读 `InputHelper`）。
3. `if (hb.clicked) onAction();`
4. 绘制状态：`hb.hovered ? hoverTex : normalTex`，按下态用 `hb.clickStarted`。

### 3.3 与原版输入冲突

- 原版 `update` 不因 `render` 被屏蔽而停止 → 同一坐标上可能出现"原版按钮和自定义按钮都响应"。
- 处理策略（按优先级）：
  1. 保留原版按钮但把它们移动到屏幕外 / 尺寸归零（`Hitbox.resize(0,0)`）——侵入低，仍保留其他模组逻辑。
  2. Patch 对应 `update`，在自定义 UI 激活时 `SpireReturn.Return()` —— 要小心其他模组依赖同一 update。
  3. 自绘 UI 的点击判定放在原版之后，若本帧已被原版消费则跳过（需要读 `InputHelper.ignoreOneCycle` 之类，【待验证】其可见性/语义）。
- 【待验证】`InputHelper.ignoreOneCycle` 是 private，是否能安全借用需实际测试。

### 3.4 连接原版逻辑（不重写逻辑）

- 主菜单：直接调用 `MenuButton.buttonEffect()`（public），或复用它打开的 `MenuPanelScreen.open(...)`。
- 更稳的做法：不自己实现"开始游戏"，而是**保留原按钮对象**，只在视觉层替换（贴图/自绘）并让原 hitbox 继续工作。

---

## 4. 坐标、缩放与分辨率（已确认）

### 4.1 数值来源

- `Settings.WIDTH / HEIGHT` **不是**固定的 1920×1080，而是来自 `DisplayConfig`（玩家分辨率）：
  `initializeDisplay()` 里 `WIDTH = DisplayConfig.readConfig().getWidth()` 【实测】。
- `Settings.scale = WIDTH / 1920f`；`Settings.xScale = scale`；`Settings.yScale = HEIGHT / 1080f`；`Settings.renderScale = scale` 【实测】。
- 相机：`new OrthographicCamera(Gdx.graphics.getWidth(), Gdx.graphics.getHeight())`，位置设为 `(WIDTH/2, HEIGHT/2)`；
  viewport 为 `FitViewport(WIDTH, HEIGHT, camera)`（letterbox 时 `HEIGHT` 会被改写）【实测】。
- 因此**世界坐标 = 0..WIDTH × 0..HEIGHT，y 轴向上**；设计稿按 1920×1080 出图，落地时乘 `Settings.scale`（x）与 `Settings.yScale`（y）。

### 4.2 鼠标换算

- `Hitbox` 直接比较 `InputHelper.mX/mY`，与绘制坐标同一空间，**不需要再做 DPI 换算** 【实测】。
- 若使用自定义 `SpriteBatch`/`ShapeRenderer`，投影矩阵必须与 `camera.combined` 一致，否则错位 【待验证：自建 batch 的场景】。

### 4.3 宽高比

- 游戏会区分 `isLetterbox / isFourByThree / isSixteenByTen / isTwoSixteen`，并改写 `HORIZ_LETTERBOX_AMT / VERT_LETTERBOX_AMT` 【实测】。
- 建议：自定义 UI 用**等比缩放 + 安全区**，以 `min(scale, yScale)` 为统一系数，水平/垂直分别居中；16:10 下不要让背景图被拉伸。
- 【待验证】实际在 16:9 / 16:10 / 4:3 三档截图对比。

---

## 5. 资源与生命周期

### 5.1 贴图

- `ImageMaster.loadImage(String)` 实现是 `new Texture(path)` + `setFilter`，**没有缓存** 【实测】。
  所以原版静态字段各持一份；模组自己必须按路径做缓存，否则重复调用会泄漏显存。
- `TextureAtlas`：`cardui/cardui.atlas` 在 `ImageMaster` 静态初始化时加载，字段 `cardUiAtlas` 是 **private static** 【实测】。
- **重要修正**：卡框等区域本身是 `ImageMaster` 的 **public static `AtlasRegion` 字段**
  （如 `CARD_ATTACK_BG_RED`、`CARD_SKILL_BG_GREEN`、`CARD_RED_ORB`…）【实测】。
  因此卡框换皮有第三条路：**运行时替换这些静态区域引用**，不必替换 atlas 文件，也不必叠加绘制。
- 能量球 11 层是 `images/ui/topPanel/{red|green|blue|purple}/layer*.png` 的独立 `Texture`，走 `loadImage` 【实测：路径在 `ImageMaster` 常量池】。

### 5.2 字体

- 游戏内置中文字体：`font/zhs/NotoSansMonoCJKsc-Regular.otf`、`SourceHanSerifSC-*` 【实测：jar 目录】。
- `FontHelper.initialize()` 按 `Settings.GameLanguage` 选择字体文件，使用 FreeType 生成（jar 内有 `gdx-freetype` 原生库）【实测】。
- `FontHelper` 暴露大量 `BitmapFont` 静态字段（`charDescFont`、`buttonLabelFont`、`panelNameFont`…）
  和 public static 渲染函数 `renderFont / renderSmartText / renderWrappedText / renderRotatedText` 【实测签名】。
- **中文方案**：优先复用 `FontHelper` 的 CJK 字体（零成本、字形覆盖全）；只有需要特殊字重/尺寸时才用
  `FreeTypeFontGenerator` 自建，并且只生成本作实际用到的字符集（全 CJK 全量生成会爆显存/启动时间）。

### 5.3 生命周期

- ModTheSpire 没有可靠的"模组卸载"回调；`Texture/BitmapFont` 建议进程级缓存，游戏退出时随 GL 上下文销毁。
- 开发期热重载时，静态缓存可能被重新初始化 → 用 `static` 单例 + `dispose()` 幂等，避免持有已失效的 GL 资源 【待验证：MTS 热重载行为】。
- 绝不在 `render()` 里 `new Texture` / 读文件（现有项目 AGENTS.md 已列为禁止项）。

---

## 6. 明确不可行 / 高风险

| 项 | 结论 | 依据 |
|---|---|---|
| 在 `receiveRender` 里假设"在最底层" | 错，它画在原版界面**之上** | 插入点是 `DrawMaster.draw` 之前、screen render 之后 【实测】 |
| 用 `receivePostRender` 画常驻 UI | 可以但会盖住原版光标、TipHelper、letterbox | 插入点在 `sb.end()` 前 【实测】 |
| 替换 `cardui` atlas 文件 | 不必要且易与 mod 冲突；优先替换 `AtlasRegion` 字段 | 字段是 public static 【实测】 |
| 只隐藏 `render` 就以为界面"关掉了" | 错，`update` 仍在跑，hitbox 仍可点 | `MenuButton.update` 独立于 render 【实测】 |
| 直接重写战斗拖牌/目标选择 | 不可行；`AbstractCard` 拖拽与 `AbstractDungeon` 深度耦合 | 后续单独调查（本阶段未覆盖） |
| 用一张整屏截图当 UI | 违反项目约束，且无法交互 | 需求明确禁止 |

---

## 7. 仍存在的不确定性（待验证清单）

1. `receiveRender` 中修改 shader / 混合模式后如何安全还原（原版后续绘制依赖默认状态）。
2. `InputHelper.ignoreOneCycle` 的可访问性与语义。
3. MTS 热重载时自定义 `Texture` 的生命周期。
4. 16:9 / 16:10 / 4:3 三档下 `FitViewport` + `Settings.scale` 的实测偏差。
5. 其他模组（BaseMod 徽章、StSLib 提示、内容模组的自定义界面）在 `receiveRender` 里的注册顺序与实际叠放。
6. CJK 字体在自定义字号下的 `GlyphLayout` 换行/居中精度。
7. `ShapeRenderer` 与 `SpriteBatch` 交替使用的批次刷新开销（斜切面板/描边方案）。
