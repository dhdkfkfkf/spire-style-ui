# 02 · 参考与许可证台账

本文件只回答：**每个参考能借什么、不能借什么、许可证是否允许。**  
详细源码研究见 `docs/WEB-REFERENCE-RESEARCH.md`；ArkUI 拆解见 `docs/ARKUI-*.md`。

## 1. 八个 GitHub 项目

| 项目 | 许可 | 视觉参考 | 技术复用 | 结论 |
| --- | --- | --- | --- | --- |
| [persona-5-skills](https://github.com/cooperchx-waihei/persona-5-skills) | MIT | 高 | 中：少量 CSS 配方 | 可读 + 少量复用，保留 MIT |
| [persona5-web](https://github.com/Hunkak03/persona5-web) | MIT + 粉丝免责 | 中高 | 低：构建断、含 token 文件 | 只读，不作为依赖 |
| [persona-menu](https://github.com/ant-8/persona-menu) | 无许可证 | 高（原版转场视频） | 无 | 只看节奏，不复用文件 |
| [persona-5-chatbot](https://github.com/acomarcho/persona-5-chatbot) | 无许可证 | 高（动画组织） | 无；含商业字体 | 只读，不复用 |
| [zenless-ui](https://github.com/ChrisChan13/zenless-ui) | MIT | 中高 | 高：token/animation/pattern | 唯一可少量复用的 ZZZ 库 |
| [InterKnot-Web](https://github.com/KawaYiLab/InterKnot-Web) | — | — | 404 | 不作为依据 |
| [ZZZ-Chat](https://github.com/AKindWorld/ZZZ-Chat) | 无许可证 | 高（DM 版式） | 低 | 只读 |
| [zzz-yixuan-webui](https://github.com/RainmeoX/zzz-yixuan-webui) | 无许可证 | 中 | 低 | 只读 |

关键结论：

- **Web 前端代码 ≠ 塔1 模组实现。** 只能借视觉规则、动效曲线、组件结构；最终必须落到 Java 8 + libGDX。
- P5 的红场/网点/旋转适合标题/结算/奖励，不适合长期战斗全屏。
- ZZZ 的黄黑工业语言适合 HUD/商店/宝箱，不适合地图/图鉴/设置全量。
- 8 个项目里只有 `persona-5-skills` 与 `zenless-ui` 是 MIT；其余无许可证或含游戏素材。

## 2. Endfield UI skill

仓库：[hhikr/endfield-ui-skill](https://github.com/hhikr/endfield-ui-skill)  
本地研究副本：`reference/endfield-ui-skill/`（gitignored）

它是什么：

- 一个“终末地风味”的 Agent Skill，浅纸 + 单一酸黄 + 切角 + 宽体拉丁 + 数字记录 + 细线 + 机械动效。
- 明确不使用游戏素材；Saira 字体是 SIL OFL 1.1。
- README 写明代码、模板、token 和规则可自由使用；仓库没有独立 LICENSE 文件，正式分发前建议再向作者确认。

可借：

- 切角 = 可点击；展示容器保持直角。
- 单一强调色只表示当前位置/可点击/提醒。
- 宽体几何拉丁 + 粗体中文；数字用 tabular figures。
- 真实数字装饰；不要假技术文字、条码、坐标、十字标记。
- 细线分区、短而硬的机械动效。

不借：

- 浅纸 + 酸黄主色（会毁掉 H1 的深蓝黑）。
- 整包换肤/模板结构。
- 游戏官方素材/字体。

在本项目中的落地：

- `docs/proposal/ef.css` + `style-switch.js` 的 `STYLE // EDGE` 可选层。
- Saira 字体：`docs/proposal/fonts/Saira.ttf` + `Saira-OFL.txt`。
- 默认仍是 H1；EDGE 关闭。

## 3. ArkUI（塔2）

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

## 4. Persona 参考模组（塔2）

本地包：`E:/BaiduNetdiskDownload/mods/`

| 包 | 内容 | 说明 |
| --- | --- | --- |
| P5Joker | Joker 换皮静默猎手 + P5 战斗 HUD | 角色专属，不是全局 UI |
| P3Makoto | 结城理换皮储君 | 同类 |
| P4Yu | 鸣上悠换皮铁甲战士 | 同类 |
| P5CardArt / P3CardArt | 卡图替换 | 250×190 / 500×380 JPG，独立卡图包 |
| P3MusicBox | 音乐盒 | 音频 |

技术观察：

- 塔2 `.dll + .pck`，Harmony patch `NEnergyCounter`、`NEndTurnButton`、`NCardRewardSelectionScreen`、`NCharacterSelectButton`、`NCard`。
- HUD 是独立贴图，如结束回合 512×192、能量球 512×512、牌堆卡面 648×466。
- 卡图 250×190，大图 500×380；和 ArkUI/塔1 的卡图窗口一致。
- 它们**没有**做全局主菜单/地图/商店换皮；只做角色、HUD、卡图、FX。

借用边界：

- 可借：按节点换皮、角色专属 HUD、卡图包分离、资产命名、动效节奏。
- 不可借：Persona 立绘/卡图/音频/UI 贴图；塔2 DLL 代码；角色专属硬编码。

## 5. 本机塔1完整换皮反证

- `mods/garden.jar`（约 25MB）
- `mods/zixiu.jar`（约 38MB）

它们证明：**塔1 可以做完整 UI/角色换皮**，不是引擎限制。  
本项目的困难是覆盖率和补丁策略，不是“塔1不能做”。

## 6. 版权总则

- Arknights/明日方舟素材版权归 Hypergryph。
- ArkUI 模组归 Boninall。
- Persona/Atlus 素材归 Atlus；参考模组无许可证，按 all rights reserved 处理。
- 本项目不重新分发以上素材；只保留研究副本在 `reference/`（gitignored）。
- 对外发布只带自制/已授权素材，并附字体许可证（Saira OFL）。
