# ArkUI 研究归档（历史资料）

> **归档说明（2026-12-12）**
>
> 本文件是对第三方模组 **ArkUI — 明日方舟风格全界面换皮**（Slay the Spire 2，作者 Boninall，
> Steam 创意工坊 PublishedFileID `3835187613`）的公开信息整理、逆向拆解与研究记录。
> 原始文档曾放在 `docs/` 下（2026-12-09 前后），2026-12-12 从项目文档中移除并合并归档于此，
> 仅作历史参考。
>
> **与 spire-style 的关系：无。** spire-style 的 H1 档案终端视觉、模块划分与实现均为独立设计，
> 未使用 ArkUI 的素材、代码或主题包。本归档不代表当前设计依据，也不应作为对外宣传材料。
>
> 内容包含第三方包的体积与哈希、文件/字段清单和反编译观察；研究副本不入库，也不分发原始文件。

## 目录

1. [设计拆解笔记](#1-设计拆解笔记)
2. [资源拆解](#2-资源拆解)
3. [实现机制拆解](#3-实现机制拆解)
4. [逆向拆解清单](#4-逆向拆解清单)
5. [参考与来源](#5-参考与来源)
6. [当时的研究结论与方案摘录](#6-当时的研究结论与方案摘录)

---

## 1. 设计拆解笔记


来源：Steam 创意工坊公开页 + 32 条更新说明（2026-12-09 抓取）。
只记录公开描述，不包含原模组文件。用于指导 StS1 复刻。

### 1. 定位

作者原话：**只改界面，不碰玩法和存档**；角色、卡图、怪物原图不动。
可选模块在 `设置 → 界面模块` 里单独关掉，**重启生效**。
兼容人物 mod 与换皮 mod；对自走棋、海克斯大乱斗等 mod 有专门适配。

对 StS1 的含义：

- 我们的 `spire-style.jar` 只做贴图接管 + 绘制叠层，不碰 `CardLibrary` / 存档 / 数值。
- 模块开关必须做，且切换后提示重启。
- 兼容性优先级：BaseMod、StSLib、常见 QoL、人物 mod。

### 2. 三套主题

| 主题 | 基调 | 关键元素 | 动画 |
| --- | --- | --- | --- |
| **白雾测绘 SURVEY**（默认） | 浅色测绘纸 + 蓝色信号 | 伸出的白色手、拍翅膀的白鸽、逐段连线的星座；烟墨/线稿/前景随鼠标分层移动；地图每章是横轴立体模型 | 进场碎片拼合；主菜单开场“烧开一张白纸” |
| **琥珀档案 AMBER**（v0.4.0） | 实验室白底 + 暖黑色块，橙色只标选中 | 浅色数据库页，带测量网格和页边尺；方角磨砂亚克力牌框；暂停/设置/鼠标指针独立版本；有「浅色界面亮度」调节 | 启动开场：一笔画出来 → 认证通过 → 掀开 → 看不到头的档案阵列 |
| **幽暗树海 DARKWOOD**（v0.2.0） | 深绿底 + 金线植物图谱 | 主菜单星图持续旋转，星座漂移后重新连线；地图节点、顶栏、牌堆有独立图标；整套牌框 | 失败时林地把倒下的角色收回；通关时开出一片花 |

共同点：整套界面都换，包括主菜单、地图、战斗、牌框、遗物、横幅、结算、光标。

### 3. 布局

- **标准 STANDARD**（默认）：保留原版信息结构，只换视觉。
- **重构 REMIX**（v0.3.0）：牌组、卡牌图鉴、百科、设置、地图、模式选择、选人、结算换成
  大色块平面排版 + 角色/首领剪影；三套主题通用。

### 4. 选项（设置 → 界面模块 / ARKUI 页签）

| 选项 | 取值 | 说明 |
| --- | --- | --- |
| 界面主题 | 白雾测绘 / 琥珀档案 / 幽暗树海 | 重启生效 |
| 界面布局 | 标准 / 重构 | 部分界面换排版 |
| 按钮形状 | 斜切 / 方正 | SURVEY 默认斜切，DARKWOOD 默认方正 |
| 回合横幅位置 | 居中 / 居上 | 居上时变窄、放遗物栏下、约 1 秒收起；遗物第二行自动下移；高首领意图处断开 |
| 浅色界面亮度 | 数值 | 琥珀档案的浅色页面调暗 |
| 牌框 | 独立开关 | 可单独关掉牌框换皮 |
| 各界面模块 | 独立开关 | 关掉后不残留白底/卡片 |

### 5. 界面覆盖清单

- 主菜单、子菜单、模式选择、自定义模式大厅
- 角色选择（含进阶箭头、出发按钮、右侧资料栏）
- 存档选择、Profile
- 顶栏：血条、金币、层数、进阶角标、药水、牌堆、联机 Ping
- 战斗 HUD：血条、格挡、意图、能量、结束回合、消耗/抽牌/弃牌堆
- 回合开始/玩家/敌方横幅
- 卡牌：牌框、升级/诅咒/无色/老兵等变体、费用、卡牌图鉴
- 遗物栏、遗物长描述
- 地图：节点、连线、图例（悬停高亮同类、点击钉住）、章节点/路径点/首领剪影
- 事件、商店、奖励、篝火（选项多时变右侧设施名录）、宝箱
- 药水弹窗（使用/丢弃，手柄/方向键焦点：蓝底+四角框+小箭头，不可用显示 N/A）
- 百科、时间线（纪元轴）、统计、设置
- 死亡/胜利结算
- 鼠标指针

### 5.1 卡牌细节（v0.1.5–v0.1.7）

- 稀有度用**整圈边框**：罕见蓝、稀有金；去掉角上小点和看不清的小字。
- 类型标签前加类型色图标：攻击剑 / 技能盾 / 能力闪电 / 状态 / 诅咒骷髅；
  费用框里压同款暗色图案。
- 费用框改成「众生行记代码标签」样式，右上角准星，左下角稀有度标签。
- 长牌名自动缩小，不被费用标签挡住。
- 可打出的手牌高光更醒目。

### 5.2 模块拆分（v0.1.5）

界面模块拆成 **10 个独立开关**，可分别关闭地图、事件、百科等。
后续又加了「牌框」「选人界面」「回合横幅」等独立开关。

### 5.3 其他

- 方舟鼠标指针（游戏内光标）。
- 2K/4K 下文字不能糊：按分辨率缩放字体。
- 地图节点按房间类型上色，图例同步；悬停节点四角方块标记。
- 失败结算的评分板点「继续」后才出现。

### 6. 兼容与已知坑

- 16:10 等非 16:9：出发按钮会压进阶栏、右栏被切 → 布局要按实际宽高比自适应。
- 人物 mod / 换皮 mod：选人界面点击热区要跟着走。
- BaseLib / RitsuLib / 人物 mod 同装时选人点击失效 → 不要覆盖原按钮的 hitbox。
- 其他 mod 设置页很多时，页签要收窄左移，自己的页签不能被挤出屏幕。
- 关闭模块后不能残留白底/卡片。
- 地图/战斗每帧开销要控制（作者优化到地图 1/3、战斗 1/10，垃圾减少 90%）。
- 牌框颜色要按角色区分（愚者不能用铁甲战士的红色）。

### 7. 对 StS1 的落地映射

| ArkUI 能力 | StS1 实现 |
| --- | --- |
| 三套主题 + 重启生效 | `themePath` 配置 + `StyleTheme` 重新解析；M1 做主题切换 UI |
| 模块开关 | `StyleConfig` 模块布尔 + 每个补丁入口先判断 |
| 标准/重构布局 | M3 再做；StS1 的 `AbstractDungeon` 屏幕状态机可接管 |
| 按钮形状（斜切/方正） | 主题图本身决定；运行时只换贴图 |
| 回合横幅位置 | 补丁 `AbstractDungeon` 横幅绘制，M2 |
| 浅色界面亮度 | 叠绘时乘 `Color`，M2 |
| 卡牌变体牌框 | `ImageMaster.CARD_FRAME_*` 路径覆盖 + 按类型/稀有度分流 |
| 地图图例悬停/钉住 | `DungeonMapScreen` Postfix，M3 |
| 药水弹窗焦点 | `PotionPopUp` 绘制补丁，M2 |
| 开场笔画认证动画 | M4 自绘 `ShapeRenderer` 序列，不依赖原版 screen |
| 鼠标指针 | `Gdx.input.setCursorImage` / 绘制层，M4 |

### 8. 下一步需要原包确认的点

- 三套主题的资源目录与命名（是否一套一套分目录）
- 牌框的切图方式（九宫格 / atlas / 单图）
- 字体方案（中文、字号、行高、字距）
- 动画是序列帧还是程序化线条
- Shader 的具体效果与参数
- 设置面板的控件布局
- 模组加载方式与资源打包格式（Godot pck / zip / 外部目录）

---

## 2. 资源拆解


包：`ArkUI.pck`（Godot 4.5.1，PCK v3），67 个文件，14.8 MiB 解包后约 14.8 MiB；
图片 60 个共 4.11 MiB，其余是 7 个字体。**没有任何脚本或场景**——逻辑全在 `ArkUI.dll`。
哈希见 `REFERENCES.md`。

### 目录

```
ArkUI/
├─ art/          56 个 PNG + 4 个 WebP
├─ cursors/              默认（SURVEY）指针
├─ cursors_blackflow/    DARKWOOD 指针
├─ cursors_rhine/        AMBER 指针
└─ fonts/        7 个 TTF
```

### 素材技法：通道遮罩，不是成品图

图片都不是最终颜色，而是给运行时调色用的图层：

| 颜色 | 含义 |
| --- | --- |
| 纯蓝背景 | 键出色（透明） |
| 品红 `#ff00ff` 系 | 角色/物体剪影层 |
| 绿 / 红 / 黄线 | 线稿、叶脉、结构线、高光 |

`Anc*_mask` 是 1280×600 的先古之民剪影；`flora_*` 是 512/1024 的植物线稿；
`glyph_*` 是 256×256 的发光图标遮罩；`hand_*` 是 1024 级的手部/纸张素材。
运行时按主题色板重新着色，所以三套主题共用同一批线稿。

### 清单

#### 先古之民剪影（6）

`anc_darv_mask` `anc_nonupeipe_mask` `anc_orobas_mask` `anc_pael_mask`
`anc_tanx_mask` `anc_vakuu_mask` — 1280×600 RGB。

#### 植物 / 树海（14）

`flora_bloom` `flora_bramble` `flora_broadleaf` `flora_corner` `flora_fern`
`flora_ginkgo` `flora_hero` `flora_moth` `flora_mushroom` `flora_reclaim`
`flora_seedling` `flora_sprig` `flora_tendril` `flora_umbel` — 512 或 1024。

DARKWOOD 主题的整套装饰线稿；`flora_reclaim` 用于失败回收，`flora_bloom` 用于通关开花。

#### 手 / 纸（7）

`hand_reach` `hand_side` `hand_point` `hand_card_hand` `hand_card_card`
`hand_page` `hands_meet` — 362–1216 宽，RGBA。

SURVEY 主菜单的“伸出的白色手、翻页、双手相接”素材。

#### 地图幕背景（4，WebP）

`map_glory` `map_hive` `map_overgrowth` `map_underdocks` — 1216×832。

#### 测绘道具（7）

`survey_compass` `survey_contour` `survey_feather` `survey_net`
`survey_ridge` `survey_spire` `survey_theodolite` — 512/1024。

罗盘、等高线、羽毛、网、山脊、尖塔、经纬仪；SURVEY 的地图与菜单装饰。

#### 地图/牌堆图标（12）

`glyph_deck` `glyph_discard` `glyph_draw` `glyph_elite` `glyph_exhaust`
`glyph_fight` `glyph_map` `glyph_rest` `glyph_settings` `glyph_shop`
`glyph_treasure` `glyph_unknown` — 256×256 发光遮罩。

#### 鼠标指针（3 套 × 3 状态）

`cursors/`（SURVEY，白箭头）、`cursors_blackflow/`（DARKWOOD，叶/白箭头）、
`cursors_rhine/`（AMBER，橙箭头）各含 `default / inspect / pressed`，48×48 RGBA。

#### 字体（7）

| 文件 | 用途（按代码调用推断） |
| --- | --- |
| `BarlowCondensed-Medium.ttf` | 拉丁窄体正文 |
| `BarlowCondensed-SemiBold.ttf` | 拉丁窄体标题 |
| `BodoniModa.ttf` | 衬线大标题 |
| `Montserrat-Subset.ttf` | 拉丁 UI 标签 |
| `NotoSansSC-Subset.ttf` | 中文无衬线（子集） |
| `NotoSerifSC-Subset.ttf` | 中文衬线（子集） |
| `Saira.ttf` | 数字/代码标签 |

代码里通过 `res://ArkUI/art/<name>.png`（缺失回退 `.webp`）加载，
字体通过 `res://ArkUI/fonts/...` 加载。

### 对 StS1 的启示

- StS1 的贴图是成品图，不能直接套“通道遮罩”流程；但可以自己出**单色线稿 + 运行时着色**，
  用一份素材覆盖三套主题。
- 线稿资源控制在 512–1280，文件很小；StS1 主题包应沿用同样的尺寸档位。
- 指针、图标、幕背景是三类独立资产，StS1 也要分三套。
- 字体按“标题衬线 + 正文无衬线 + 数字窄体 + 中文子集”分组，不要全用同一款。

---

## 3. 实现机制拆解


来源：`ArkUI.dll`（ILSpy 8.2 反编译）。代码被混淆成 `A/a/B`，但字符串、类型名和
结构可读。以下只记录机制，不搬运实现。

### 1. 入口

```csharp
[ModInitializer("Init")]
public static class ArkUIMain {
    public const string TAG = "[ArkUI]";
    public static void Init() {
        // 取 SceneTree
        // 初始化各子系统
        tree.NodeAdded += OnNodeAdded;   // 关键
    }
}
```

启动时挂 `SceneTree.NodeAdded`，**每一个新加入场景树的 Godot 节点都会过一遍分类器**。

### 2. 节点分类 → 换皮面

分类器按 Godot 节点类型（`MegaCrit.Sts2.Core.Nodes.*`）返回一个“面”（surface）：

| 面 | 节点示例 |
| --- | --- |
| `iw` 主菜单 | `NMainMenu` `NSubmenuButton` `NTimelineScreen` `NEraColumn` `NEpochSlot` `NProfileScreen` `NDailyRunScreen` `NCustomRunScreen` |
| `iX` 选人 | `NCharacterSelectScreen` `NRemoteLobbyPlayer` `NRemoteLobbyPlayerContainer` |
| `iv` 战斗 HUD | `NTopBar` `NEndTurnButton` `NPingButton` `NHealthBar` `NSpeechBubbleVfx` `NPotionPopup` |
| `iu` 卡牌与遗物 | `NCard` `NEnergyCounter` `NDeckViewScreen` `NCardPileScreen` `NDrawPileButton` `NDiscardPileButton` `NExhaustPileButton` `NRelic` `NRelicInventory` `NRelicInventoryHolder` |
| `iV` 牌框 | `NCard` 的牌框子层 |
| `iW` 地图 | `NMapScreen` `NNormalMapPoint` `NBossMapPoint` `NAncientMapPoint` `NActBanner` `NMapShareButton` `NMapCircleVfx` |
| `ix` 事件 | 事件节点、先古之民 |
| `iY` 奖励/商店 | 奖励、选卡、商店、休息处、宝箱 |
| `iy` 结算 | 失败/通关、评分 |
| `iZ` 百科 | `NCompendiumSubmenu` 及其子页 |
| `iz` 设置/弹窗 | `NSettingsScreen` `NSubmenu` 弹窗、模组管理 |
| `JA` 指针 | `NCursorManager` |
| `Ja` 回合横幅 | `NPlayerTurnBanner` `NEnemyTurnBanner` `NCombatStartBanner` |
| `iu` 兜底 | 其他 `Control` / `TextureRect` |

还有针对 `MarginContainer`、`TextureRect`（地图 `Paths/TheMap`）和第三方 `NSubmenu`
的特殊判断，用于兼容人物 mod / 换皮 mod / 自走棋 / 海克斯大乱斗。

### 3. 13 个模块开关

配置在 `user://ArkUI.cfg` 的 `[modules]` 段，键名与默认值：

| 键 | 中文 | 英文 | 覆盖 |
| --- | --- | --- | --- |
| `character` | 卡牌与遗物 | CARDS & RELICS | 能量环、牌堆、牌组界面、遗物框 |
| `cardframes` | 牌框 | CARD FRAMES | 手牌/牌组牌面（关=原版） |
| `hud` | 战斗 HUD | COMBAT HUD | 顶栏、血条、结束回合、提示、药水弹窗 |
| `map` | 地图 | MAP | 地图与节点、标绘工具、幕名横幅 |
| `menus` | 主菜单 | MENUS | 主菜单、子菜单、时间线 |
| `charselect` | 选人界面 | CHARACTER SELECT | 选人、联机大厅、立绘与剪影 |
| `events` | 事件 | EVENTS | 事件、先古之民 |
| `rooms` | 奖励与商店 | ROOMS | 奖励、选卡、商店、休息处、宝箱 |
| `gameover` | 结算 | RESULTS | 失败/通关、评分 |
| `compendium` | 百科 | COMPENDIUM | 图鉴、统计、历史 |
| `settings` | 设置与弹窗 | SETTINGS | 设置、暂停、确认弹窗、模组管理 |
| `cursor` | 鼠标指针 | CURSOR | 方舟指针 |
| `banners` | 回合横幅 | TURN BANNERS | 战斗开始/玩家/敌方回合 |

`cardframes` 和 `charselect` 有依赖回退：关掉上级模块时它们自动视为关闭。

### 4. 显示选项（`[display]`）

| 键 | 取值 | 默认 | 生效 |
| --- | --- | --- | --- |
| `theme` | `survey` / `blackflow` / `rhine` | `survey` | 重启 |
| `shape` | `auto` / `slant` / `rect` | `auto` | 重启 |
| `banner_pos` | `top` / `middle` | `middle` | 立即 |
| `layout` | `standard` / `remix` | `standard` | 重启 |
| `brightness` | 0.5–1.0（100/90/80/70%） | 1.0 | 立即 |

主题 ID 与显示名：`survey`=白雾测绘，`blackflow`=幽暗树海，`rhine`=琥珀档案。
`shape=auto` 时 SURVEY 斜切、DARKWOOD/AMBER 方正。

### 5. 主题色板（从代码默认值提取）

#### SURVEY（白雾测绘）

- 主蓝 `#0a4fd2`，亮蓝 `#4a82ec`
- 青 `#2fa8b4` / `#4fb8c8`
- 浅底 `#f5f6f6` `#ffffff` `#e6eaea`，边 `#c3cbd0` `#b4bec4`
- 深字 `#1d2126`，次字 `#5b6570`，弱字 `#98a2aa`
- 暗面板 `#0f1318` / `#0a0e13`，线 `#3a434d` / `#6a7480`
- 高光 `#e9edf0`，金 `#f5c400`，红 `#d8343c` / `#e8164e`
- 稀有度：蓝 `#0a4fd2` / 暗红 `#7a0a32` / 红 `#d0083f`

#### DARKWOOD（幽暗树海）

- 绿 `#2f9c8a` / `#6fd6c0`，金 `#c9a45c` / `#e3c98a`
- 暗底 `#0a0f0d` / `#101814`，面板 `#2c3a33` / `#3d4a43`
- 文字 `#ece6d6` / `#c4bfae` / `#aca898`
- 强调 `#ffd000`，危险 `#e0353c` / `#d8203a`
- 稀有度：绿 `#3f8f6a` / 金 `#d0a020` / 红 `#b3202a`

#### AMBER（琥珀档案）

- 橙 `#ff9446`，青柠 `#b8e636`，暖黑 `#2a2724`
- 纸白 `#faf9f6` / `#e3dfd9` / `#cbc6be` / `#b9b3aa`
- 字 `#514c46` / `#857f76` / `#080807`
- 强调 `#ffd60a`，危险 `#dc2f36` / `#e8164e`

### 6. 绘制与缓存

- 大量 `DrawString` / `DrawLine` / `DrawRect` 直接画线框、刻度、坐标和标签，
  典型文案：`SPIRE // SURVEY`、`SURVEY TERMINAL // <page>`、`ASCENSION SURVEY`。
- `AddThemeFontOverride` / `AddThemeFontSizeOverride` / `AddThemeColorOverride` /
  `AddThemeStyleboxOverride` 覆盖 Godot 主题，而不是替换原节点。
- 剪影/图集缓存：`user://arkui_atlas_cache.json`；调试时把剪影存成
  `user://SlayTheSpire2/arkui_sil_*.png`、`arkui_rhine_face.png`。
- 悬停/按下/禁用状态用分层绘制与透明度，不改原按钮热区。

### 7. 兼容策略

- 只在 `NSubmenu` 的**子类**（第三方 mod）上做特殊处理，避免覆盖原版。
- 选人界面允许其他人物 mod 接管：关掉 `charselect` 即可完全让出。
- 关闭模块后清理自己加的节点/背景，不残留白底。
- 非 16:9 分辨率下按实际控件矩形布局，而不是写死 1920×1080。
- 长文本按控件宽度缩字号，避免俄语/德语/中文压到相邻元素。

### 8. 搬到 StS1 的结论

ArkUI 的核心不是“换图”，而是三件事：

1. **节点级分面**：按界面类型把每个控件归到一个面，面级开关。
2. **主题令牌**：色板 + 字体 + 形状 + 线宽，一套代码三套皮。
3. **运行时绘制**：线框、刻度、标签、动画都画出来，素材只做点缀。

StS1 没有 Godot 节点树，但有等价的补丁点（`ImageMaster`、`TopPanel`、
`AbstractCard.render`、`DungeonMapScreen`、`ShopScreen` 等）。对应做法见
`SPEC.md` 的映射表。

---

## 4. 逆向拆解清单


拿到 ArkUI 包后按这个顺序拆，产出填到本文件，并同步到 `SPEC.md` 的里程碑。

> 安全：包放 `reference/arkui-mod/`（独立空目录，已 gitignore）。
> 先 `file` / `unzip -l` 看结构，不运行任何 EXE、脚本或安装器。
> 若包含 `.pck` / `.zip` / `.dll`，只在隔离目录里解包和静态读取。

### 0. 元信息

- [ ] 文件类型、大小、哈希（SHA-256）
- [ ] 解包后的顶层结构
- [ ] 游戏引擎判断（StS2 大概率 Godot：`.pck` / `project.godot` / `.tscn` / `.tres`）
- [ ] 是否含源码、脚本、Shader、字体、音频
- [ ] 授权/README/许可文件

### 1. 资源清单

- [ ] 图片：目录结构、命名规则、尺寸、九宫格参数、图集（atlas）
- [ ] 字体：字体文件、字号、行高、是否含中文
- [ ] 音频：BGM/SFX 列表与触发点
- [ ] Shader：文件名 + 作用（蓝图线、扫描线、噪点、辉光、故障）
- [ ] 动画：序列帧 / Tween / AnimationPlayer / 自定义曲线

### 2. 界面覆盖

逐个界面记录“换了什么、怎么换的、锚点在哪”：

- [ ] 主菜单 / 标题
- [ ] 角色选择
- [ ] 顶栏（血、金币、层数、药水、卡组）
- [ ] 战斗 HUD（血条、格挡、意图、能量、结束回合）
- [ ] 卡牌（卡框、卡面、稀有度、费用、升级）
- [ ] 地图（节点、连线、图例）
- [ ] 事件 / 商店 / 奖励 / 篝火 / 宝箱
- [ ] 图鉴 / 统计 / 设置
- [ ] 死亡 / 胜利

### 3. 实现机制

- [ ] 资源加载方式（打包进 pck / 外部目录 / mod loader API）
- [ ] 是否运行时替换原贴图，还是整屏重绘
- [ ] 布局偏移如何适配不同分辨率
- [ ] 动画驱动（时间、状态机、事件）
- [ ] 配置项与存档位置
- [ ] 与其他模组的兼容处理

### 4. 映射到 StS1

| ArkUI（StS2） | StS1 对应 | 实现手段 | 风险 |
| --- | --- | --- | --- |
| 主菜单背景 | `MainMenuScreen` / `TitleBackground` | 贴图覆盖 + Postfix 叠绘 | 背景是 3D/滚动场景，需确认 |
| 顶栏 | `TopPanel` + `ImageMaster` 字段 | 路径覆盖 + 重绘 | 血条是分段贴图，尺寸要对齐 |
| 卡框 | `ImageMaster.CARD_FRAME_*` | 路径覆盖 | 卡框有 atlas 与单图两套 |
| 能量球 | `EnergyOrb` 子类 | 新增子类 + 反射替换 | 四职业构造点分散 |
| 地图 | `DungeonMapScreen` | Postfix 重绘 | 节点坐标由游戏算，不能改 |
| 蓝图动画 | 无直接对应 | `ShapeRenderer` + 时间 | 性能与 SpriteBatch 状态 |
| 扫描线 | 无直接对应 | 全屏 Shader | 与 FBO 模组可能冲突 |

### 5. 产出

- `docs/ARKUI-ASSETS.md`：资源清单与体积
- `docs/ARKUI-MECHANICS.md`：机制说明 + 伪代码
- `docs/MAPPING.md`：上面的映射表填完
- `SPEC.md`：根据发现调整里程碑

---

## 5. 参考与来源


### 目标模组

- 名称：**ArkUI 明日方舟风格全界面换皮**（Slay the Spire 2）
- 作者：Boninall
- Steam 工坊：PublishedFileID `3835187613`，约 15.8 MB
- 作者主页：https://boninall.com/
- 作者 GitHub：https://github.com/Quorafind （未发现公开的 ArkUI 源码仓库）

### 获取结果

用户从国内站/文件传输拿到并提供的完整包（已复制到 `reference/arkui-mod/`，gitignored）：

| 文件 | 大小 | SHA-256 |
| --- | --- | --- |
| `ArkUI.dll` | 1,078,784 | `9729f8fe…6a15cf` |
| `ArkUI.json` | 773 | `dc352341…110b5afb` |
| `ArkUI.pck` | 15,504,720 | `ddd0e4a8…b72ba2db` |

- 包内：PCK v3（Godot 4.5.1），67 个文件，56 PNG + 4 WebP + 7 TTF，无脚本。
- 逻辑在 `ArkUI.dll`，已用 ILSpy 8.2 反编译到 `reference/arkui-decompiled/`（gitignored，仅供研究）。
- 拆解结论见 `ARKUI-ASSETS.md` 与 `ARKUI-MECHANICS.md`。

### 其他途径与状态

| 途径 | 状态 | 备注 |
| --- | --- | --- |
| Steam 创意工坊 | 需拥有 StS2 | 未购买，客户端会做所有权校验 |
| SteamCMD 匿名 | 不可用 | 同上 |
| Skymods `catalogue.smods.ru` | 被人机验证挡住 | 未继续 |
| 尖塔补给站 `workshop.apricityx.top` | 需油猴/扩展 | 用户已通过其他方式拿到包 |
| 作者 GitHub | 无公开仓库 | 可考虑联系作者索取研究用文件 |

### 本地环境

- StS1：`D:/Steam/steamapps/common/SlayTheSpire`（另有 `E:/SteamLibrary/...`）
- ModTheSpire：`workshop/content/646570/1605060445/ModTheSpire.jar`
- BaseMod：`workshop/content/646570/1605833019/BaseMod.jar`
- StSLib：`workshop/content/646570/1609158507/StSLib.jar`
- JDK 8：`C:/Users/10797/.jdks/jdk8u512-b09`

### 已有同类工程（本机）

- `C:/Users/10797/ZCodeWorkspace/spire-garden` — PvZ 风花园 Mod，外置主题包 + 构建脚本的参考实现。
- `C:/Users/10797/ZCodeWorkspace/spire-zixiu` — 汉字拆合角色 Mod，UI 绘制参考。

### 版权

- Arknights / 明日方舟素材版权归 Hypergryph。
- ArkUI 模组版权归 Boninall。
- 本工程只复刻“实现方式与视觉语言”，仓库内不包含上述原始资源。
- 若之后拿到 ArkUI 包，只放在 `reference/`（已 gitignore）用于研究，不再分发。

---

## 6. 当时的研究结论与方案摘录

### 6.1 动效清单（当时的拆解）

来源：工坊说明 + 32 条更新记录 + `ArkUI.dll` 反编译里的时间驱动绘制。

#### 白雾测绘（SURVEY）

- 主菜单：伸出的白色手、拍翅膀的白鸽、逐段连线的星座；烟墨、线稿、前景随鼠标分层移动（视差）。
- 地图：每一章做成移轴立体模型，进场时碎片拼起来；节点、路径点、首领剪影重画；先古之民原画拆成背景/人物/前景三层景深。
- 主菜单开场：烧开一张白纸（v0.3.0）。
- 地图图例：悬停同类节点亮起、其余变淡；点击钉住。
- 回合横幅：可切“居上”，变窄、放遗物栏下、约 1 秒收起。

#### 幽暗树海（DARKWOOD）

- 主菜单：星图持续旋转，星座漂到新位置后重新连线。
- 地图节点、顶栏、牌堆有独立图标；牌框整套重画。
- 失败：林地把倒下的角色收回去；通关：开出一片花。

#### 琥珀档案（AMBER）

- 启动开场：一笔画出 ∞ → 认证通过 → 掀开 → 看不到头的档案阵列（v0.4.0）。
- 主菜单：每一项对应阵列里的一张档案，选中的是黑色，镜头跟过去。
- 进入单人模式：这张档案被抽出来，模式卡排成一排磨砂档案片。
- 选人：换角色时名字逐字打出来。
- 百科/图鉴/时间线：浅色数据库页，带测量网格和页边尺。

#### 共享/交互

- 联机 Ping 按钮：可用时信号波纹流动，点击放出一圈（v0.1.15）。
- 药水弹窗焦点：蓝底 + 四角框 + 小箭头，另一项变暗；不可用显示 N/A（v0.2.2）。
- 手牌可打出高光更醒目；地图悬停节点四角方块标记。
- 按钮按下/悬停的斜切、位移、发光。
- 光标三态：default / inspect / pressed。

#### 性能教训

v0.1.14：地图每帧开销降到约 1/3，战斗降到约 1/10，内存垃圾减少约 90%，修掉每十几秒一卡的周期性卡顿。  
结论：**动效必须廉价**；持续动画只放背景层，交互反馈短促，战斗内不做全屏特效。

### 6.2 参考台账中的 ArkUI 条目

- 名称：ArkUI 明日方舟风格全界面换皮
- 作者：Boninall
- Workshop：`3835187613`，约 15.8 MB
- 本地研究：`reference/arkui-mod/`、`reference/arkui-pck/`、`reference/arkui-decompiled/`（gitignored）
- 结论：**只研究结构，不复制素材/代码/主题包。**

关键事实：

- 塔2 Godot 节点级换皮：`NCard`、`NTopBar`、`NMerchantInventory`、`NMapScreen` 等。
- 13 模块：character、cardframes、hud、map、menus、charselect、events、rooms、gameover、compendium、settings、cursor、banners。
- 卡框 `Rect2(-150,-211,300,422)`；卡图 `Rect2(-125,-168,250,190)`。
- 主菜单使用官方 `杀戮尖塔 II / SLAY THE SPIRE II`，不把 `SPIRE ARCHIVE` 当主标题。
- 商店小字 `PROCUREMENT TERMINAL · MERCHANT`；删牌 `SERVICE / 删牌服务`。
- 地图使用幕名/`SECT.` 标记，不发明“尖塔之下”。

对本项目的影响：

- H1 的标题、卡牌比例、13 模块、档案标签来自这里。
- 但不照抄塔2 的节点/素材；塔1 用 Java patch 重做。

---

### 原始文件对照

- `docs/ARKUI-DESIGN-NOTES.md` → 第 1 节
- `docs/ARKUI-ASSETS.md` → 第 2 节
- `docs/ARKUI-MECHANICS.md` → 第 3 节
- `docs/REVERSE-ENGINEERING.md` → 第 4 节
- `docs/REFERENCES.md` → 第 5 节
- `docs/MOTION-SPEC.md` 第 1 节（已被移除的拆解部分）→ 6.1
- `docs/design/02-REFERENCES.md` 第 3 节（已被移除）→ 6.2
