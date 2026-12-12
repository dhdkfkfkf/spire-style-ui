# 创意工坊简介草稿（v1）

> 用途：替换 Steam 创意工坊页面「AI娘主界面换皮」（PublishedFileID 3853412712）的简介。
> 当前版本：0.3.0。本文分四部分：标题、正文（BBCode 可直接粘贴）、配图清单、待你核对的点。

---

## 一、标题

- 现状：`AI娘主界面换皮`
- 建议：`AI娘主界面换皮｜尖塔档案 SPIRE//ARCHIVE`

（保留原标题关键词便于搜索，后半句做风格识别。）

---

## 二、正文（BBCode，复制这一块）

```bbcode
[h1]尖塔档案 SPIRE // ARCHIVE[/h1]
[b]把《杀戮尖塔》的主界面，改成一座只属于你的 AI 档案终端。[/b]

冷色金属、红色分级印章、扫描线与编号档案。七位 AI 娘以「SUBJECT 01–07」的身份列档，
想换谁，在主界面底部点一下。

[img]{{截图1_ChatGPT主界面}}[/img]

[h1]主界面上有什么[/h1]
[list]
[*][b]档案终端主界面[/b]：标题、菜单、顶栏底栏全部重绘，替换原版天空、云层、火焰与 Logo；
    菜单保留「继续攀登 / 新的轮回 / 每日挑战 / 图鉴 / 设置 / 退出」。
[*][b]七位 AI 娘[/b]：ChatGPT、Claude、DeepSeek、Gemini、GLM、Kimi、Qwen，
    每位一套立绘、影子与 Q 版挂件。
[*][b]SUBJECT 01–07 一键切换[/b]：主界面底栏点数字即换人，立即生效，不用重启。
[*][b]Q 助手[/b]：主界面下方的小 Q 娘，几秒换一句台词气泡（哇酷哇酷 / 菲比啰比 / 欧鲸鲸）。
[*][b]启动页与弹窗[/b]：启动画面、放弃本局的确认弹窗、档案铭牌统一成 H1 风格。
[*][b]局内不动[/b]：牌局、卡牌、遗物、怪物保持原版；只换主界面这一层，不碰玩法与平衡。
[/list]

[img]{{截图2_DeepSeek主界面}}[/img]

[h1]怎么装[/h1]
需要：杀戮尖塔 12-18-2022、ModTheSpire 3.30.0+、BaseMod、StSLib。
[list]
[*]订阅本模组。
[*]在 ModTheSpire 里勾选「AI娘主界面换皮」，确认 BaseMod、StSLib 也勾上。
[*]进游戏，主界面即生效。底栏 SUBJECT 01–07 切换角色。
[/list]

[img]{{截图3_Kimi主界面}}[/img]

[h1]兼容[/h1]
[list]
[*]与花园、求解器、字修等常用模组共存。
[*]同时装了会接管局内界面的模组时，本模组会自动回退到原版渲染，避免互相抢界面。
[*]只替换主界面贴图与界面层，不改数值、卡牌与玩法逻辑。
[/list]

[h1]常见问题[/h1]
[b]进游戏没变化？[/b]
确认 ModTheSpire 已勾选本模组，且没有同时启用旧版 arkui.jar（两个一起开会抢贴图）。

[b]想换回原版？[/b]
在 ModTheSpire 里取消勾选即可，不会改动游戏本体文件。

[b]能只换角色、不换整套界面吗？[/b]
目前是整套主界面一起生效，暂不支持单独关闭某一屏。

[h1]更新[/h1]
[v0.3.0] 主界面重做为 H1 档案终端；七位 AI 娘上线；启动页与确认弹窗统一风格；修正编码问题。

[hr][/hr]
立绘与界面素材为原创 / 生成素材，不使用《明日方舟》等商业作品的原始美术。
参考了《杀戮尖塔 2》界面模组的设计思路，未使用其任何素材或代码。
```

