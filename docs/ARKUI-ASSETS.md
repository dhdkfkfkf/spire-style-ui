# ArkUI 资源拆解

包：`ArkUI.pck`（Godot 4.5.1，PCK v3），67 个文件，14.8 MiB 解包后约 14.8 MiB；
图片 60 个共 4.11 MiB，其余是 7 个字体。**没有任何脚本或场景**——逻辑全在 `ArkUI.dll`。
哈希见 `REFERENCES.md`。

## 目录

```
ArkUI/
├─ art/          56 个 PNG + 4 个 WebP
├─ cursors/              默认（SURVEY）指针
├─ cursors_blackflow/    DARKWOOD 指针
├─ cursors_rhine/        AMBER 指针
└─ fonts/        7 个 TTF
```

## 素材技法：通道遮罩，不是成品图

图片都不是最终颜色，而是给运行时调色用的图层：

| 颜色 | 含义 |
| --- | --- |
| 纯蓝背景 | 键出色（透明） |
| 品红 `#ff00ff` 系 | 角色/物体剪影层 |
| 绿 / 红 / 黄线 | 线稿、叶脉、结构线、高光 |

`Anc*_mask` 是 1280×600 的先古之民剪影；`flora_*` 是 512/1024 的植物线稿；
`glyph_*` 是 256×256 的发光图标遮罩；`hand_*` 是 1024 级的手部/纸张素材。
运行时按主题色板重新着色，所以三套主题共用同一批线稿。

## 清单

### 先古之民剪影（6）

`anc_darv_mask` `anc_nonupeipe_mask` `anc_orobas_mask` `anc_pael_mask`
`anc_tanx_mask` `anc_vakuu_mask` — 1280×600 RGB。

### 植物 / 树海（14）

`flora_bloom` `flora_bramble` `flora_broadleaf` `flora_corner` `flora_fern`
`flora_ginkgo` `flora_hero` `flora_moth` `flora_mushroom` `flora_reclaim`
`flora_seedling` `flora_sprig` `flora_tendril` `flora_umbel` — 512 或 1024。

DARKWOOD 主题的整套装饰线稿；`flora_reclaim` 用于失败回收，`flora_bloom` 用于通关开花。

### 手 / 纸（7）

`hand_reach` `hand_side` `hand_point` `hand_card_hand` `hand_card_card`
`hand_page` `hands_meet` — 362–1216 宽，RGBA。

SURVEY 主菜单的“伸出的白色手、翻页、双手相接”素材。

### 地图幕背景（4，WebP）

`map_glory` `map_hive` `map_overgrowth` `map_underdocks` — 1216×832。

### 测绘道具（7）

`survey_compass` `survey_contour` `survey_feather` `survey_net`
`survey_ridge` `survey_spire` `survey_theodolite` — 512/1024。

罗盘、等高线、羽毛、网、山脊、尖塔、经纬仪；SURVEY 的地图与菜单装饰。

### 地图/牌堆图标（12）

`glyph_deck` `glyph_discard` `glyph_draw` `glyph_elite` `glyph_exhaust`
`glyph_fight` `glyph_map` `glyph_rest` `glyph_settings` `glyph_shop`
`glyph_treasure` `glyph_unknown` — 256×256 发光遮罩。

### 鼠标指针（3 套 × 3 状态）

`cursors/`（SURVEY，白箭头）、`cursors_blackflow/`（DARKWOOD，叶/白箭头）、
`cursors_rhine/`（AMBER，橙箭头）各含 `default / inspect / pressed`，48×48 RGBA。

### 字体（7）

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

## 对 StS1 的启示

- StS1 的贴图是成品图，不能直接套“通道遮罩”流程；但可以自己出**单色线稿 + 运行时着色**，
  用一份素材覆盖三套主题。
- 线稿资源控制在 512–1280，文件很小；StS1 主题包应沿用同样的尺寸档位。
- 指针、图标、幕背景是三类独立资产，StS1 也要分三套。
- 字体按“标题衬线 + 正文无衬线 + 数字窄体 + 中文子集”分组，不要全用同一款。
