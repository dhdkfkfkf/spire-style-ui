package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.rewards.chests.AbstractChest;
import com.megacrit.cardcrawl.rooms.TreasureRoom;
import spirestyle.config.ModSupport;
import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.ui.UiLayout;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuFonts;
import spirestyle.ui.mainmenu.UiIcons;

/** Treasure room shell: header, frame labels and an H1 open button wired to chest.open(). */
public final class TreasurePage extends UiPage {
    private static final float PAD = 40f;
    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color MUTED = new Color(0.73f, 0.78f, 0.83f, 1f);
    private static final Color LINE = new Color(0.63f, 0.75f, 0.84f, 0.22f);
    private static final Color PANEL = new Color(0.03f, 0.045f, 0.065f, 0.86f);
    private static final Color SCRATCH = new Color();

    private final Hitbox openHb = new Hitbox(0f, 0f, 1f, 1f);
    private float lastS = -1f;

    public TreasurePage() {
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
            return room instanceof TreasureRoom && ((TreasureRoom) room).chest != null
                    && AbstractDungeon.screen == AbstractDungeon.CurrentScreen.NONE;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static AbstractChest chest() {
        try {
            Object room = AbstractDungeon.getCurrRoom();
            return room instanceof TreasureRoom ? ((TreasureRoom) room).chest : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    protected void onUpdate(float dt) {
        AbstractChest chest = chest();
        if (chest == null) {
            return;
        }
        float s = UiLayout.scale();
        float x = UiLayout.x(1300f);
        float y = UiLayout.bottom(640f, 84f);
        if (s != lastS) {
            openHb.resize(UiLayout.w(320f), UiLayout.w(84f));
            openHb.move(x + UiLayout.w(320f) * 0.5f, y + UiLayout.w(84f) * 0.5f);
            lastS = s;
        }
        openHb.update();
        if (InputHelper.justClickedLeft && openHb.hovered) {
            openHb.clickStarted = true;
        }
        if (openHb.clicked) {
            openHb.clicked = false;
            if (!chest.isOpen) {
                chest.open(true);
            }
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        AbstractChest chest = chest();
        if (chest == null) {
            return;
        }
        UiRenderer.worldRect(sb, 0f, 0f, com.megacrit.cardcrawl.core.Settings.WIDTH,
                com.megacrit.cardcrawl.core.Settings.HEIGHT, c(new Color(0.01f, 0.015f, 0.025f, 0.45f)));
        drawHeader(sb);
        drawFrame(sb);
        drawPanel(sb, chest);
        drawBottom(sb);
        UiRenderer.reset(sb);
    }

    private void drawHeader(SpriteBatch sb) {
        UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // TREASURE", PAD, 28f, 15f, c(RED));
        UiRenderer.image(sb, UiIcons.get("glyph_treasure"), PAD, 44f, 60f, 60f, 0.95f);
        UiRenderer.text(sb, MenuFonts.title(), "07", PAD + 74f, 52f, 80f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), "\u5b9d\u7bb1", PAD + 120f, 58f, 56f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), "TREASURE", PAD + 198f, 126f, 22f, c(DIM));
        UiRenderer.rect(sb, PAD, 168f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.rect(sb, PAD, 166f, 420f, 3f, c(RED));

        int floor = AbstractDungeon.floorNum;
        int hp = AbstractDungeon.player != null ? AbstractDungeon.player.currentHealth : 0;
        int maxHp = AbstractDungeon.player != null ? AbstractDungeon.player.maxHealth : 0;
        float rx = 1920f - PAD - 340f;
        UiRenderer.text(sb, MenuFonts.tiny(), "FLOOR", rx, 70f, 12f, c(DIM));
        UiRenderer.text(sb, MenuFonts.body(), String.valueOf(floor), rx, 92f, 30f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.tiny(), "HP", rx + 150f, 70f, 12f, c(DIM));
        UiRenderer.text(sb, MenuFonts.body(), hp + "/" + maxHp, rx + 150f, 92f, 30f, c(PAPER));
    }

    private void drawFrame(SpriteBatch sb) {
        float x = PAD;
        float top = 210f;
        float w = 780f;
        float h = 690f;
        // border-only frame so the vanilla chest art stays visible inside
        UiRenderer.rect(sb, x, top, w, 1f, c(LINE));
        UiRenderer.rect(sb, x, top + h, w, 1f, c(LINE));
        UiRenderer.rect(sb, x, top, 1f, h, c(LINE));
        UiRenderer.rect(sb, x + w, top, 1f, h, c(LINE));
        UiRenderer.rect(sb, x, top, 4f, h, c(RED));
        UiRenderer.textRight(sb, MenuFonts.tiny(), "ART LOCKED // \u539f\u753b\u4e0d\u52a8",
                x + w - 16f, top + 16f, 11f, c(DIM));
    }

    private void drawPanel(SpriteBatch sb, AbstractChest chest) {
        float x = 880f;
        float top = 210f;
        float w = 1000f;
        float h = 690f;
        UiRenderer.rect(sb, x, top, w, h, c(PANEL));
        UiRenderer.rect(sb, x, top, 4f, h, c(RED));
        UiRenderer.text(sb, MenuFonts.tiny(), "TREASURE PROTOCOL // \u5b9d\u7bb1\u534f\u8bae", x + 28f, top + 24f, 13f, c(DIM));
        UiRenderer.text(sb, MenuFonts.title(), chest.isOpen ? "\u5df2\u5f00\u542f" : "\u5c01\u5370\u4e2d",
                x + 28f, top + 56f, 40f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), chest.isOpen
                        ? "\u5956\u52b1\u5df2\u8fdb\u5165\u6e05\u5355\uff0c\u6309\u539f\u7248\u6d41\u7a0b\u9886\u53d6\u3002"
                        : "\u624b\u611f\u6c89\u91cd\u3002\u91cc\u9762\u7684\u4e1c\u897f\u8fd8\u5728\u7b49\u4f60\u3002",
                x + 28f, top + 118f, 16f, c(MUTED));

        boolean hover = openHb.hovered && !chest.isOpen;
        float bx = 1300f;
        float btop = 640f;
        Color face = chest.isOpen ? c(PANEL) : c(hover ? PAPER : new Color(0.024f, 0.039f, 0.063f, 0.9f));
        UiRenderer.rect(sb, bx, btop, 320f, 84f, face);
        UiRenderer.rect(sb, bx, btop, 6f, 84f, c(RED));
        UiRenderer.text(sb, MenuFonts.body(), chest.isOpen ? "OPENED" : (hover ? "\u6253\u5f00 >" : "\u6253\u5f00"),
                bx + 28f, btop + 24f, 30f, c(chest.isOpen ? DIM : (hover ? new Color(0.05f, 0.06f, 0.09f, 1f) : PAPER)));
    }

    private void drawBottom(SpriteBatch sb) {
        UiRenderer.rect(sb, PAD, 1000f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.text(sb, MenuFonts.tiny(), "TREASURE RECORD", PAD, 1022f, 12f, c(DIM));
        UiRenderer.text(sb, MenuFonts.tiny(), "\u6253\u5f00\u540e\u6309\u539f\u7248\u5956\u52b1\u6d41\u7a0b\u64cd\u4f5c", PAD + 150f, 1022f, 12f, c(DIM));
    }

    private static Color c(Color base) {
        return c(base, 1f);
    }

    private static Color c(Color base, float alpha) {
        SCRATCH.set(base.r, base.g, base.b, base.a * alpha);
        return SCRATCH;
    }
}
