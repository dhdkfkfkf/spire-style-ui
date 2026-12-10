# 07 · 复刻与验收

## 1. 环境

```text
项目：C:/Users/10797/ZCodeWorkspace/spire-style
游戏：D:/Steam/steamapps/common/SlayTheSpire
JDK：C:/Users/10797/.jdks/jdk8u512-b09
ModTheSpire：workshop/content/646570/1605060445/ModTheSpire.jar
BaseMod：workshop/content/646570/1605833019/BaseMod.jar
StSLib：workshop/content/646570/1609158507/StSLib.jar
```

要求：JDK 8、游戏 12-18-2022、MTS 3.30、BaseMod 5.56、StSLib。

## 2. 构建

```bash
cd C:/Users/10797/ZCodeWorkspace/spire-style
bash scripts/build.sh
```

产物：

```text
mod/spire-style.jar
```

默认 `EMBED_THEME=1`，主题打进 jar；首次运行解压到游戏根目录 `spire-style-theme-embedded/`。

可覆盖环境变量：

```bash
GAME_DIR=... WORKSHOP_DIR=... JDK_HOME=... bash scripts/build.sh
```

## 3. 安装

1. 删除旧的 `mods/arkui.jar`（会与本模组抢贴图）。
2. 复制 `mod/spire-style.jar` 到：

```text
D:/Steam/steamapps/common/SlayTheSpire/mods/spire-style.jar
```

3. 主题不需要另装；想改素材时，把 `spire-style-theme/` 放到游戏根目录，优先于内置主题。
4. MTS 勾选 **尖塔风格 UI**（依赖 BaseMod、StSLib）。

## 4. 测试档

优先用干净档：

```text
BaseMod + StSLib + spire-style
```

不要在全量模组旧存档上验证：

- `togawasakimod` 的 `KingsSaveable.onLoad` 会 NPE；
- 不是 UI 模组问题。

日志：

```text
SlayTheSpire/spire-style.log
```

自检：

```text
游戏根目录创建 spire-style-selftest.flag
→ 生成 spire-style-theme/coverage.txt（或 embedded 目录）
```

## 5. 视觉预览

```bash
cd docs/proposal
python -m http.server 8765 --bind 127.0.0.1
# http://127.0.0.1:8765/
```

入口：

- `hero.html` H1 主菜单
- `combat.html` 战斗
- `map.html` 地图
- `shop.html` 商店
- `reward.html` / `event.html` / `rest.html` / `treasure.html`

## 6. 复刻顺序

1. 读 `03-VISUAL-SYSTEM.md`，建立 token。
2. 读 `04-SCREEN-SPECS.md`，按屏搭组件。
3. 读 `05-IMPLEMENTATION-CONTRACT.md`，先做独立贴图层。
4. 主菜单：`MainMenuPage` + `MenuButtonRenderPatch` + `TitleBackgroundRenderPatch`。
5. 顶栏/结束回合/格挡：`ImageMasterPatches` + 主题图。
6. 能量球：11 层 red/green/blue/purple。
7. 主菜单子面板：`menuPanel2/3/4 + frame + highlight`。
8. 卡框：atlas region 替换或 `AbstractCard.render` 叠绘。
9. 其余界面按 `UI-TAKEOVER-PLAN.md`。

## 7. 验收清单

### 视觉

- [ ] 1920×1080 与 1920×1200 不裁、不重叠、不纵向拉伸。
- [ ] 主菜单标题 `杀戮尖塔`，菜单 6 行，AI 娘 01–07 可切。
- [ ] 顶栏、结束回合、格挡有主题变化。
- [ ] 能量球 11 层已换（至少红职业）。
- [ ] 卡框比例 300×420；手牌 210×294；商店 270×378；奖励 300×420。
- [ ] 卡图窗口 250×190，不被拉伸。
- [ ] 卡图/角色/怪物/遗物/药水原画未被替换。
- [ ] 16:10 布局安全区正确。

### 行为

- [ ] 主菜单可进/可退；原版入口仍可点。
- [ ] 所有自定义装饰层 `pointer-events` 不改变热区。
- [ ] 关模块后完全回退原版。
- [ ] 输入不与其他模组冲突。
- [ ] 全量模组环境与干净档都能启动。

### 代码

- [ ] `spire-style.jar` 可构建。
- [ ] 主题内置可解压；外置覆盖可用。
- [ ] `spire-style.log` 无异常。
- [ ] `coverage.txt` 覆盖/缺失路径符合预期。
- [ ] 旧 `arkui.jar` 已删除。

## 8. 关键证据文件

| 文件 | 内容 |
| --- | --- |
| `docs/proposal/assets/h1-companion-sheet.png` | H1 四屏总览 |
| `docs/proposal/assets/hero-h1.png` | 主菜单 H1 |
| `docs/proposal/assets/h1-combat.png` | 战斗 |
| `docs/proposal/assets/h1-map.png` | 地图 |
| `docs/proposal/assets/h1-shop.png` | 商店 |
| `docs/proposal/assets/h1-reward.png` | 奖励 |
| `docs/proposal/assets/h1-event.png` | 事件 |
| `docs/proposal/assets/h1-rest.png` | 休息 |
| `docs/proposal/assets/h1-treasure.png` | 宝箱 |
| `docs/proposal/assets/theme-h1-assets.png` | 主题 16 张贴图 |
| `docs/proposal/assets/topbar-compare-labeled.png` | 顶栏游戏内 vs 主题图 |

## 9. 禁止

- 不复制 Arknights/ArkUI/Persona 的素材、字体、音频、UI 贴图。
- 不把 `reference/` 研究副本打进发布包。
- 不替换游戏原画/数值/存档。
- 不用“再加一张 PNG”解决图集/代码绘制/文字。
- 不在全量模组旧存档上验证。
