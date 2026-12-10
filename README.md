# spire-style — 尖塔风格 UI：杀戮尖塔 1 全界面换皮

目标：给《杀戮尖塔 1》（12-18-2022 / ModTheSpire 3.30 / BaseMod / StSLib）做一套
**H1 档案终端**风格的界面皮肤，模块化、节点级接管，未覆盖处自动回退原版。

方法论参考了《杀戮尖塔 2》的界面模组（见 `docs/ARKUI-*.md` 的拆解笔记），
只借结构与思路，不使用其素材、代码或主题包。

## 设计文稿（规范入口）

**先读 [`docs/design/README.md`](docs/design/README.md)。** 这套文稿按第一性原理组织，
覆盖设计原则、参考项目与许可证、H1 视觉系统、逐屏规格、塔1 实现契约、用户决策记录、复刻与验收；
冲突时以 `06-DECISIONS.md` 和 `03-VISUAL-SYSTEM.md` 为准。

## 当前状态：M0 完成，M1 起步

已实现：

- **主题内置 + 可外置覆盖**：默认把主题打包进 jar，首次运行解压到游戏根目录 `spire-style-theme-embedded/`；
  玩家只装一个 jar。想改素材时，把 `spire-style-theme/` 放到游戏根目录即可优先于内置主题。
- **单点接管**：`@SpirePrefixPatch` 拦截 `ImageMaster.loadImage(String)` 与 `loadImage(String, boolean)`，
  命中主题包就直接返回自定义 `Texture`，未命中就回退原版。
- **13 个模块开关**：卡牌与遗物、牌框、战斗 HUD、地图、主菜单、选人、事件、奖励与商店、
  结算、百科、设置与弹窗、鼠标指针、回合横幅；按贴图路径自动归类，关掉即回退原版。
- **三套主题令牌**：`StylePalette` 内置 SURVEY / DARKWOOD / AMBER 的色板（参考自 StS2 界面模组），
  供后续自绘线框、刻度、标签使用。
- **配置**：`SpireConfig` 持久化总开关、主题包路径、主题 ID、按钮形状、布局、横幅位置、亮度、调试。
- **覆盖率自检**：`spire-style-selftest.flag` 存在时统计 462 个已知贴图路径的覆盖情况，写 `spire-style-theme/coverage.txt`。
- **占位主题生成器**：`tools/make_placeholder_theme.py` 生成蓝图风占位图，先跑通“看得见”的换皮。

参考拆解（`docs/`）：

- `ARKUI-DESIGN-NOTES.md` — 工坊公开说明里的设计目标
- `ARKUI-ASSETS.md` — 67 个素材/字体的清单与“通道遮罩”技法
- `ARKUI-MECHANICS.md` — `[ModInitializer]` + `SceneTree.NodeAdded` 分面架构、13 模块、色板

还没做（见 `docs/SPEC.md`）：主菜单/战斗 HUD 布局级改动、卡框、能量球、地图、事件、商店、
蓝图线条动画、扫描线/辉光 Shader、游戏内设置面板。

## 视觉提案（浏览器版）

[`docs/proposal/index.html`](docs/proposal/index.html)：可切换的概念稿集合。

- **当前方向：H1 档案终端**（`hero.html`、`combat.html`、`map.html`、`shop.html`、`reward.html`、`event.html`、`rest.html`、`treasure.html`）
- 可选层：EDGE（Endfield 结构规则），默认关闭
- 历史方向 A–F（P5/P3R/融合/自由/深度 P5/绝区零）只作研究留档，不是当前规范
- 每个界面附 Research Basis（8 个 GitHub 仓库的许可证与可复用性）和 Comparison（覆盖力/一致性/长时舒适度）

打开方式：

```bash
cd docs/proposal
python -m http.server 8765 --bind 127.0.0.1
# http://127.0.0.1:8765/
```

研究底稿：[`docs/WEB-REFERENCE-RESEARCH.md`](docs/WEB-REFERENCE-RESEARCH.md)。

范围边界：[`docs/UI-SCOPE.md`](docs/UI-SCOPE.md) —— 只改 UI，不换卡图/角色/怪物/遗物/药水原画；AI 娘只做 UI 装饰。

动效规范：[`docs/MOTION-SPEC.md`](docs/MOTION-SPEC.md) —— ArkUI 的入场/持续/交互动效拆解、时长曲线、StS1 落地与性能预算。

## 构建

需要 JDK 8、游戏 12-18-2022、ModTheSpire、BaseMod、StSLib。

```bash
./scripts/build.sh
# 或
powershell -NoProfile -File scripts/build.ps1
```

产物：`mod/spire-style.jar`。

默认路径（可用环境变量覆盖）：

- JDK：`C:/Users/10797/.jdks/jdk8u512-b09`
- 游戏：`D:/Steam/steamapps/common/SlayTheSpire`
- 创意工坊依赖：`D:/Steam/steamapps/workshop/content/646570/{1605060445,1605833019,1609158507}`

## 安装

1. 把 `mod/spire-style.jar` 放进游戏的 `mods/`（旧版 `arkui.jar` 要删掉，否则两个模组会同时抢贴图）。
2. 主题已内置，无需额外安装；想改素材再放 `spire-style-theme/` 到游戏根目录。
3. ModTheSpire 里勾选 **尖塔风格 UI**（依赖 BaseMod、StSLib）。

## 主题包格式

```
spire-style-theme/
├─ theme.properties          # id/name/version/author，可省略
├─ images/
│  └─ ui/...                 # 与游戏 desktop-1.0.jar 内路径一一对应
└─ coverage.txt              # 自检生成，不属于主题
```

游戏内路径 `images/ui/topPanel/bar.png` 对应主题文件 `spire-style-theme/images/ui/topPanel/bar.png`。
主题没提供的图自动回退原版，可以只覆盖一部分先看效果。

## 授权与来源

- 本仓库**不包含** Arknights 美术、字体或 ArkUI 的任何原始资源，也不打包第三方主题。
- Arknights 素材版权归 Hypergryph；ArkUI 模组归 Boninall。复刻请使用自制或已获授权的素材。
- 反向拆解仅用于研究实现方式，不重新分发原模组文件。
