package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;
import com.megacrit.cardcrawl.screens.mainMenu.MenuButton;
import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.ui.UiLayout;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuAssets;
import spirestyle.ui.mainmenu.MenuFonts;
import spirestyle.ui.mainmenu.MenuNamePlate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Full main-menu takeover, transcribed from docs/proposal/hero.html:
 * rails at 63/57, title block at (84,117), dossier rows at (84,480),
 * figure on the right, Q assistant at (975, bottom 54), picker at (84, bottom 66).
 */
public final class MainMenuPage extends UiPage {
    private static final float TITLE_X = 84f;
    private static final float KICKER_TOP = 117f;
    private static final float H1_TOP = 160f;
    private static final float LATIN_TOP = 306f;
    private static final float TAGLINE_TOP = 420f;
    private static final float META_TOP = 452f;

    private static final float ROW_X = 84f;
    private static final float ROW_Y0 = 480f;
    private static final float ROW_W = 840f;
    private static final float ROW_H_MAX = 70f;
    private static final float ROW_GAP = 9f;

    private static final float FIGURE_X = 1318f;
    private static final float FIGURE_TOP = 81f;
    private static final float FIGURE_W = 551f;
    private static final float FIGURE_H = 1020f;
    private static final float GLOW_X = 1260f;
    private static final float GLOW_TOP = 300f;
    private static final float GLOW_SIZE = 600f;
    private static final float Q_X = 975f;
    private static final float Q_TOP = 802f;
    private static final float Q_W = 180f;
    private static final float Q_H = 224f;

