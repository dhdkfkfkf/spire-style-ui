# SPEC — ArkUI for Slay the Spire 1

## 1. 目标

在 StS1 上实现接近 StS2 ArkUI 的**全界面换皮**：

- 视觉：明日方舟式深蓝底 + 白色/青色蓝图线稿、测量刻度、坐标圆环、扫描线、轻量故障感。
- 覆盖：主菜单、角色选择、顶栏、战斗 HUD、卡牌、能量球、地图、事件、商店、奖励、篝火、图鉴、设置。
- 行为：不改变任何游戏逻辑、卡牌数值、存档结构；只改绘制与资源。
- 可配置：模块级开关、主题包路径、覆盖透明度、动画开关。

## 2. 技术路线

### 2.1 资源接管（M0，已完成）

StS1 的 UI 贴图统一经 `ImageMaster.loadImage` 加载。补丁：

```java
@SpirePatch(clz = ImageMaster.class, method = "loadImage", paramtypez = {String.class})
public static class LoadImage {
    @SpirePrefixPatch
    public static SpireReturn<Texture> Prefix(String path) {
        Texture t = StyleTheme.override(path, true);
        return t != null ? SpireReturn.Return(t) : SpireReturn.Continue();
    }
}
```

主题包按 `images/ui/...` 原路径镜像。好处：

- 446 个 `ImageMaster` 静态字段无需逐个反射。
- 未覆盖的路径自动回退，支持渐进式换皮。
- 主题可独立更新，不必重编 jar。

### 2.2 布局级覆盖（M1+）

纯贴图不够的部分用 `@SpirePostfixPatch` 叠绘：

| 界面 | 补丁点 | 做法 |
| --- | --- | --- |
| 主菜单 | `MainMenuScreen.render` | 背景蓝图网格、标题重绘、面板边框 |
| 顶栏 | `TopPanel.render` | 血条/金币/层数重绘，刻度与标签 |
| 战斗 HUD | `AbstractPlayer.render` / `AbstractCreature.render` | 血条改线框、格挡改六边形 |
| 卡牌 | `AbstractCard.render` | 卡框/稀有度描边/费用圆环 |
| 能量球 | `EnergyOrb` 子类 | 线框球 + 充能刻度 |
| 地图 | `DungeonMapScreen.render` | 节点改坐标点、连线改虚线 |
| 事件 | `EventRoom.render` | 对话框蓝图化 |
| 奖励/商店 | `CombatRewardScreen.render` / `ShopScreen.render` | 面板与按钮 |

### 2.3 动画与 Shader（M2+）

- 蓝图线条：`ShapeRenderer` 画线段，按时间推进“绘制进度”。
- 扫描线/噪点：全屏 `ShaderProgram`，在 `AbstractDungeon.render` 之后叠一层。
- 悬停反馈：按钮 hover 时线段加粗/发光，不改变点击热区。
- 性能：动画层限制在 60 FPS 预算内，低配开关可关。

### 2.4 配置系统（M1）

`SpireConfig` 字段：

| key | 类型 | 默认 | 说明 |
| --- | --- | --- | --- |
| `enabled` | bool | true | 总开关 |
| `themePath` | string | `spire-style-theme` | 主题包路径 |
| `debug` | bool | false | 输出覆盖日志 |
| `overlayAlpha` | float | 0.85 | 叠绘透明度 |
| `blueprintAnim` | bool | true | 蓝图线条动画 |
| `scanline` | bool | true | 扫描线 |
| `module.mainMenu` | bool | true | 主菜单模块 |
| `module.combat` | bool | true | 战斗模块 |
| `module.cards` | bool | true | 卡牌模块 |
| `module.map` | bool | true | 地图模块 |
| `module.screens` | bool | true | 事件/商店/奖励/篝火 |

## 3. 里程碑

### M0 — 管线打通（当前）

- [x] 外置主题包加载 + 路径镜像
- [x] `ImageMaster` 双 `loadImage` 重载接管
- [x] 配置持久化
- [x] 462 路径覆盖率自检
- [x] 蓝图风占位主题生成器
- [x] 构建脚本 / 安装说明

验收：装 jar + 占位主题，主菜单与顶栏出现蓝图风贴图；日志打印覆盖率。

### M1 — 主界面可看

- [ ] 主菜单背景、面板、按钮全套
- [ ] 顶栏血条/金币/层数/药水/卡组按钮
- [ ] 战斗 HUD：血条、格挡、意图、回合结束按钮
- [ ] 模块开关生效
- 验收：不看原版也能认出是“方舟蓝图风”。

### M2 — 卡牌与能量

- [ ] 攻击/技能/能力/状态/诅咒卡框
- [ ] 稀有度描边、升级描边、费用圆环
- [ ] 卡面网格与全息层
- [ ] 能量球四职业变体
- 验收：卡牌在手中、抽牌堆、图鉴、奖励界面都一致。

### M3 — 全界面

- [ ] 地图节点与连线
- [ ] 事件/商店/奖励/篝火/宝箱
- [ ] 角色选择、图鉴、统计、设置
- [ ] 死亡/胜利界面
- 验收：一局完整流程无原版 UI 漏出。

### M4 — 质感与发布

- [ ] 蓝图线条动画、扫描线、悬停反馈
- [ ] 主题配置面板（游戏内）
- [ ] 性能与兼容性（BaseMod/StSLib/常见 QoL 模组）
- [ ] 主题包打包工具与文档
- 验收：可发布，含卸载说明与素材授权声明。

## 4. 非目标

- 不改卡牌数值、遗物、敌人、事件逻辑。
- 不替换游戏主 jar，不修改存档结构。
- 不内置 Arknights 或 ArkUI 的受版权保护素材。
