package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoomBoss;
import com.megacrit.cardcrawl.rooms.MonsterRoomElite;
import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuFonts;

/**
 * Combat shell only: thin H1 frame on the screen edges plus a floor marker.
 * Nothing is suppressed and no hitbox is touched, so combat stays intact while
 * the numeric HUD takeover is still pending.
 */
public final class CombatShellPage extends UiPage {
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color LINE = new Color(0.63f, 0.75f, 0.84f, 0.18f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color SCRATCH = new Color();

    public CombatShellPage() {
        z = 3;
    }

    public static boolean isActive() {
        if (true) {
            return false;
        }
        if (!StyleConfig.enabled() || !StyleConfig.moduleEnabled(StyleModules.COMBAT_HUD)) {
            return false;
        }
        if (CardCrawlGame.mode != CardCrawlGame.GameMode.GAMEPLAY) {
            return false;
        }
        try {
            if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.NONE) {
                return false;
            }
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            return room instanceof MonsterRoom || room instanceof MonsterRoomElite || room instanceof MonsterRoomBoss;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        UiRenderer.rect(sb, 0f, 140f, 1f, 860f, c(LINE));
        UiRenderer.rect(sb, 1919f, 140f, 1f, 860f, c(LINE));
        UiRenderer.rect(sb, 0f, 140f, 26f, 2f, c(RED));
        UiRenderer.rect(sb, 1894f, 140f, 26f, 2f, c(RED));
        UiRenderer.text(sb, MenuFonts.tiny(),
                "FLOOR " + AbstractDungeon.floorNum + " // COMBAT RECORD",
                28f, 1044f, 11f, c(DIM));
        UiRenderer.reset(sb);
    }

    private static Color c(Color base) {
        SCRATCH.set(base.r, base.g, base.b, base.a);
        return SCRATCH;
    }
}