    private static final float RAIL_TOP_H = 63f;
    private static final float RAIL_BOT_H = 57f;
    private static final float RAIL_PAD = 42f;
    private static final float SUB_X = 84f;
    private static final float SUB_TOP = 982f;
    private static final float SUB_W = 36f;
    private static final float SUB_H = 30f;
    private static final float SUB_GAP = 7f;
    private static final float LABEL_W = 72f;

    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color INK = new Color(0.05f, 0.06f, 0.09f, 1f);
    private static final Color MUTED = new Color(0.73f, 0.78f, 0.83f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color ROW_BG = new Color(0.024f, 0.039f, 0.063f, 0.52f);
    private static final Color ROW_HOVER = new Color(0.07f, 0.11f, 0.16f, 0.78f);
    private static final Color HAIR = new Color(0.67f, 0.76f, 0.86f, 0.18f);
    private static final Color EN_DARK = new Color(0.42f, 0.42f, 0.40f, 1f);
    private static final Color SIDE = new Color(0.44f, 0.50f, 0.57f, 1f);
    private static final Color SCRATCH = new Color();
    private static final String[] INDEX = index();

    private static Field labelField;
    private static boolean reflected;

    private final List<Row> rows = new ArrayList<Row>();
    private final List<Subj> subjButtons = new ArrayList<Subj>();
    private List<MenuButton> boundButtons;
    private int boundSize = -1;

    private float elapsed;
    private int selected;
    private float rowH = ROW_H_MAX;

    public MainMenuPage() {
        z = 0;
        for (int i = 0; i < MenuAssets.SUBJECTS.length; i++) {
            subjButtons.add(new Subj(i));
        }
    }

    public static boolean isMenuShell() {
        if (!StyleConfig.enabled() || !StyleConfig.moduleEnabled(StyleModules.MENUS)) {
            return false;
        }
        return CardCrawlGame.mode == CardCrawlGame.GameMode.CHAR_SELECT && CardCrawlGame.mainMenuScreen != null;
    }

    private static java.lang.reflect.Method gardenOpen;
    private static boolean gardenReflected;

    /** Other mods may own the main menu shell (garden draws inside MainMenuScreen). */
    private static boolean externalMenuOpen() {
        if (!gardenReflected) {
            gardenReflected = true;
            ClassLoader[] loaders = {
                    MainMenuPage.class.getClassLoader(),
                    Thread.currentThread().getContextClassLoader(),
                    ClassLoader.getSystemClassLoader()
            };
            String[] probes = {"garden.ui.PvzGardenScreen", "garden.ui.GardenUi"};
            for (String probe : probes) {
                for (ClassLoader loader : loaders) {
                    if (gardenOpen != null) {
                        break;
                    }
                    try {
                        Class<?> c = Class.forName(probe, true, loader);
                        gardenOpen = c.getMethod("isOpen");
                    } catch (Throwable ignored) {
                        gardenOpen = null;
                    }
                }
            }
        }
        if (gardenOpen != null) {
            try {
                Object v = gardenOpen.invoke(null);
                return v instanceof Boolean && (Boolean) v;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private static boolean popupOpen() {
        MainMenuScreen mm = CardCrawlGame.mainMenuScreen;
        return mm != null && mm.abandonPopup != null && mm.abandonPopup.shown;
    }

    /**
     * Backdrop follows the whole main-menu shell (sub-pages and popups included)
     * so no sub-screen ever flashes the vanilla sky/menu behind its content.
     */
    public static boolean isMenuBackdrop() {
        return isMenuShell() && !externalMenuOpen();
    }

    public static boolean isActiveScene() {
        if (!isMenuBackdrop()) {
            return false;
        }
        MainMenuScreen mm = CardCrawlGame.mainMenuScreen;
        return mm.screen == MainMenuScreen.CurScreen.MAIN_MENU && !mm.isSettingsUp && !popupOpen();
    }

    @Override
    public void onEnter() {
        elapsed = 0f;
    }

    @Override
    protected void onUpdate(float dt) {
        elapsed += dt;
        bindRows();
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).update();
        }
        for (int i = 0; i < subjButtons.size(); i++) {
            subjButtons.get(i).update();
        }
        if (!pointerInRows()) {
            selected = 0;
        }
    }

    private boolean pointerInRows() {
        if (rows.isEmpty()) {
            return false;
        }
        float s = spirestyle.ui.UiLayout.scale();
        float x = (com.megacrit.cardcrawl.helpers.input.InputHelper.mX - spirestyle.ui.UiLayout.originX()) / s;
        float y = 1080f - (com.megacrit.cardcrawl.helpers.input.InputHelper.mY - spirestyle.ui.UiLayout.originY())
                / spirestyle.ui.UiLayout.positionScaleY();
        float bottom = ROW_Y0 + rows.size() * (rowH + ROW_GAP);
        return x >= ROW_X - 10f && x <= ROW_X + ROW_W + 40f && y >= ROW_Y0 - 10f && y <= bottom;
    }

    private void bindRows() {
        MainMenuScreen mm = CardCrawlGame.mainMenuScreen;
        if (mm == null || mm.buttons == null) {
            rows.clear();
            boundButtons = null;
            boundSize = -1;
            return;
        }
        if (mm.buttons == boundButtons && mm.buttons.size() == boundSize) {
            return;
        }
        rows.clear();
        boundButtons = mm.buttons;
        boundSize = mm.buttons.size();
        List<MenuButton> ordered = new ArrayList<MenuButton>(mm.buttons);
        Collections.sort(ordered, new Comparator<MenuButton>() {
            @Override
            public int compare(MenuButton a, MenuButton b) {
                return Float.compare(b.hb.y, a.hb.y);
            }
        });
        int n = ordered.size();
        float available = 1080f - 57f - 16f - 96f - 18f - ROW_Y0; // bottom rail + subject picker
        rowH = Math.min(ROW_H_MAX, (available - (n - 1) * ROW_GAP) / Math.max(1, n));
        for (int i = 0; i < n; i++) {
            rows.add(new Row(ordered.get(i), i));
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        drawFigure(sb);
        drawTitle(sb);
        drawStamp(sb);
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).render(sb);
        }
        drawSideNote(sb);
        drawQ(sb);
        drawRails(sb);
        MenuNamePlate.render(CardCrawlGame.mainMenuScreen, sb);
        drawSubjectPicker(sb);
        drawBoot(sb);
        UiRenderer.reset(sb);
    }

    private void drawTitle(SpriteBatch sb) {
        UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // \u4e3b\u76ee\u5f55",
                TITLE_X, KICKER_TOP, 15f, c(RED));
        UiRenderer.rect(sb, TITLE_X, KICKER_TOP + 21f, 320f, 2f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "\u6740\u622e\u5c16\u5854",
                TITLE_X, H1_TOP, 176f, c(PAPER));
        Texture latin = MenuAssets.latin();
        if (latin != null) {
            UiRenderer.image(sb, latin, TITLE_X + 4f, LATIN_TOP, 758f, 100f, 1f);
        }
        UiRenderer.text(sb, MenuFonts.small(), "\u6bcf\u4e00\u6b21\u6500\u767b\uff0c\u90fd\u662f\u4e00\u6b21\u5f52\u6863\u3002",
                TITLE_X + 4f, TAGLINE_TOP, 19f, c(MUTED));
        UiRenderer.text(sb, MenuFonts.tiny(), "STATUS", TITLE_X + 4f, META_TOP, 14f, c(DIM));
        UiRenderer.text(sb, MenuFonts.tiny(), "AWAITING INPUT", TITLE_X + 90f, META_TOP, 14f, c(RED));
        UiRenderer.text(sb, MenuFonts.tiny(), "SEED", TITLE_X + 280f, META_TOP, 14f, c(DIM));
        UiRenderer.text(sb, MenuFonts.tiny(), "0x5P1R3", TITLE_X + 328f, META_TOP, 14f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.tiny(), "RUN", TITLE_X + 470f, META_TOP, 14f, c(DIM));
        UiRenderer.text(sb, MenuFonts.tiny(), "-", TITLE_X + 508f, META_TOP, 14f, c(PAPER));
    }

