# 05 · 塔1 实现契约

本文件回答：**H1 怎么落到 Slay the Spire 1 的 Java/libGDX 里，哪些路径/字段是真的，哪些还没做。**

前置技术证据：`docs/STS1-UI-TECH-REPORT.md`、`docs/UI-FRAMEWORK-DESIGN.md`、`docs/UI-MIGRATION-MAP.md`。

## 1. 当前架构

```text
SpireStyleMod (@SpireInitializer)
├─ StyleConfig / StyleModules / StyleTheme / StylePalette
├─ ImageMasterPatches          // 独立贴图路径覆盖
├─ UiDriver                    // BaseMod PostUpdate + Render 唯一接线
│  └─ UiManager / UiPage / UiLayout / UiRenderer / UiInput / UiAnimation
├─ MainMenuOverlay             // 主菜单页面显隐
│  └─ MainMenuPage             // 全主菜单自绘
└─ patches/mainmenu/           // MenuButton / TitleBackground / NameEdit
```

原则：

- 只有 `UiDriver` 认识 BaseMod；其余是纯 Java/libGDX。
- `receiveRender` 画页面内容（原版界面之上、popup/光标之下）；`receivePostRender` 画弹窗/顶层。
- 不自己 `begin/end` SpriteBatch。
- 输入复用 `Hitbox` + `InputHelper.mX/mY`；不注册全屏鼠标拦截。
- 先视觉、后输入；`KEEP | DISABLE | MIGRATE` 原版输入策略。

## 2. 四类绘制源与补丁点

| 类型 | 塔1 事实 | 补丁方式 |
| --- | --- | --- |
| 独立贴图 | `ImageMaster.loadImage(String)` / `(String, boolean)` | `@SpirePrefixPatch` 返回主题 `Texture` |
| 图集区域 | `ImageMaster` 的 public static `AtlasRegion`（卡框/卡球） | 替换字段引用，指向自定义 `TextureRegion` |
| 代码绘制 | 血条、面板、选中框、部分按钮 | patch `render`/`draw`，或 BaseMod 叠绘 |
| 文字/布局 | 主菜单初始文字、标题、字号、位置 | patch 屏幕 `render` + `UiLayout`/字体 |

## 3. 已确认的路径/字段

### 独立贴图

```text
images/ui/topPanel/bar.png                  -> TOP_PANEL_BAR
images/ui/topPanel/endTurnButton.png        -> END_TURN_BUTTON
images/ui/topPanel/endTurnButtonGlow.png    -> END_TURN_BUTTON_GLOW
images/ui/combat/block.png                  -> BLOCK_ICON
images/ui/mainMenu/menuPanel.png            -> MENU_PANEL_BG_BLUE
images/ui/mainMenu/menuPanel4.png           -> MENU_PANEL_BG_GRAY
images/ui/mainMenu/menuPanel3.png           -> MENU_PANEL_BG_RED
images/ui/mainMenu/menuPanel2.png           -> MENU_PANEL_BG_BEIGE
images/ui/mainMenu/menuPanelFrame.png       -> MENU_PANEL_FRAME
```

### 能量球（当前未覆盖）

红职业：

```text
images/ui/topPanel/red/layer1.png .. layer6.png
images/ui/topPanel/red/layer1d.png .. layer5d.png
```

绿/蓝/紫职业对应 `green/`、`blue/`、`purple/`，同样是 11 层。  
只换 `countCircle.png` **不会**改变能量球。

### 卡牌

- 卡框/卡球：`ImageMaster` public static `AtlasRegion`（`CARD_ATTACK_BG_*`、`CARD_*_ORB`…）。
- 卡图：`250×190`；卡框基准 `300×420`。
- 卡图替换不在本项目范围；只换框、费用、类型、稀有度、文字排版。

### 主菜单

- 初始界面：`MainMenuScreen` 文字按钮 + `TitleBackground`；**没有** `menuPanel` 大面板。
- 子菜单：`MenuPanelScreen` / `MainMenuPanelButton` 使用 `MENU_PANEL_BG_*`。
- 背景/logo：`TitleBackground`、`images/ui/title_logo/zhs.png` / `eng.png`。
- 主菜单接管代码已存在：`ui/pages/MainMenuPage.java`、`patches/mainmenu/*`、`MainMenuOverlay`。

## 4. 13 模块

