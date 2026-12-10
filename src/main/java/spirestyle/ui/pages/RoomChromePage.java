package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuFonts;
import spirestyle.ui.mainmenu.UiIcons;

/**
 * H1 chrome for rooms that are not taken over yet (event, shop, map).
 * Draws only the header strip; vanilla content stays fully interactive.
 */
public final class RoomChromePage extends UiPage {
    private static final float PAD = 40f;
    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color LINE = new Color(0.63f, 0.75f, 0.84f, 0.22f);
    private static final Color SCRATCH = new Color();

    public RoomChromePage() {
        z = 4;
    }

    private static Boolean lastLogged;

    public static boolean isActive() {
        return false;
    }

    @Override
    public void render(SpriteBatch sb) {
        String num = "04";
        String zh = "奖励";
        String en = "REWARDS";

        UiRenderer.image(sb, UiIcons.get("glyph_treasure"), PAD, 38f, 52f, 52f, 0.95f);
        UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // " + en, PAD + 66f, 22f, 14f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), num, PAD + 66f, 40f, 64f, c(RED));
        UiRenderer.text(sb, MenuFonts.title(), zh, PAD + 166f, 46f, 46f, c(PAPER));
        UiRenderer.text(sb, MenuFonts.small(), en, PAD + 170f, 100f, 18f, c(DIM));
        UiRenderer.rect(sb, PAD, 136f, 1920f - PAD * 2f, 1f, c(LINE));
        UiRenderer.rect(sb, PAD, 134f, 360f, 3f, c(RED));

        int floor = AbstractDungeon.floorNum;
        float rx = 1920f - PAD - 300f;
        UiRenderer.text(sb, MenuFonts.tiny(), "FLOOR", rx, 60f, 12f, c(DIM));
        UiRenderer.text(sb, MenuFonts.body(), String.valueOf(floor), rx, 80f, 26f, c(PAPER));
        if (AbstractDungeon.player != null) {
            UiRenderer.text(sb, MenuFonts.tiny(), "GOLD", rx + 120f, 60f, 12f, c(DIM));
            UiRenderer.text(sb, MenuFonts.body(), String.valueOf(AbstractDungeon.player.gold), rx + 120f, 80f, 26f, c(PAPER));
            UiRenderer.text(sb, MenuFonts.tiny(), "HP", rx + 240f, 60f, 12f, c(DIM));
            UiRenderer.text(sb, MenuFonts.body(),
                    AbstractDungeon.player.currentHealth + "/" + AbstractDungeon.player.maxHealth,
                    rx + 240f, 80f, 26f, c(PAPER));
        }
        UiRenderer.reset(sb);
    }

    private static Color c(Color base) {
        SCRATCH.set(base.r, base.g, base.b, base.a);
        return SCRATCH;
    }
}
