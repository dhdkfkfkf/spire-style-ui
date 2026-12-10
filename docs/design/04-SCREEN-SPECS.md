# 04 · 逐屏规格

所有屏幕以 `1920×1080` 为基准；16:10 时增加高度，不纵向拉伸。  
视觉标准文件：`docs/proposal/*.html / *.css`。本文件写结构与语义，像素细节以 CSS 为准。

## 1. 主菜单 · 杀戮尖塔 / SLAY THE SPIRE

- 文件：`hero.html` / `hero.css` / `hero.js`
- 眉标：`SPIRE ARCHIVE // 主目录`
- 标题：`杀戮尖塔`；拉丁：`SLAY//THE SPIRE`
- 菜单 6 行：继续攀登 / 新的轮回 / 每日挑战 / 图鉴 / 设置 / 退出。
- 选中行：纸白底、黑字、红色左条、硬阴影；未选中半透明深色。
- 右侧：AI 娘全彩原画 + 红色残影 + 竖向 `007 / ARCHIVE INDEX`。
- 右下：Q 版助手 + `ARCHIVE ONLINE` 白气泡。
- 底部：`SUBJECT 01–07`，切换 7 位 AI 娘（人物/Q/标签一起换）。
- 顶部 rail：`MEGACRIT // SPIRE ARCHIVE`、barcode、`TERMINAL 07`、导航、日期。
- 印章：`CLASSIFIED`。
- 不做：P5 红场铺满、巨手、漫画格、勒索信标题。

## 2. 战斗 HUD · COMBAT

- 文件：`combat.html` / `combat.css` / `combat.js`
- 顶栏：头像/名称、HP 62/80、格挡、ACT/FLOOR/GOLD、药水、牌堆、A10。
- 战场：左侧玩家占位（原版角色），右侧 3 个敌人占位（原版怪物）；意图/血条/状态/目标框。
- 手牌：5 张，`210×294`；卡图 `175×133`。
- 能量球：3；结束回合红色斜切板；牌堆按钮；战斗日志。
- 交互：出牌、能量扣减、结束回合、敌方回合、悬停大卡预览、遗物/药水 tooltip。
- 原画锁定：`ORIGINAL CHARACTER`、`MONSTER ART LOCKED`、`原版卡图`。
- 不做：自绘拖拽/目标箭头/结算；沿用原版。

## 3. 地图 · 城市 / THE CITY

- 文件：`map.html` / `map.css` / `map.js`
- 页头：`II` + `城市` + `THE CITY` + `ACT II · SECT. 02`。
- 顶部：FLOOR 15 / VISITED 11 / ROOMS 28；右侧 MAP INTEGRITY/THREAT（H1 风味；EDGE 换成真实计数）。
- 主体：节点形状（战斗/精英/休息/商店/未知/宝箱/首领）、虚线/实线路径、红色已走、青色可到达、当前标记。
- 右侧图例：形状 + 中英 + 数量；悬停高亮同类、点击钉住。
- 底部：选中路线信息、RATIO、MOTION、返回。
- 不做：改地图生成/可达性；只读原版节点。

## 4. 商店 · 商人 / MERCHANT

- 文件：`shop.html` / `shop.css` / `shop.js`
- 页头：`03` + `商人` + `MERCHANT // ONLINE`；`TERMINAL 03 // PRICES FIXED`。
- 左侧：原版商人插画槽（`ART LOCKED // 原画不动`）+ 白纸气泡。
- 货架：5 张卡 `270×378`，卡图 `225×171`；费用/类型/描述/稀有度/价签。
- 战利品：3 个遗物/药水/宝箱格；价格；悬停 tooltip。
- 库存清单：STOCK / SOLD / RARITY MIX / GOLD。
- 删牌服务：75G、确认弹窗、完成后锁定。
- 交互：购买扣金币、`SOLD` 章、库存/售出联动；RATIO/MOTION/返回。
- 不做：改价格/折扣/会员卡逻辑；只读展示。

## 5. 奖励 · 奖励 / REWARDS

- 文件：`reward.html` / `reward.css` / `reward.js`
- 页头：`04` + `奖励` + `REWARDS`；`SECT. 04 · SALVAGE RECORD`。
- 左：`COMBAT RECORD`：VICTORY、3 个敌人、回合/伤害/层数。
- 中：3 张卡 `300×420`；选一张；`TAKEN` 章；其余变暗；1/2/3 键可选。
- 右：`SALVAGE`：金币/遗物/药水，单独领取；`CLAIM ALL`。
- 底：`REWARD MANIFEST` + `PROCEED`；`SKIP CARD`。
- 不做：编造奖励掉落；读原版奖励列表。

## 6. 事件 · 图书馆 / THE LIBRARY

- 文件：`event.html` / `event.css` / `event.js`
- 页头：`05` + `图书馆` + `THE LIBRARY`；`SECT. 05 · EVENT RECORD`。
- 左：原版事件插画槽（`ART LOCKED // 原画不动`）+ 无题册子几何。
- 右：事件文本、3 条分支、结果条、摘录。
- 分支：阅读残页（+1 卡）/ 抄写索引（-8HP +75G）/ 合上册子（离开）。
- 交互：选中即结算、HP/金币更新、`EVENT LOG`、PROCEED 回地图。
- 扩展：其他模组事件文本/选项数不同；实现必须自适应，不能硬编码 3 条。

## 7. 休息处 · 休息处 / REST SITE

- 文件：`rest.html` / `scene.css` / `rest.css` / `rest.js`
- 页头：`06` + `休息处` + `REST SITE`；`SECT. 06 · RECOVERY RECORD`。
- 左：CSS 篝火/原版休息插画槽（`ART LOCKED`）。
- 右：休息（+18 HP 至上限）/ 锻造（打开 3 张 `210×294` 卡，升级一张）。
- 底部：`RECOVERY LOG`、恢复清单、PROCEED。
- 扩展：其他模组会加篝火选项；实现必须动态读选项，不能只画两个。

## 8. 宝箱 · 宝箱 / TREASURE

- 文件：`treasure.html` / `treasure.css` / `treasure.js`
- 页头：`07` + `宝箱` + `TREASURE`；`SECT. 07 · TREASURE RECORD`。
- 左：宝箱几何/原版宝箱槽（`ART LOCKED`）、OPEN 按钮。
- 右：SEALED → 开箱 → 遗物揭示（罗盘）；TAKE / LEAVE；结果/摘录。
- 交互：开箱、取走/留下、PROCEED 回地图。

## 9. 尚未做

- 角色选择
- 设置/暂停/确认弹窗
- 游戏结束/胜利结算
- 百科/卡牌图鉴/遗物图鉴/统计/历史
- 牌组查看
- 卡牌详情/升级预览
- 遗物/药水独立页
- 商店/奖励/事件的完整长文本/滚动适配

这些界面没有浏览器原型；实现时按 H1 的页头/面板/列表组件扩展，不要凭空另起风格。

## 10. 跨屏一致性

- 官方名优先；SECT/TERMINAL 只做辅助标签。
- 卡牌比例固定：手牌 0.70×、商店 0.90×、奖励 1.00×。
- 卡图 250×190 比例不变；原画锁定。
- 红=当前/操作/危险；蓝=战斗信息；金=奖励；绿=生命。
- 16:9 与 16:10 都验收；不裁、不重叠、不拉伸。
- 动效一次性、短、硬；持续动画只在背景/火焰。