| key | 中文 | 主要路径 |
| --- | --- | --- |
| `character` | 卡牌与遗物 | `images/orbs/`、`images/relics/`、`images/potion/` |
| `cardframes` | 牌框 | `images/tinycards/`、`images/cards/`、`images/512/` |
| `hud` | 战斗 HUD | `images/ui/topPanel/`（非 energy/deck/count）、`images/ui/combat/` |
| `map` | 地图 | `images/ui/map/` |
| `menus` | 主菜单 | `images/ui/mainMenu/` |
| `charselect` | 选人 | `images/ui/charSelect/`、`images/ui/profile/` |
| `events` | 事件 | `images/ui/event/`、`images/npcs/` |
| `rooms` | 奖励/商店 | `images/ui/reward/`、`images/ui/shop/`、`images/ui/campfire/` |
| `gameover` | 结算 | 结算相关 |
| `compendium` | 百科 | `images/ui/cardlibrary/`、`leaderboards/`、`runhistory/` |
| `settings` | 设置/弹窗 | `images/ui/option/`、`images/ui/dialog/` |
| `cursor` | 鼠标 | 指针 |
| `banners` | 回合横幅 | `*banner*` |

`cardframes` 依赖 `character`；`charselect` 依赖 `menus`。

## 5. 当前真实状态

| 项 | 状态 |
| --- | --- |
| 主题内置 + 解压 | 已实现；`spire-style-theme-embedded/` |
| `ImageMaster` 双 loadImage 覆盖 | 已实现 |
| 主菜单 `MainMenuPage` + patches | 代码存在；当前构建可验证 |
| 顶栏 `bar.png` | 已生效（游戏内可见） |
| 结束回合 | 已生效（游戏内可见红板） |
| 主菜单 4 套面板 + frame | 已生成；在子菜单验证 |
| 格挡 | 路径正确；只有格挡 >0 才画 |
| 能量球 | **未覆盖**（11 层/职业） |
| 卡框 | **未覆盖**（atlas region） |
| 主菜单初始界面 | 已由 `MainMenuPage` 接管（验证中） |
| 地图/商店/奖励/事件/休息/宝箱 | 浏览器有稿；Java 未实装 |
| 设置/选人/结算/百科/牌组 | 未做 |

## 6. 失败模式

1. **外置主题找不到**：已改为默认内置。
2. **`Gdx.files.classpath` 读不到 jar 资源**：已改为 `getResourceAsStream`。
3. **把 `menuPanel` 当主菜单初始面板**：错；初始是文字。
4. **把 `countCircle` 当能量球**：错；能量球 11 层。
5. **把卡框当独立贴图**：错；卡框是 atlas region。
6. **全量模组旧存档崩溃**：栈在 `togawasakimod` 的 `KingsSaveable`，与 UI 模组无关；用干净档测试。
7. **继续猜路径**：错误方法；先做清单。

## 7. 实现顺序

1. 主菜单：`MainMenuPage` 视觉/输入/原版入口回退；`MenuButton`/`TitleBackground` 隐藏策略。
2. 顶栏/结束回合/格挡：已验证的独立贴图层。
3. 能量球：补 11 层 red/green/blue/purple，先红职业。
4. 主菜单子面板：`menuPanel2/3/4 + frame + highlight`。
5. 卡框：atlas region 替换（`CARD_ATTACK_BG_*` 等）或 `AbstractCard.render` 叠绘；先做技术验证。
6. 地图/商店/奖励/事件/休息/宝箱：按 `UI-TAKEOVER-PLAN.md` 逐页接管。
7. 设置/选人/结算/百科：最后。

## 8. 构建/测试

```bash
cd C:/Users/10797/ZCodeWorkspace/spire-style
bash scripts/build.sh
# 产物 mod/spire-style.jar
```

安装：

```text
D:/Steam/steamapps/common/SlayTheSpire/mods/spire-style.jar
```

- 旧 `arkui.jar` 必须删除，避免两个模组抢贴图。
- 主题内置；外置 `spire-style-theme/` 只作高级覆盖。
- 干净档：BaseMod + StSLib + 本模组。
- 日志：`SlayTheSpire/spire-style.log`（或当前 `StyleLog` 目标）。
- 自检：`spire-style-selftest.flag` → `coverage.txt`。

## 9. 验收

- 1920×1080 / 1920×1200 不裁不重叠。
- 主菜单可进/可退；原版入口仍可点。
- 顶栏/结束回合/格挡/能量球/卡框逐项截图验证。
- 未覆盖界面回退原版。
- 原画/数值/存档不变。
- 全量模组环境与干净档都启动；输入不冲突。