    private void drawStamp(SpriteBatch sb) {
        Texture stamp = MenuAssets.stamp();
        if (stamp != null) {
            UiRenderer.image(sb, stamp, 780f, 84f, 84f, 51f, 0.9f);
        }
    }

    private void drawFigure(SpriteBatch sb) {
        float k = 0.5f - 0.5f * (float) Math.cos(elapsed * 2.0 * Math.PI / 7.0);
        float dy = -12f * k;
        UiRenderer.imageBottom(sb, MenuAssets.glow(), GLOW_X, 270f, GLOW_SIZE, GLOW_SIZE, 0.85f);
        UiRenderer.imageBottom(sb, MenuAssets.ghost(), FIGURE_X - 18f, 8f + dy,
                FIGURE_W, FIGURE_H, 0.55f);
        UiRenderer.imageBottom(sb, MenuAssets.figure(), FIGURE_X, 20f + dy, FIGURE_W, FIGURE_H, 1f);
        vertical(sb, "SUBJECT 007 \u00b7 " + MenuAssets.subject().toUpperCase(),
                1908f, 820f, 13f, c(DIM), 18f);
    }

    private void drawSideNote(SpriteBatch sb) {
        vertical(sb, "ARCHIVE INDEX", 1888f, 225f, 12f, c(SIDE), 17f);
        vertical(sb, "007", 1888f, 330f, 26f, c(RED), 30f);
        vertical(sb, "THE SPIRE", 1888f, 400f, 12f, c(SIDE), 17f);
    }

