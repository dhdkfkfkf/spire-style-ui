package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.screens.charSelect.CharacterOption;
import com.megacrit.cardcrawl.screens.charSelect.CharacterSelectScreen;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;
import spirestyle.config.ModSupport;
import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.ui.UiLayout;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuFonts;
import spirestyle.ui.mainmenu.UiIcons;

import java.lang.reflect.Field;
import java.util.ArrayList;

/**
 * Character select takeover: vanilla render suppressed, everything redrawn.
 * All hitboxes (options, confirm, cancel, ascension arrows, seed) stay vanilla,
 * so selection and progression keep working through the original update loop.
 */
public final class CharSelectPage extends UiPage {
    private static final float PAD = 40f;
    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color INK = new Color(0.05f, 0.06f, 0.09f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color MUTED = new Color(0.73f, 0.78f, 0.83f, 1f);
    private static final Color LINE = new Color(0.63f, 0.75f, 0.84f, 0.22f);
    private static final Color PANEL = new Color(0.03f, 0.045f, 0.065f, 0.9f);
    private static final Color SCRATCH = new Color();

    private static Field portraitField;
    private static Field ascHbField;
    private static Field ascLeftHbField;
    private static Field ascRightHbField;
    private static Field seedHbField;
    private static boolean reflected;

    public CharSelectPage() {
        z = 5;
    }

    private static CharacterSelectScreen screen() {
        return CardCrawlGame.mainMenuScreen != null ? CardCrawlGame.mainMenuScreen.charSelectScreen : null;
    }

    public static boolean isActive() {
        if (!new java.io.File("spire-style-takeover.flag").isFile()) {
            return false;
        }
        if (!StyleConfig.enabled() || !StyleConfig.moduleEnabled(StyleModules.CHAR_SELECT)) {
            return false;
        }
        if (CardCrawlGame.mode != CardCrawlGame.GameMode.CHAR_SELECT) {
            return false;
        }
        MainMenuScreen mm = CardCrawlGame.mainMenuScreen;
        return mm != null && mm.screen == MainMenuScreen.CurScreen.CHAR_SELECT && screen() != null;
    }

    @Override
    public void render(SpriteBatch sb) {
        CharacterSelectScreen s = screen();
        if (s == null) {
            return;
        }
        drawBackdrop(sb);
        drawHeader(sb);
        drawPortrait(sb, s);
        drawOptions(sb, s);
        drawControls(sb, s);
        UiRenderer.reset(sb);
    }

    private void drawBackdrop(SpriteBatch sb) {
        UiRenderer.worldRect(sb, 0f, 0f, com.megacrit.cardcrawl.core.Settings.WIDTH,
                com.megacrit.cardcrawl.core.Settings.HEIGHT, c(new Color(0.015f, 0.02f, 0.03f, 0.95f)));
        for (int x = 0; x < 1920; x += 60) {
            UiRenderer.rect(sb, x, 0f, 1f, 1080f, c(new Color(0.10f, 0.14f, 0.20f, 0.4f)));
        }
    }

    private void drawHeader(SpriteBatch sb) {
        UiRenderer.image(sb, UiIcons.get("glyph_fight"), PAD, 38f, 52f, 52f, 0.95f);
        UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // CHARACTER SELECT", PAD + 66f, 22f, 14f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "01", PAD + 66f, 40f, 64f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "\u89d2\u8272\u9009\u62e9", PAD + 166f, 46f, 46f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), "CHARACTER SELECT", PAD + 170f, 100f, 18f, c(DIM));
        UiRenderer.rect(sb, PAD, 136f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.rect(sb, PAD, 134f, 360f, 3f, c(RED));
    }

    private void drawPortrait(SpriteBatch sb, CharacterSelectScreen s) {
        Texture bg = s.bgCharImg;
        if (bg != null) {
            UiRenderer.image(sb, bg, 1120f, 220f, 680f, 680f, 0.95f);
        }
        UiRenderer.rect(sb, 1100f, 200f, 720f, 720f, c(new Color(0.05f, 0.07f, 0.10f, 0.35f)));
        UiRenderer.rect(sb, 1100f, 200f, 4f, 720f, c(RED));
    }

    private void drawOptions(SpriteBatch sb, CharacterSelectScreen s) {
        ArrayList<CharacterOption> options = s.options;
        if (options == null) {
            return;
        }
        for (int i = 0; i < options.size(); i++) {
            CharacterOption option = options.get(i);
            if (option == null || option.hb == null) {
                continue;
            }
            float scale = UiLayout.scale();
            float dx = (option.hb.x - UiLayout.originX()) / scale;
            float dtop = 1080f - (option.hb.y + option.hb.height - UiLayout.originY()) / UiLayout.positionScaleY();
            float dw = Math.max(320f, option.hb.width / scale);
            float dh = Math.max(140f, option.hb.height / scale);
            boolean on = option.selected || option.hb.hovered;

            UiRenderer.rect(sb, dx, dtop, dw, dh, c(on ? new Color(0.12f, 0.09f, 0.05f, 0.9f)
                    : new Color(0.03f, 0.045f, 0.065f, 0.9f)));
            UiRenderer.rect(sb, dx, dtop, on ? 5f : 2f, dh, c(on ? RED : LINE));
            UiRenderer.rect(sb, dx, dtop, dw, on ? 2f : 1f, c(on ? RED : LINE));
            UiRenderer.rect(sb, dx, dtop + dh, dw, on ? 2f : 1f, c(on ? RED : LINE));

            Texture portrait = portrait(option);
            float ph = dh - 16f;
            float pw = ph * 0.62f;
            float px = dx + dw - pw - 8f;
            if (portrait != null) {
                UiRenderer.image(sb, portrait, px, dtop + 8f, pw, ph, option.locked ? 0.35f : 1f);
            }
            String name = option.c != null ? option.c.getLocalizedCharacterName() : "";
            UiRenderer.text(sb, MenuFonts.tiny(), "SUBJECT", dx + 18f, dtop + 18f, 11f, c(on ? RED : DIM));
            UiRenderer.text(sb, MenuFonts.title(), name, dx + 18f, dtop + dh * 0.34f, 40f,
                    c(option.locked ? DIM : (on ? PAPER : MUTED)));
            UiRenderer.text(sb, MenuFonts.tiny(),
                    option.locked ? "LOCKED // 未解锁" : (option.selected ? "SELECTED" : "READY"),
                    dx + 20f, dtop + dh - 28f, 11f, c(option.locked ? DIM : (on ? RED : DIM)));
        }
    }

    private void drawControls(SpriteBatch sb, CharacterSelectScreen s) {
        if (s.confirmButton != null && s.confirmButton.hb != null) {
            Hitbox hb = s.confirmButton.hb;
            float scale = UiLayout.scale();
            float dx = (hb.x - UiLayout.originX()) / scale;
            float dtop = 1080f - (hb.y + hb.height - UiLayout.originY()) / UiLayout.positionScaleY();
            float dw = Math.max(240f, hb.width / scale);
            float dh = Math.max(60f, hb.height / scale);
            boolean on = hb.hovered;
            UiRenderer.rect(sb, dx, dtop, dw, dh, c(on ? PAPER : RED));
            UiRenderer.text(sb, MenuFonts.body(), "\u5f00\u59cb", dx + 28f, dtop + 14f, 26f, c(on ? INK : PAPER));
        }
        if (s.cancelButton != null && s.cancelButton.hb != null) {
            Hitbox hb = s.cancelButton.hb;
            float scale = UiLayout.scale();
            float dx = (hb.x - UiLayout.originX()) / scale;
            float dtop = 1080f - (hb.y + hb.height - UiLayout.originY()) / UiLayout.positionScaleY();
            float dw = Math.max(180f, hb.width / scale);
            float dh = Math.max(56f, hb.height / scale);
            UiRenderer.rect(sb, dx, dtop, dw, dh, c(PANEL));
            UiRenderer.rect(sb, dx, dtop, 4f, dh, c(LINE));
            UiRenderer.text(sb, MenuFonts.small(), "\u8fd4\u56de", dx + 24f, dtop + 14f, 20f, c(MUTED));
        }
        Hitbox ascHb = hb(ascHbField, s);
        if (ascHb != null) {
            float scale = UiLayout.scale();
            float dx = (ascHb.x - UiLayout.originX()) / scale;
            float dtop = 1080f - (ascHb.y + ascHb.height - UiLayout.originY()) / UiLayout.positionScaleY();
            UiRenderer.text(sb, MenuFonts.small(),
                    "\u8fdb\u9636 " + (s.isAscensionMode ? String.valueOf(s.ascensionLevel) : "OFF"),
                    dx + 8f, dtop + 8f, 20f, c(s.isAscensionMode ? RED : DIM));
        }
        Hitbox left = hb(ascLeftHbField, s);
        if (left != null) {
            drawSmall(sb, left, "-");
        }
        Hitbox right = hb(ascRightHbField, s);
        if (right != null) {
            drawSmall(sb, right, "+");
        }
        Hitbox seed = hb(seedHbField, s);
        if (seed != null) {
            float scale = UiLayout.scale();
            float dx = (seed.x - UiLayout.originX()) / scale;
            float dtop = 1080f - (seed.y + seed.height - UiLayout.originY()) / UiLayout.positionScaleY();
            UiRenderer.text(sb, MenuFonts.tiny(), "SEED", dx + 6f, dtop + 10f, 12f, c(DIM));
            UiRenderer.rect(sb, dx, dtop + 28f, 260f, 1f, c(LINE));
        }
    }

    private void drawSmall(SpriteBatch sb, Hitbox hb, String text) {
        float scale = UiLayout.scale();
        float dx = (hb.x - UiLayout.originX()) / scale;
        float dtop = 1080f - (hb.y + hb.height - UiLayout.originY()) / UiLayout.positionScaleY();
        float dw = Math.max(40f, hb.width / scale);
        float dh = Math.max(36f, hb.height / scale);
        UiRenderer.rect(sb, dx, dtop, dw, dh, c(hb.hovered ? PAPER : PANEL));
        UiRenderer.text(sb, MenuFonts.body(), text, dx + dw * 0.35f, dtop + 4f, 22f, c(hb.hovered ? INK : PAPER));
    }

    private static Hitbox hb(Field field, CharacterSelectScreen s) {
        resolve();
        if (field != null) {
            try {
                Object value = field.get(s);
                if (value instanceof Hitbox) {
                    return (Hitbox) value;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Texture portrait(CharacterOption option) {
        resolve();
        if (portraitField != null) {
            try {
                Object value = portraitField.get(option);
                if (value instanceof Texture) {
                    return (Texture) value;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static synchronized void resolve() {
        if (reflected) {
            return;
        }
        reflected = true;
        portraitField = field(CharacterOption.class, "portraitImg");
        ascHbField = field(CharacterSelectScreen.class, "ascensionModeHb");
        ascLeftHbField = field(CharacterSelectScreen.class, "ascLeftHb");
        ascRightHbField = field(CharacterSelectScreen.class, "ascRightHb");
        seedHbField = field(CharacterSelectScreen.class, "seedHb");
    }

    private static Field field(Class<?> type, String name) {
        try {
            Field f = type.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Color c(Color base) {
        return c(base, 1f);
    }

    private static Color c(Color base, float alpha) {
        SCRATCH.set(base.r, base.g, base.b, base.a * alpha);
        return SCRATCH;
    }
}
