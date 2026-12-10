# ArkUI 实现机制拆解

来源：`ArkUI.dll`（ILSpy 8.2 反编译）。代码被混淆成 `A/a/B`，但字符串、类型名和
结构可读。以下只记录机制，不搬运实现。

## 1. 入口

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

## 2. 节点分类 → 换皮面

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

## 3. 13 个模块开关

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

## 4. 显示选项（`[display]`）

| 键 | 取值 | 默认 | 生效 |
| --- | --- | --- | --- |
| `theme` | `survey` / `blackflow` / `rhine` | `survey` | 重启 |
| `shape` | `auto` / `slant` / `rect` | `auto` | 重启 |
| `banner_pos` | `top` / `middle` | `middle` | 立即 |
| `layout` | `standard` / `remix` | `standard` | 重启 |
| `brightness` | 0.5–1.0（100/90/80/70%） | 1.0 | 立即 |

主题 ID 与显示名：`survey`=白雾测绘，`blackflow`=幽暗树海，`rhine`=琥珀档案。
`shape=auto` 时 SURVEY 斜切、DARKWOOD/AMBER 方正。

## 5. 主题色板（从代码默认值提取）

### SURVEY（白雾测绘）

- 主蓝 `#0a4fd2`，亮蓝 `#4a82ec`
- 青 `#2fa8b4` / `#4fb8c8`
- 浅底 `#f5f6f6` `#ffffff` `#e6eaea`，边 `#c3cbd0` `#b4bec4`
- 深字 `#1d2126`，次字 `#5b6570`，弱字 `#98a2aa`
- 暗面板 `#0f1318` / `#0a0e13`，线 `#3a434d` / `#6a7480`
- 高光 `#e9edf0`，金 `#f5c400`，红 `#d8343c` / `#e8164e`
- 稀有度：蓝 `#0a4fd2` / 暗红 `#7a0a32` / 红 `#d0083f`

### DARKWOOD（幽暗树海）

- 绿 `#2f9c8a` / `#6fd6c0`，金 `#c9a45c` / `#e3c98a`
- 暗底 `#0a0f0d` / `#101814`，面板 `#2c3a33` / `#3d4a43`
- 文字 `#ece6d6` / `#c4bfae` / `#aca898`
- 强调 `#ffd000`，危险 `#e0353c` / `#d8203a`
- 稀有度：绿 `#3f8f6a` / 金 `#d0a020` / 红 `#b3202a`

### AMBER（琥珀档案）

- 橙 `#ff9446`，青柠 `#b8e636`，暖黑 `#2a2724`
- 纸白 `#faf9f6` / `#e3dfd9` / `#cbc6be` / `#b9b3aa`
- 字 `#514c46` / `#857f76` / `#080807`
- 强调 `#ffd60a`，危险 `#dc2f36` / `#e8164e`

## 6. 绘制与缓存

- 大量 `DrawString` / `DrawLine` / `DrawRect` 直接画线框、刻度、坐标和标签，
  典型文案：`SPIRE // SURVEY`、`SURVEY TERMINAL // <page>`、`ASCENSION SURVEY`。
- `AddThemeFontOverride` / `AddThemeFontSizeOverride` / `AddThemeColorOverride` /
  `AddThemeStyleboxOverride` 覆盖 Godot 主题，而不是替换原节点。
- 剪影/图集缓存：`user://arkui_atlas_cache.json`；调试时把剪影存成
  `user://SlayTheSpire2/arkui_sil_*.png`、`arkui_rhine_face.png`。
- 悬停/按下/禁用状态用分层绘制与透明度，不改原按钮热区。

## 7. 兼容策略

- 只在 `NSubmenu` 的**子类**（第三方 mod）上做特殊处理，避免覆盖原版。
- 选人界面允许其他人物 mod 接管：关掉 `charselect` 即可完全让出。
- 关闭模块后清理自己加的节点/背景，不残留白底。
- 非 16:9 分辨率下按实际控件矩形布局，而不是写死 1920×1080。
- 长文本按控件宽度缩字号，避免俄语/德语/中文压到相邻元素。

## 8. 搬到 StS1 的结论

ArkUI 的核心不是“换图”，而是三件事：

1. **节点级分面**：按界面类型把每个控件归到一个面，面级开关。
2. **主题令牌**：色板 + 字体 + 形状 + 线宽，一套代码三套皮。
3. **运行时绘制**：线框、刻度、标签、动画都画出来，素材只做点缀。

StS1 没有 Godot 节点树，但有等价的补丁点（`ImageMaster`、`TopPanel`、
`AbstractCard.render`、`DungeonMapScreen`、`ShopScreen` 等）。对应做法见
`SPEC.md` 的映射表。