---

## 三、配图清单（按正文出现顺序）

| 顺序 | 文件 | 尺寸 | 建议图注 |
|---|---|---|---|
| 工坊封面 | `docs/workshop/shots/lineup.jpg` | 1920×1080 | 七位 AI 娘档案阵容（沿用现封面） |
| 截图 1 | `docs/workshop/shots/shot-1-chatgpt.png` | 1920×1080 | ChatGPT · SUBJECT 01 |
| 截图 2 | `docs/workshop/shots/shot-2-deepseek.png` | 1920×1080 | DeepSeek · SUBJECT 03 |
| 截图 3 | `docs/workshop/shots/shot-3-kimi.png` | 1920×1080 | Kimi · SUBJECT 06 |

> 说明：`shots/` 里是从 `docs/proposal/assets/hero-canon-0/2/5.png` 复制并抹掉顶部
> 「← 六案对比」站内导航链接的版本（游戏里不会出现该链接），原图未改动。

上传建议：

1. 三张截图按上表顺序传到工坊「图片」区，16:9 正好符合工坊比例。
2. Steam 正文里内嵌图片需要可公开访问的 URL。要么用图床（Imgur / Steam 社区截图），
   要么干脆不放 `[img]`，只靠图片区按顺序展示；正文的图注文字已经写好对应关系。
3. 如果走图床，把 `{{截图N_xxx}}` 替换成直链即可。

---

## 四、待你核对的点（我不确定，所以没写死）

1. **兼容名单**：正文写了「花园、求解器、字修」。代码里实际只检测 `spire-pilot.jar` 和
   `inruncompendium.jar` 触发自动回退。如果花园/字修不是这两个 jar，这句需要你确认或改写。
2. **版本与更新日志**：正文按 0.3.0 写了一条更新。如果 0.3.0 之后还有改动，补一行。
3. **Q 台词**：代码里是「哇酷哇酷 / 菲比啰比 / 欧鲸鲸」三个轮换。旧简介写成了「菲比啾比」，
   我按代码改成「菲比啰比」，若你本意是「啾比」告诉我改回。
4. ~~英文段~~：已补，见第六节（工坊可贴在正文末尾），GitHub 版见同目录 `GITHUB-README-EN.md`。

---

## 五、附：纯文本版（不方便用 BBCode 时的备份）

尖塔档案 SPIRE // ARCHIVE
把《杀戮尖塔》的主界面，改成一座只属于你的 AI 档案终端。

冷色金属、红色分级印章、扫描线与编号档案。七位 AI 娘以「SUBJECT 01–07」的身份列档，想换谁，在主界面底部点一下。

主界面上有什么

· 档案终端主界面：标题、菜单、顶栏底栏全部重绘，替换原版天空、云层、火焰与 Logo；菜单保留「继续攀登 / 新的轮回 / 每日挑战 / 图鉴 / 设置 / 退出」。
· 七位 AI 娘：ChatGPT、Claude、DeepSeek、Gemini、GLM、Kimi、Qwen，每位一套立绘、影子与 Q 版挂件。
· SUBJECT 01–07 一键切换：主界面底栏点数字即换人，立即生效，不用重启。
· Q 助手：主界面下方的小 Q 娘，几秒换一句台词气泡（哇酷哇酷 / 菲比啰比 / 欧鲸鲸）。
· 启动页与弹窗：启动画面、放弃本局的确认弹窗、档案铭牌统一成 H1 风格。
· 局内不动：牌局、卡牌、遗物、怪物保持原版；只换主界面这一层，不碰玩法与平衡。

怎么装

需要：杀戮尖塔 12-18-2022、ModTheSpire 3.30.0+、BaseMod、StSLib。
1. 订阅本模组。
2. 在 ModTheSpire 里勾选「AI娘主界面换皮」，确认 BaseMod、StSLib 也勾上。
3. 进游戏，主界面即生效。底栏 SUBJECT 01–07 切换角色。

