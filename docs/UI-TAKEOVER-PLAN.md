# 完整 UI 接管开发计划

原则：**替换 UI ≠ 重写逻辑**。每个界面都走同一条流水线：
`盘点绘制源 → 隐藏/替换视觉 → 接管或保留输入 → 接回原版动作 → 回归测试 → 兼容性复核`。

难度标记：★=1 天级，★★=数天，★★★=一周以上或有硬耦合。
"输入"列写的是**必须处理**的原版输入入口（不处理就会"看不见但能点"）。

---

## 阶段 A：基础能力（先于任何界面接管）

| # | 任务 | 验收 |
|---|---|---|
| A1 | `UiBootstrap` 接线 BaseMod 的 PostUpdate / Render | 日志可见每帧调用，无异常 |
| A2 | `UiLayout`：1920×1080 → 世界坐标，16:9/16:10 等比 | 三个分辨率下参照框位置一致 |
| A3 | `UiRenderer`：贴图/区域/文字/纯色/九宫格 | 最小测试模组清单全部通过 |
| A4 | `UiInput`：Hitbox + 悬停/点击 | 按钮回调正确，控制台可观察 |
| A5 | `UiAssets`：纹理/字体缓存 | 反复进出页面不增显存 |
| A6 | `UiAnimation`：淡入/位移/缩放/缓动 | 动画 60fps 无明显抖动 |
| A7 | 原版输入策略工具：禁用/恢复某组 Hitbox | 禁用后原版按钮不再响应 |

---

## 阶段 B：逐界面接管（按难度与耦合排序）

### 1. 主菜单 ★★

| 项 | 内容 |
|---|---|
| 原版绘制 | `MainMenuScreen.render`：`TitleBackground.render` → `MenuCancelButton.render` → `renderNameEdit` → `MenuButton.render`×N → `ConfirmPopup` → 按 `CurScreen` 分子界面（`CharacterSelectScreen` / `MenuPanelScreen` / …）【实测】 |
| 原版输入 | `MainMenuScreen.update()` → `MenuButton.update()` 内 `hb.update()` → 命中调 `buttonEffect()`【实测】 |
| 可隐藏元素 | 背景/云/logo（`TitleBackground`）、`MenuButton` 的贴图与文字、`menuPanel` 系列 |
| 可复用逻辑 | `MenuButton.buttonEffect()`（public）、`MenuPanelScreen.open(...)`、`MainMenuScreen.hideMenuButtons()/darken()` |
| 接管方式 | 先替换 `TitleBackground` 与 `MenuButton` 的贴图/字体（视觉层）；再 patch `MenuButton.render` 自绘；最后按需隐藏 `TitleBackground`、保留其 `update` |
| 风险 | 整体取消 `MainMenuScreen.render` 会连带隐藏其他模组经 `buttons` 注入的入口；`receiveRender` 中 BaseMod 徽章会浮在自定义菜单上 |
| 依赖 | A1–A6 |

### 2. 角色选择 ★★

| 项 | 内容 |
|---|---|
| 原版绘制 | `CharacterSelectScreen.render`（由 `MainMenuScreen.render` 的 `CurScreen` 分支调用）【实测：switch 分支存在】 |
| 原版输入 | `CharacterSelectScreen.update`（同类模式：hitbox + 状态机）【待逐方法确认】 |
| 可复用逻辑 | 角色选择状态字段（`AbstractPlayer` 子类列表、`Settings` 存档槽）、确认按钮动作 |
| 风险 | BaseMod 的 `CustomCharacterSelectScreen` 与 `SwapCharacterSelectScreen` 补丁会改写该界面 → 自绘必须兼容自定义角色模组，否则等于屏蔽它们的角色 |
| 依赖 | 主菜单完成 |

### 3. 地图 ★★★

| 项 | 内容 |
|---|---|
| 原版绘制 | `AbstractDungeon.render` 的 `CurrentScreen.DUNGEON_MAP` 分支 → `DungeonMapScreen.render`【实测：分支存在】 |
| 原版输入 | `DungeonMapScreen.update`（节点 hitbox、拖拽滚动）【待逐方法确认】 |
| 可复用逻辑 | `AbstractDungeon.map`（节点图）、`MapRoomNode`、`DungeonMapScreen` 的节点点击 → `AbstractDungeon.nextRoom` |
| 接管方式 | 自绘节点/路径/房间图标；点击命中自定义节点后，调用原版同一套 `nextRoom`/房间进入逻辑（**不重写**） |
| 风险 | 地图滚动与缩放逻辑复杂；`MapRoomNode` 的邻接与可见性由原版算，自绘只能读不能改 |
| 依赖 | 布局与滚动组件 |

### 4. 商店 ★★

| 项 | 内容 |
|---|---|
| 原版绘制 | `ShopRoom.render` → `Merchant.render` + `AbstractRoom.render`；商品在 `com.megacrit.cardcrawl.shop.ShopScreen`、`StoreRelic/StorePotion`【实测：类名与调用链】 |
| 原版输入 | `ShopScreen.update`（商品 hover/click、purge）【待逐方法确认】 |
| 可复用逻辑 | `ShopScreen.purchaseCard/purchaseRelic/purchasePotion` 一类方法（签名待确认） |
| 接管方式 | 自绘商品板/价格/金币；点击调用原版购买方法 |
| 风险 | 商品位置由原版排布；价格折扣、会员卡、商店遗物都影响逻辑 → 只读状态展示，别自己算价 |
| 依赖 | 阶段 A + 卡牌/遗物/药水贴图 |

### 5. 休息处 ★★

