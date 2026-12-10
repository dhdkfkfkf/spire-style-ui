# 参考与来源

## 目标模组

- 名称：**ArkUI 明日方舟风格全界面换皮**（Slay the Spire 2）
- 作者：Boninall
- Steam 工坊：PublishedFileID `3835187613`，约 15.8 MB
- 作者主页：https://boninall.com/
- 作者 GitHub：https://github.com/Quorafind （未发现公开的 ArkUI 源码仓库）

## 获取结果

用户从国内站/文件传输拿到并提供的完整包（已复制到 `reference/arkui-mod/`，gitignored）：

| 文件 | 大小 | SHA-256 |
| --- | --- | --- |
| `ArkUI.dll` | 1,078,784 | `9729f8fe…6a15cf` |
| `ArkUI.json` | 773 | `dc352341…110b5afb` |
| `ArkUI.pck` | 15,504,720 | `ddd0e4a8…b72ba2db` |

- 包内：PCK v3（Godot 4.5.1），67 个文件，56 PNG + 4 WebP + 7 TTF，无脚本。
- 逻辑在 `ArkUI.dll`，已用 ILSpy 8.2 反编译到 `reference/arkui-decompiled/`（gitignored，仅供研究）。
- 拆解结论见 `ARKUI-ASSETS.md` 与 `ARKUI-MECHANICS.md`。

## 其他途径与状态

| 途径 | 状态 | 备注 |
| --- | --- | --- |
| Steam 创意工坊 | 需拥有 StS2 | 未购买，客户端会做所有权校验 |
| SteamCMD 匿名 | 不可用 | 同上 |
| Skymods `catalogue.smods.ru` | 被人机验证挡住 | 未继续 |
| 尖塔补给站 `workshop.apricityx.top` | 需油猴/扩展 | 用户已通过其他方式拿到包 |
| 作者 GitHub | 无公开仓库 | 可考虑联系作者索取研究用文件 |

## 本地环境

- StS1：`D:/Steam/steamapps/common/SlayTheSpire`（另有 `E:/SteamLibrary/...`）
- ModTheSpire：`workshop/content/646570/1605060445/ModTheSpire.jar`
- BaseMod：`workshop/content/646570/1605833019/BaseMod.jar`
- StSLib：`workshop/content/646570/1609158507/StSLib.jar`
- JDK 8：`C:/Users/10797/.jdks/jdk8u512-b09`

## 已有同类工程（本机）

- `C:/Users/10797/ZCodeWorkspace/spire-garden` — PvZ 风花园 Mod，外置主题包 + 构建脚本的参考实现。
- `C:/Users/10797/ZCodeWorkspace/spire-zixiu` — 汉字拆合角色 Mod，UI 绘制参考。

## 版权

- Arknights / 明日方舟素材版权归 Hypergryph。
- ArkUI 模组版权归 Boninall。
- 本工程只复刻“实现方式与视觉语言”，仓库内不包含上述原始资源。
- 若之后拿到 ArkUI 包，只放在 `reference/`（已 gitignore）用于研究，不再分发。
