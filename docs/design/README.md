# Spire Style 设计文稿

这是 `spire-style` 的**规范入口**，给下一个 agent / 设计师 / 实现者用。  
目标不是解释“我们做过什么”，而是让人能**按同一套规则精确复刻**，并知道哪些地方不能照抄浏览器原型。

## 先读顺序

1. `01-PRINCIPLES.md` — 第一性原理、边界、判断规则
2. `02-REFERENCES.md` — 8 个 GitHub 项目、Endfield skill、ArkUI、Persona 参考模组、许可证与可借用范围
3. `03-VISUAL-SYSTEM.md` — H1 的色板、字体、栅格、组件、卡牌、动效
4. `04-SCREEN-SPECS.md` — 八屏逐屏规格与缺失界面
5. `05-IMPLEMENTATION-CONTRACT.md` — 塔1 四类绘制源、模块、路径、补丁策略、当前真实现状
6. `06-DECISIONS.md` — 用户明确意见、被否决方向、仍待决定的问题
7. `07-REPRODUCTION.md` — 构建、安装、验证、验收清单

## 权威顺序

发生冲突时，按以下顺序取信：

1. **用户明确否决/确认的决策**（`06-DECISIONS.md`）
2. **`docs/design/03-VISUAL-SYSTEM.md` 的规范值**
3. **`docs/proposal/*.html / *.css` 的实际 CSS 值**（仅作为 H1 视觉的精确来源）
4. 截图（`docs/proposal/assets/`）只证明“看起来是什么”，不证明实现方式
5. 旧版 `versions/` 只作历史对照，不是当前规范

## 项目路径

```text
C:/Users/10797/ZCodeWorkspace/spire-style
```

> 旧路径 `spire-arkui` 已不存在；不要再用旧链接。

## 当前定位

- 游戏：Slay the Spire 1（12-18-2022）
- 加载器：ModTheSpire 3.30 / BaseMod / StSLib
- 语言：Java 8 + libGDX
- 默认视觉：H1 档案终端（深蓝黑 + 红 + 纸白）
- 可选视觉：EDGE（工业切角 + Saira 宽体）+ 保留 `archive` 默认
- 范围：UI-only；卡图、角色、怪物、遗物、药水原画不动
- AI 娘：UI 装饰，不是可玩角色
- 主题：默认内置进 jar；外置主题只作为高级覆盖

## 关键文件

| 文件 | 作用 |
| --- | --- |
| `docs/design/*` | 本设计文稿 |
| `docs/UI-SCOPE.md` | 只改 UI 的范围与 13 模块 |
| `docs/STS1-UI-TECH-REPORT.md` | 塔1 绘制/接管的实测技术报告 |
| `docs/UI-FRAMEWORK-DESIGN.md` | Java UI 框架设计 |
| `docs/UI-MIGRATION-MAP.md` | 浏览器 → 塔1 的映射 |
| `docs/UI-TAKEOVER-PLAN.md` | 逐界面接管计划与难度 |
| `docs/UI-PROTOTYPE-INVENTORY.md` | 浏览器原型资产/组件盘点 |
| `docs/MOTION-SPEC.md` | 动效规范 |
| `docs/WEB-REFERENCE-RESEARCH.md` | 8 个 GitHub 项目的源码/许可证研究 |
| `docs/proposal/` | H1 的视觉标准与可交互原型 |
| `spire-style-theme/` | 主题贴图（默认内置） |
| `src/main/java/spirestyle/` | Java 实现 |

## 一句话

**H1 是规范，EDGE 是可选层；浏览器是视觉标准，Java 是唯一实现；不要用一张 PNG 去覆盖图集/代码绘制/文字。**
