package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.rooms.RestRoom;
import com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption;
import com.megacrit.cardcrawl.rooms.CampfireUI;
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
import java.util.List;

/**
 * Rest site takeover. Reads the live AbstractCampfireOption list (so modded
 * options appear too) and calls useOption() on click; the vanilla CampfireUI
 * update/render are suppressed while this page is active.
 */
public final class RestPage extends UiPage {
    private static final float PAD = 40f;
    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color INK = new Color(0.05f, 0.06f, 0.09f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color MUTED = new Color(0.73f, 0.78f, 0.83f, 1f);
    private static final Color LINE = new Color(0.63f, 0.75f, 0.84f, 0.22f);
    private static final Color PANEL = new Color(0.03f, 0.045f, 0.065f, 0.86f);
    private static final Color SCRATCH = new Color();

    private static Field buttonsField;
    private static Field labelField;
    private static Field descField;
    private static boolean reflected;

    private final List<OptionView> views = new ArrayList<OptionView>();
    private ArrayList<AbstractCampfireOption> bound;
    private int boundSize = -1;
    private float elapsed;

    public RestPage() {
        z = 5;
    }

    public static boolean isActive() {
        if (!new java.io.File("spire-style-takeover.flag").isFile()) {
            return false;
        }
        if (!StyleConfig.enabled() || !StyleConfig.moduleEnabled(StyleModules.ROOMS)) {
            return false;
        }
        if (CardCrawlGame.mode != CardCrawlGame.GameMode.GAMEPLAY) {
            return false;
        }
        try {
            Object room = AbstractDungeon.getCurrRoom();
            if (!(room instanceof RestRoom)) {
                return false;
            }
            CampfireUI ui = ((RestRoom) room).campfireUI;
            return ui != null && AbstractDungeon.screen == AbstractDungeon.CurrentScreen.NONE
                    && !CampfireUI.hidden && options(ui) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public void onEnter() {
        elapsed = 0f;
        views.clear();
        bound = null;
        boundSize = -1;
    }

    @Override
    protected void onUpdate(float dt) {
        elapsed += dt;
        CampfireUI ui = campfire();
        if (ui == null) {
            return;
        }
        ArrayList<AbstractCampfireOption> list = options(ui);
        if (list == null) {
            return;
        }
        if (list != bound || list.size() != boundSize) {
            bound = list;
            boundSize = list.size();
            views.clear();
            for (int i = 0; i < list.size(); i++) {
                views.add(new OptionView(list.get(i), i, list.size()));
            }
        }
        for (int i = 0; i < views.size(); i++) {
            views.get(i).update();
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        UiRenderer.worldRect(sb, 0f, 0f, com.megacrit.cardcrawl.core.Settings.WIDTH,
                com.megacrit.cardcrawl.core.Settings.HEIGHT, c(new Color(0.01f, 0.015f, 0.025f, 0.62f)));
        drawHeader(sb);
        drawArtSlot(sb);
        drawPanel(sb);
        drawBottom(sb);
        UiRenderer.reset(sb);
    }

    private void drawHeader(SpriteBatch sb) {
        UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // REST SITE", PAD, 28f, 15f, c(RED));
        UiRenderer.image(sb, UiIcons.get("glyph_rest"), PAD, 44f, 60f, 60f, 0.95f);
        UiRenderer.text(sb, MenuFonts.title(), "06", PAD + 74f, 52f, 80f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "\u4f11\u606f\u5904", PAD + 120f, 58f, 56f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), "REST SITE", PAD + 198f, 126f, 22f, c(DIM));
        UiRenderer.rect(sb, PAD, 168f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.rect(sb, PAD, 166f, 420f, 3f, c(RED));

        int floor = AbstractDungeon.floorNum;
        int hp = AbstractDungeon.player != null ? AbstractDungeon.player.currentHealth : 0;
        int maxHp = AbstractDungeon.player != null ? AbstractDungeon.player.maxHealth : 0;
        int gold = AbstractDungeon.player != null ? AbstractDungeon.player.gold : 0;
        float rx = 1920f - PAD - 520f;
        stat(sb, "FLOOR", String.valueOf(floor), "", rx);
        stat(sb, "HP", String.valueOf(hp), "/ " + maxHp, rx + 180f);
        stat(sb, "GOLD", String.valueOf(gold), "", rx + 360f);
    }

    private void stat(SpriteBatch sb, String label, String value, String suffix, float x) {
        UiRenderer.text(sb, MenuFonts.tiny(), label, x, 70f, 12f, c(DIM));
        UiRenderer.text(sb, MenuFonts.body(), value, x, 92f, 30f, c(PAPER));
        if (!suffix.isEmpty()) {
            UiRenderer.text(sb, MenuFonts.tiny(), suffix, x + 62f, 104f, 13f, c(DIM));
        }
    }

    private void drawArtSlot(SpriteBatch sb) {
        float x = PAD;
        float top = 210f;
        float w = 760f;
        float h = 690f;
        UiRenderer.rect(sb, x, top, w, h, c(PANEL));
        UiRenderer.rect(sb, x, top, 4f, h, c(RED));
        UiRenderer.rect(sb, x, top, w, 1f, c(LINE));
        UiRenderer.rect(sb, x, top + h, w, 1f, c(LINE));
        vertical(sb, "REST SITE // 06", x + 18f, top + 18f);
        UiRenderer.textRight(sb, MenuFonts.tiny(), "ART LOCKED // \u539f\u753b\u4e0d\u52a8",
                x + w - 16f, top + 18f, 11f, c(DIM));
    }

    private void drawPanel(SpriteBatch sb) {
        float x = 860f;
        float top = 210f;
        float w = 1020f;
        float h = 690f;
        UiRenderer.rect(sb, x, top, w, h, c(PANEL));
        UiRenderer.rect(sb, x, top, 4f, h, c(RED));
        UiRenderer.text(sb, MenuFonts.tiny(), "REST PROTOCOL // \u6062\u590d\u534f\u8bae", x + 28f, top + 24f, 13f, c(DIM));
        UiRenderer.text(sb, MenuFonts.title(), "\u4eca\u665a\u600e\u4e48\u8fc7\uff1f", x + 28f, top + 56f, 40f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), "\u706b\u8fd8\u5728\u70e7\u3002\u4f60\u53ef\u4ee5\u628a\u4f24\u53e3\u4ea4\u7ed9\u7761\u7720\uff0c\u4e5f\u53ef\u4ee5\u628a\u4e00\u5f20\u724c\u4ea4\u7ed9\u706b\u3002",
                x + 28f, top + 118f, 16f, c(MUTED));
        for (int i = 0; i < views.size(); i++) {
            views.get(i).render(sb);
        }
    }

    private void drawBottom(SpriteBatch sb) {
        UiRenderer.rect(sb, PAD, 1000f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.text(sb, MenuFonts.tiny(), "RECOVERY LOG", PAD, 1022f, 12f, c(DIM));
        UiRenderer.text(sb, MenuFonts.tiny(), "\u9009\u62e9\u4e00\u9879\u540e\u81ea\u52a8\u7ee7\u7eed", PAD + 130f, 1022f, 12f, c(DIM));
    }

    private static Color c(Color base) {
        return c(base, 1f);
    }

    private static Color c(Color base, float alpha) {
        SCRATCH.set(base.r, base.g, base.b, base.a * alpha);
        return SCRATCH;
    }

    private void vertical(SpriteBatch sb, String text, float x, float top) {
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == ' ') {
                continue;
            }
            UiRenderer.text(sb, MenuFonts.tiny(), String.valueOf(ch), x, top + i * 16f, 11f, c(DIM));
        }
    }

    private static CampfireUI campfire() {
        try {
            Object room = AbstractDungeon.getCurrRoom();
            return room instanceof RestRoom ? ((RestRoom) room).campfireUI : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static ArrayList<AbstractCampfireOption> options(CampfireUI ui) {
        resolve();
        if (buttonsField != null) {
            try {
                Object value = buttonsField.get(ui);
                if (value instanceof ArrayList) {
                    return (ArrayList<AbstractCampfireOption>) value;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static String label(AbstractCampfireOption option) {
        resolve();
        if (labelField != null) {
            try {
                Object value = labelField.get(option);
                if (value instanceof String) {
                    return (String) value;
                }
            } catch (Throwable ignored) {
            }
        }
        return "";
    }

    private static String desc(AbstractCampfireOption option) {
        resolve();
        if (descField != null) {
            try {
                Object value = descField.get(option);
                if (value instanceof String) {
                    return (String) value;
                }
            } catch (Throwable ignored) {
            }
        }
        return "";
    }

    private static synchronized void resolve() {
        if (reflected) {
            return;
        }
        reflected = true;
        try {
            buttonsField = CampfireUI.class.getDeclaredField("buttons");
            buttonsField.setAccessible(true);
        } catch (Throwable ignored) {
            buttonsField = null;
        }
        try {
            labelField = AbstractCampfireOption.class.getDeclaredField("label");
            labelField.setAccessible(true);
        } catch (Throwable ignored) {
            labelField = null;
        }
        try {
            descField = AbstractCampfireOption.class.getDeclaredField("description");
            descField.setAccessible(true);
        } catch (Throwable ignored) {
            descField = null;
        }
    }

    private final class OptionView {
        private final AbstractCampfireOption option;
        private final String label;
        private final String description;
        private final float x;
        private final float top;
        private final float w;
        private final Hitbox hb = new Hitbox(0f, 0f, 1f, 1f);
        private float lastS = -1f;

        OptionView(AbstractCampfireOption option, int index, int count) {
            this.option = option;
            this.label = label(option);
            this.description = desc(option);
            float panelX = 860f + 28f;
            float panelW = 1020f - 56f;
            float gap = 20f;
            float colW = (panelW - gap) / 2f;
            this.x = panelX + (index % 2) * (colW + gap);
            this.top = 380f + (index / 2) * 170f;
            this.w = colW;
        }

        void update() {
            float s = UiLayout.scale();
            float xw = UiLayout.x(x);
            float yw = UiLayout.bottom(top, 150f);
            if (s != lastS) {
                hb.resize(UiLayout.w(w), UiLayout.w(150f));
                hb.move(xw + UiLayout.w(w) * 0.5f, yw + UiLayout.w(150f) * 0.5f);
                lastS = s;
            }
            hb.update();
            if (InputHelper.justClickedLeft && hb.hovered) {
                hb.clickStarted = true;
            }
            if (hb.clicked) {
                hb.clicked = false;
                if (option.usable) {
                    option.useOption();
                }
            }
        }

        void render(SpriteBatch sb) {
            boolean on = hb.hovered;
            if (on) {
                UiRenderer.rect(sb, x + 12f, top + 12f, w, 150f, c(new Color(0f, 0f, 0f, 0.5f)));
                UiRenderer.rect(sb, x, top, w, 150f, c(PAPER));
            } else {
                UiRenderer.rect(sb, x, top, w, 150f, c(PANEL));
            }
            UiRenderer.rect(sb, x, top, on ? 9f : 3f, 150f, c(on ? RED : LINE));
            UiRenderer.text(sb, MenuFonts.body(), label, x + 26f, top + 26f, 30f, c(on ? INK : PAPER));
            if (!description.isEmpty()) {
                UiRenderer.text(sb, MenuFonts.tiny(), description, x + 26f, top + 76f, 14f,
                        c(on ? new Color(0.35f, 0.35f, 0.34f, 1f) : DIM));
            }
            if (!option.usable) {
                UiRenderer.text(sb, MenuFonts.tiny(), "UNAVAILABLE", x + 26f, top + 112f, 12f, c(DIM));
            }
            if (on) {
                UiRenderer.text(sb, MenuFonts.body(), ">", x + w - 40f, top + 26f, 30f, c(RED));
            }
        }
    }
}
