# spire-style — 工作区约定

《杀戮尖塔 1》全界面换皮 Mod，H1 档案终端风格。Java 8 + ModTheSpire。
modid 是 `spirestyle`，产物 `spire-style.jar`，日志 `spire-style.log`。

## 构建

```bash
./scripts/build.sh
# 或
powershell -NoProfile -File scripts/build.ps1
```

- 先构建，再看 `mod/spire-style.jar`。
- 编译错误只摘 `错误:` / `error:` 行和首个堆栈，不整段贴。
- JDK / 游戏 / 创意工坊路径在脚本顶部，可用环境变量覆盖。

## 关键事实

- 游戏版本 12-18-2022，Java 8。
- 所有 UI 贴图最终都走 `ImageMaster.loadImage(String)` / `loadImage(String, boolean)`；
  接管这两个方法即可做全量路径镜像，不需要逐个改 446 个静态字段。
- 游戏内路径是相对 `desktop-1.0.jar` 根目录的，例如 `images/ui/topPanel/bar.png`。
- `Texture` 用 `new Texture(Gdx.files.absolute(...))` 从外部主题包加载；
  不要用 `Gdx.files.internal` 去读游戏目录外的文件。
- 主题默认**内置进 jar**（`EMBED_THEME=1`），运行时解压到 `spire-style-theme-embedded/`；
  游戏根目录有 `spire-style-theme/` 时优先用它。`EMBED_THEME=0` 构建纯外置版。
- `SpireConfig("spirestyle", "spire-style-settings")` 存在 `AppData/Local/ModTheSpire/spirestyle/`。

## 测试

- 覆盖率自检：游戏根目录放 `spire-style-selftest.flag`，启动后看日志 `[spire-style] coverage`。
  会写 `spire-style-theme/coverage.txt`，列出 462 个已知路径里哪些还没覆盖。
- 占位主题：`python tools/make_placeholder_theme.py` 重新生成 `spire-style-theme/`。
- 没有自动跑游戏的测试；换皮的实际观感、布局、动画仍需进游戏看。

## 不要做

- 不要把 Arknights 原始素材、ArkUI 原包或第三方主题提交进仓库。
- 不要用 `ImageMaster.loadImage` 的返回值做全局缓存键；每个调用点都可能是独立 `Texture`，
  主题层自己按路径缓存一次即可。
- 不要在 `render()` 里现场 `new Texture` / 读文件；贴图在初始化阶段加载并缓存。
- 不要改游戏原图尺寸去“适配”；主题图必须和原图同尺寸或同锚点，否则布局会错。
- 不要通过替换 `desktop-1.0.jar` 做换皮；必须走 ModTheSpire 补丁，保证可卸载。