兼容

· 与花园、求解器、字修等常用模组共存。
· 同时装了会接管局内界面的模组时，本模组会自动回退到原版渲染，避免互相抢界面。
· 只替换主界面贴图与界面层，不改数值、卡牌与玩法逻辑。

常见问题

进游戏没变化？ 确认 ModTheSpire 已勾选本模组，且没有同时启用旧版 arkui.jar。
想换回原版？ 在 ModTheSpire 里取消勾选即可，不会改动游戏本体文件。
能只换角色、不换整套界面吗？ 目前是整套主界面一起生效。

更新

v0.3.0 主界面重做为 H1 档案终端；七位 AI 娘上线；启动页与确认弹窗统一风格；修正编码问题。

立绘与界面素材为原创 / 生成素材，不使用《明日方舟》等商业作品的原始美术。

---

## 六、英文版正文（BBCode，接在中文后面）

```bbcode
[hr][/hr]
[h1]SPIRE // ARCHIVE — AI Girl Main Menu Reskin[/h1]
[b]Turn Slay the Spire's main menu into your own AI archive terminal.[/b]

Cold steel, red classification stamps, scan lines and numbered dossiers.
Seven AI girls are filed as SUBJECT 01–07 — pick one on the bottom rail of the main menu.

[h1]What you get[/h1]
[list]
[*][b]Archive-terminal main menu[/b] — title, menu and both rails fully redrawn, replacing the vanilla
    sky, clouds, flames and logo. The six vanilla entries stay where they were:
    Continue / New Run / Daily Climb / Archive / Settings / Exit.
[*][b]Seven AI girls[/b] — ChatGPT, Claude, DeepSeek, Gemini, GLM, Kimi and Qwen;
    each with a full-body figure, shadow and chibi companion.
[*][b]SUBJECT 01–07 switching[/b] — click a number on the bottom rail; applies instantly, no restart.
[*][b]Q assistant[/b] — a tiny chibi near the bottom that cycles through short voice lines.
[*][b]Boot screen and dialogs[/b] — the title screen, the abandon-run confirmation and the name plate
    share the same H1 look.
[*][b]Vanilla in-run[/b] — cards, relics, enemies and combat stay untouched. Only the main-menu layer changes.
[/list]

[h1]Install[/h1]
Requires Slay the Spire 12-18-2022, ModTheSpire 3.30.0+, BaseMod and StSLib.
[list]
[*]Subscribe to this mod.
[*]Enable "AI娘主界面换皮" in ModTheSpire (keep BaseMod and StSLib enabled too).
[*]Launch the game. Switch characters with SUBJECT 01–07 on the bottom rail.
[/list]

[h1]Compatibility[/h1]
[list]
[*]Coexists with common UI mods (Garden, Solver, font-fix, etc.).
[*]If another mod takes over in-run screens, this mod falls back to vanilla rendering
    so the two don't fight over the same interface.
[*]Main-menu textures and UI chrome only — no balance, card or gameplay changes.
[/list]

[h1]FAQ[/h1]
[b]Nothing changed?[/b]
Make sure the mod is enabled in ModTheSpire and the old arkui.jar isn't loaded alongside it.

[b]Back to vanilla?[/b]
Uncheck the mod in ModTheSpire. Game files are never modified.

[b]Can I change only the character?[/b]
For now the whole main menu switches together.

[h1]Changelog[/h1]
[v0.3.0] Main menu rebuilt as the H1 archive terminal; seven AI girls; unified boot screen
and confirmation dialog; encoding fixes.

[hr][/hr]
Artwork and UI assets are original / generated; no assets from Arknights or other commercial works.
Inspired by Slay the Spire 2 UI mods; no assets or code from them are used.
```

> 说明：英文段直接追加在中文正文后面即可。若嫌太长，可以只保留
> `[hr]` 后的标题段 + What you get + Install 三块。
