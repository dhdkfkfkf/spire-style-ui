# spire-style — AI Girl Main Menu Reskin for Slay the Spire

Turn the *Slay the Spire* main menu into your own AI archive terminal: cold steel, red
classification stamps, scan lines and numbered dossiers. Seven AI girls are filed as
SUBJECT 01–07 — pick one on the bottom rail of the main menu.

Also published on Steam Workshop as **AI娘主界面换皮** (PublishedFileID `3853412712`).

![ChatGPT main menu](shots/shot-1-chatgpt.png)

## What you get

- **Archive-terminal main menu** — title, menu and both rails fully redrawn, replacing the
  vanilla sky, clouds, flames and logo. The six vanilla entries stay where they were:
  Continue / New Run / Daily Climb / Archive / Settings / Exit.
- **Seven AI girls** — ChatGPT, Claude, DeepSeek, Gemini, GLM, Kimi and Qwen; each with a
  full-body figure, shadow and chibi companion.
- **SUBJECT 01–07 switching** — click a number on the bottom rail; applies instantly,
  no restart.
- **Q assistant** — a tiny chibi near the bottom that cycles through short voice lines.
- **Boot screen and dialogs** — the title screen, the abandon-run confirmation and the
  name plate share the same H1 look.
- **Vanilla in-run** — cards, relics, enemies and combat stay untouched. Only the
  main-menu layer changes.

![DeepSeek main menu](shots/shot-2-deepseek.png)

![Kimi main menu](shots/shot-3-kimi.png)

![All seven girls](shots/lineup.jpg)

## Requirements

- Slay the Spire `12-18-2022`
- ModTheSpire `3.30.0+`
- BaseMod
- StSLib

## Install

**Steam Workshop (recommended)**

1. Subscribe to the mod.
2. In ModTheSpire, enable **AI娘主界面换皮** (keep BaseMod and StSLib enabled too).
3. Launch the game and switch characters with SUBJECT 01–07 on the bottom rail.

**Manual**

1. Put `spire-style.jar` into the game's `mods/` folder.
2. Enable it in ModTheSpire.
3. Remove any old `arkui.jar` — loading both makes them fight over the same textures.

## Compatibility

- Coexists with common UI mods (Garden, Solver, font-fix, etc.).
- If another mod takes over in-run screens, this mod falls back to vanilla rendering so
  the two don't fight over the same interface.
- Main-menu textures and UI chrome only — no balance, card or gameplay changes.

## FAQ

**Nothing changed.** Make sure the mod is enabled in ModTheSpire and `arkui.jar` isn't
loaded alongside it.

**Back to vanilla.** Uncheck the mod in ModTheSpire. Game files are never modified.

**Can I change only the character?** For now the whole main menu switches together.

## Build

Requires JDK 8, the game itself and the Workshop dependencies (BaseMod, StSLib).

```bash
./scripts/build.sh
# or
powershell -NoProfile -File scripts/build.ps1
```

Output: `mod/spire-style.jar`. Default JDK / game / workshop paths live at the top of the
build scripts and can be overridden with environment variables.

## Project layout

```
src/                  Java sources + embedded theme resources
spire-style-theme/    external theme pack (optional, overrides the embedded one)
docs/design/          design docs (H1 visual system, per-screen specs, decisions)
docs/proposal/        browser-based visual proposal (H1 archive terminal)
docs/workshop/        Workshop page copy and screenshots
scripts/              build scripts
tools/                theme placeholder generator, asset tools
```

## Changelog

- **v0.3.0** — main menu rebuilt as the H1 archive terminal; seven AI girls; unified boot
  screen and confirmation dialog; encoding fixes.

## Credits

- Artwork and UI assets are original / generated; no assets from *Arknights* or other
  commercial works are included.
- Inspired by *Slay the Spire 2* UI mods for structure and visual language; no assets or
  code from them are used.
- Mod by dhdkfkfkf.