| 项 | 内容 |
|---|---|
| 原版绘制 | `RestRoom.render` → `CampfireUI.render` + `AbstractRoom.render`【实测】 |
| 原版输入 | `CampfireUI.update`（选项 hitbox）【待确认】 |
| 可复用逻辑 | 篝火选项列表（休息/锻造/回忆…）、`RestRoom` 的选项对象 |
| 风险 | 选项是模组扩展点（其他模组会加篝火选项）→ 自绘必须动态读取选项列表，不能硬编码 3 个 |
| 依赖 | 按钮组件 |

### 6. 宝箱 ★★

| 项 | 内容 |
|---|---|
| 原版绘制 | `TreasureRoom.render` → `AbstractChest.render`【实测】 |
| 原版输入 | `AbstractChest.update`（开箱）【待确认】 |
| 可复用逻辑 | 箱体类型与小/中/大箱掉落逻辑 |
| 风险 | 低；主要是开箱动画与遗物展示的衔接 |
| 依赖 | 遗物图标 |

### 7. 事件 ★★★

| 项 | 内容 |
|---|---|
| 原版绘制 | `EventRoom.render` → `AbstractEvent.render` + `AbstractRoom.renderEventTexts`【实测】 |
| 原版输入 | `AbstractEvent.update` + 选项按钮 `EventOption`【待确认】 |
| 可复用逻辑 | 事件文本、选项、结果结算（全部由原版事件类驱动） |
| 风险 | 事件数量多、布局各异；其他模组事件自定义文本长度与选项数 → 自绘必须做**自适应文本布局** |
| 依赖 | 文本排版组件（自动换行/滚动） |

### 8. 奖励界面 ★★

| 项 | 内容 |
|---|---|
| 原版绘制 | `CombatRewardScreen` / `CardRewardScreen`（`AbstractDungeon` 的屏幕分支）【类名实测，分支待逐方法确认】 |
| 原版输入 | 奖励项 hover/click、跳过按钮 |
| 可复用逻辑 | `AbstractReward` 列表与领取动作 |
| 风险 | 奖励由战斗/事件动态生成，种类多（金币/卡/遗物/药水/圣物） |
| 依赖 | 卡牌/遗物/药水渲染 |

### 9. 图鉴与设置 ★★

| 项 | 内容 |
|---|---|
| 原版绘制 | `CardLibraryScreen`、`OptionsPanel`（经 `MainMenuScreen.render` 分支）【实测类名】 |
| 原版输入 | 各自 `update`；设置项是 `OptionsPanel` 内部列表 |
| 可复用逻辑 | 设置项读写（音效/画面/语言）、图鉴筛选状态 |
| 风险 | 设置项是**其他模组的传统扩展点**（BaseMod `ModPanel`/`EasyConfigPanel` 独立绘制）；自绘设置页不能替代它们，应保留入口 |
| 依赖 | 列表/滚动组件 |

### 10. 战斗 HUD ★★★

| 项 | 内容 |
|---|---|
| 原版绘制 | `AbstractDungeon.render` 的 `CurrentScreen` 分支 + `AbstractRoom.render`（怪物/玩家）+ `TopPanel`（顶栏、能量球、牌堆/地图按钮）+ `EndTurnButton` |
| 原版输入 | `TopPanel.update`（`settingsHb/deckHb/mapHb/goldHb/hpHb...`）、`EndTurnButton.update`、手牌 `AbstractCard` 的拖拽/目标选择 |
| 可复用逻辑 | 所有数值与按钮动作（`TopPanel` 的 hitbox 对应原版动作） |
| 接管方式 | **贴图优先**：顶栏/能量球/结束回合/牌堆按钮走材质替换（已有 `ImageMasterPatches`）；数值条等代码绘制部分最后处理 |
| 风险 | 手牌拖拽、目标箭头、出牌结算与 `AbstractCard`/`AbstractDungeon` 深度耦合，**不自绘交互层** |
| 依赖 | 全部基础组件 |

### 11. 卡牌 / 遗物 / 药水细节 ★★★

| 项 | 内容 |
|---|---|
| 原版绘制 | 卡框/卡背/能量球是 `ImageMaster` 的 **public static `AtlasRegion` 字段**（`CARD_ATTACK_BG_*`、`CARD_*_ORB`…）【实测】 |
| 接管方式 | 直接替换这些静态区域引用，指向自定义 `TextureRegion`；卡面文字用 `FontHelper` 字体与位置参数微调 |
| 风险 | 卡图/角色原画不许改（项目边界）；替换区域必须与原区域同尺寸/同锚点，否则卡牌布局错位 |
| 依赖 | 卡框素材产出 |

---

## 阶段 C：回归与兼容

| 任务 | 验收 |
|---|---|
| 全量模组环境启动 | 与 garden/zixiu/spire-pilot 共存启动无崩溃 |
| 干净档（BaseMod+StSLib+本模组） | 三档分辨率进主菜单/战斗/地图 |
| 输入冲突检查 | 每个接管页面：原版按钮能否被误点 |
| 性能 | 主菜单/战斗帧率不低于原版 −5% |
| 回退开关 | 每个界面模块可单独关闭，关闭后与未装模组一致 |

---

## 依赖关系图（简化）

```
A1/A2/A3/A4/A5/A6
        │
        ├── 主菜单 ── 角色选择
        │        └── 图鉴/设置（复用列表组件）
        ├── 地图（需滚动组件）
        ├── 商店/休息/宝箱/事件/奖励（需卡牌·遗物·药水渲染）
        └── 战斗 HUD（贴图优先）── 卡牌/遗物/药水细节
```

---

## 明确不做的接管

- 不重写 `AbstractCard` 的拖拽、目标选择、出牌、结算。
- 不替换 `AbstractDungeon` 的场次/房间/存档状态机。
- 不接管其他模组自己的面板与按钮。