    private void drawQ(SpriteBatch sb) {
        float k = 0.5f - 0.5f * (float) Math.cos(elapsed * 2.0 * Math.PI / 6.5);
        float dy = -12f * k;
        float bubbleBottom = 54f + 224f + 16f + dy;
        String[] lines = {"哇酷哇酷", "菲比啰比", "欧鲸鲸"};
        String line = lines[(int) (Math.abs(elapsed) / 3f) % lines.length];
        float bubbleW = 150f;
        UiRenderer.rectBottom(sb, Q_X - 12f, bubbleBottom, bubbleW, 34f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), line, Q_X + 10f,
                1080f - bubbleBottom - 30f, 18f, c(INK));
        UiRenderer.imageBottom(sb, MenuAssets.q(), Q_X, 54f + dy, Q_W, Q_H, 1f);
    }

    private void drawRails(SpriteBatch sb) {
        float w = com.megacrit.cardcrawl.core.Settings.WIDTH;
        float h = com.megacrit.cardcrawl.core.Settings.HEIGHT;
        float topH = RAIL_TOP_H * UiLayout.scale();
        float botH = RAIL_BOT_H * UiLayout.scale();
        float pad = RAIL_PAD * UiLayout.scale();
        UiRenderer.worldRect(sb, 0f, h - topH, w, topH, c(new Color(0.012f, 0.02f, 0.035f, 0.92f)));
        UiRenderer.worldRect(sb, 0f, h - topH - 1.5f, w, 1.5f, c(HAIR));
        UiRenderer.text(sb, MenuFonts.tiny(), "MEGACRIT", RAIL_PAD + 250f, 22f, 14f, c(MUTED));
        UiRenderer.text(sb, MenuFonts.tiny(), "//", RAIL_PAD + 324f, 22f, 14f, c(RED));
        UiRenderer.text(sb, MenuFonts.tiny(), "SPIRE ARCHIVE", RAIL_PAD + 344f, 22f, 14f, c(MUTED));
        for (int i = 0; i < 12; i++) {
            float bw = (i % 3 == 0) ? 3f : 1.5f;
            UiRenderer.rect(sb, RAIL_PAD + 500f + i * 6f, 24f, bw, 14f, c(new Color(0.85f, 0.88f, 0.91f, 0.7f)));
        }
        UiRenderer.text(sb, MenuFonts.tiny(), "TERMINAL 07", RAIL_PAD + 590f, 22f, 14f, c(DIM));
        UiRenderer.rect(sb, 1560f, 28f, 8f, 8f, c(RED));
        UiRenderer.text(sb, MenuFonts.tiny(), "ONLINE", 1576f, 22f, 14f, c(MUTED));
        UiRenderer.textRight(sb, MenuFonts.tiny(), "REV 0.4 / 2026.12.09", 1878f, 22f, 14f, c(DIM));

        UiRenderer.worldRect(sb, 0f, 0f, w, botH, c(new Color(0.012f, 0.02f, 0.035f, 0.92f)));
        UiRenderer.worldRect(sb, 0f, botH, w, 1.5f, c(HAIR));
        UiRenderer.text(sb, MenuFonts.tiny(), "\u2191\u2193 \u9009\u62e9", RAIL_PAD, 1042f, 13f, c(DIM));
        UiRenderer.text(sb, MenuFonts.tiny(), "ENTER \u786e\u8ba4", RAIL_PAD + 110f, 1042f, 13f, c(DIM));
        UiRenderer.text(sb, MenuFonts.tiny(), "ESC \u8fd4\u56de", RAIL_PAD + 230f, 1042f, 13f, c(DIM));
        UiRenderer.textRight(sb, MenuFonts.tiny(), "\u539f\u521b\u6982\u5ff5\u7a3f \u00b7 \u7d20\u6750\u7531\u751f\u6210/\u51e0\u4f55\u6784\u6210",
                1878f, 1042f, 13f, c(DIM));
    }

    private void drawSubjectPicker(SpriteBatch sb) {
        UiRenderer.text(sb, MenuFonts.tiny(), "SUBJECT", SUB_X, 1080f - 66f - 22f, 12f, c(DIM));
        for (int i = 0; i < subjButtons.size(); i++) {
            subjButtons.get(i).render(sb);
        }
    }

    private void drawBoot(SpriteBatch sb) {
        if (elapsed < 0.9f) {
            UiRenderer.worldRect(sb, 0f, 0f, com.megacrit.cardcrawl.core.Settings.WIDTH,
                    com.megacrit.cardcrawl.core.Settings.HEIGHT,
                    c(new Color(0.02f, 0.03f, 0.05f, 1f), 1f - elapsed / 0.9f));
        }
        if (elapsed > 1.0f && elapsed < 3.2f) {
            float t = (elapsed - 1.0f) / 2.2f;
            UiRenderer.worldRect(sb, 0f, (1f - t) * com.megacrit.cardcrawl.core.Settings.HEIGHT,
                    com.megacrit.cardcrawl.core.Settings.WIDTH, 1.5f, c(RED, 0.45f));
        }
    }

    // ------------------------------------------------------------------ helpers

    private static Color c(Color base) {
        return c(base, 1f);
    }

    private static Color c(Color base, float alpha) {
        SCRATCH.set(base.r, base.g, base.b, base.a * alpha);
        return SCRATCH;
    }

    private static void vertical(SpriteBatch sb, String text, float designX, float designTop,
                                 float px, Color color, float step) {
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == ' ') {
                continue;
            }
            UiRenderer.text(sb, MenuFonts.tiny(), String.valueOf(ch), designX, designTop + i * step, px, color);
        }
    }

    private static String[] index() {
        String[] out = new String[100];
        for (int i = 0; i < out.length; i++) {
            out[i] = String.format("%02d", i);
        }
        return out;
    }

    private static synchronized void resolve() {
        if (reflected) {
            return;
        }
        reflected = true;
        try {
            labelField = MenuButton.class.getDeclaredField("label");
            labelField.setAccessible(true);
        } catch (Throwable ignored) {
            labelField = null;
        }
    }

    private static String label(MenuButton button) {
        resolve();
        if (labelField != null) {
            try {
                Object value = labelField.get(button);
                if (value instanceof String) {
                    return (String) value;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            return MenuButton.TEXT[button.result.ordinal()];
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String english(MenuButton button) {
        switch (button.result) {
            case PLAY: return "NEW RUN";
            case RESUME_GAME: return "CONTINUE";
            case ABANDON_RUN: return "ABANDON";
            case INFO: return "ARCHIVE";
            case STAT: return "STATS";
            case SETTINGS: return "SETTINGS";
            case PATCH_NOTES: return "PATCH NOTES";
            case QUIT: return "EXIT";
            default: return "";
        }
    }

    private final class Row {
        private final MenuButton button;
        private final String zh;
        private final String en;
        private final float top;
        private final int slot;
        private final Hitbox hb = new Hitbox(0f, 0f, 1f, 1f);
        private float lastS = -1f;

        Row(MenuButton button, int slot) {
            this.button = button;
            this.zh = label(button);
            this.en = english(button);
            this.slot = slot;
            this.top = ROW_Y0 + slot * (rowH + ROW_GAP);
        }

        void update() {
            float s = UiLayout.scale();
            float x = UiLayout.x(ROW_X);
            float y = UiLayout.bottom(top, rowH);
            if (s != lastS) {
                hb.resize(UiLayout.w(ROW_W), UiLayout.w(rowH));
                hb.move(x + UiLayout.w(ROW_W) * 0.5f, y + UiLayout.w(rowH) * 0.5f);
                lastS = s;
            }
            hb.update();
            if (InputHelper.justClickedLeft && hb.hovered) {
                hb.clickStarted = true;
            }
            if (hb.hovered) {
                selected = slot;
            }
            if (hb.clicked) {
                hb.clicked = false;
                button.buttonEffect();
            }
        }

        void render(SpriteBatch sb) {
            boolean on = selected == slot;
            boolean hover = hb.hovered && !on;
            float shift = on ? 24f : (hover ? 6f : 0f);
            float bar = on ? 9f : 3f;
            float x = ROW_X + shift;

            if (on) {
                UiRenderer.rect(sb, x + 15f, top + 15f, ROW_W, rowH, c(new Color(0f, 0f, 0f, 0.55f)));
                UiRenderer.rect(sb, x, top, ROW_W, rowH, c(PAPER));
            } else {
                UiRenderer.rect(sb, x, top, ROW_W, rowH, c(hover ? ROW_HOVER : ROW_BG));
            }
            UiRenderer.rect(sb, x, top, bar, rowH, c(on || hover ? RED : HAIR));
            UiRenderer.text(sb, MenuFonts.small(), INDEX[Math.min(99, slot + 1)],
                    x + 24f, top + 22f, 15f, c(RED));
            UiRenderer.text(sb, MenuFonts.body(), zh,
                    x + 72f, top + 17f, 24f, c(on ? INK : new Color(0.79f, 0.83f, 0.87f, 1f)));
            if (en.length() > 0) {
                UiRenderer.textRight(sb, MenuFonts.tiny(), en,
                        x + ROW_W - 54f, top + 25f, 13f, c(on ? EN_DARK : DIM));
            }
            if (on || hover) {
                UiRenderer.text(sb, MenuFonts.body(), ">", x + ROW_W - 34f, top + 16f, 24f, c(RED));
            }
        }

    }

    private final class Subj {
        private final int index;
        private final Hitbox hb = new Hitbox(0f, 0f, 1f, 1f);
        private float lastS = -1f;

        Subj(int index) {
            this.index = index;
        }

        void update() {
            float s = UiLayout.scale();
            float x = UiLayout.x(SUB_X + LABEL_W + index * (SUB_W + SUB_GAP));
            float y = 66f * UiLayout.positionScaleY();
            if (s != lastS) {
                hb.resize(UiLayout.w(SUB_W), UiLayout.w(SUB_H));
                hb.move(x + UiLayout.w(SUB_W) * 0.5f, y + UiLayout.w(SUB_H) * 0.5f);
                lastS = s;
            }
            hb.update();
            if (InputHelper.justClickedLeft && hb.hovered) {
                hb.clickStarted = true;
            }
            if (hb.clicked) {
                hb.clicked = false;
                MenuAssets.switchSubject(MenuAssets.SUBJECTS[index]);
            }
        }

        void render(SpriteBatch sb) {
            float x = SUB_X + LABEL_W + index * (SUB_W + SUB_GAP);
            boolean on = MenuAssets.SUBJECTS[index].equals(MenuAssets.subject());
            boolean hover = hb.hovered;
            UiRenderer.rectBottom(sb, x, 66f, SUB_W, SUB_H, c(on ? RED : ROW_BG));
            UiRenderer.rectBottom(sb, x, 66f + SUB_H, SUB_W, 1f, c(hover || on ? RED : HAIR));
            UiRenderer.text(sb, MenuFonts.tiny(), INDEX[index + 1], x + 9f, 1080f - 66f - 22f, 13f,
                    c(on || hover ? PAPER : MUTED));
        }
    }
}
