package spirestyle.ui.mainmenu;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;
import spirestyle.ui.UiLayout;
import spirestyle.ui.UiRenderer;

import java.lang.reflect.Field;

/**
 * Replaces the vanilla name plate with the current subject's Q avatar plus the
 * player name. The vanilla hitbox is untouched, so clicking still opens the
 * save-slot / rename screen.
 */
public final class MenuNamePlate {
    private static final Color PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color DIM = new Color(0.50f, 0.54f, 0.58f, 1f);
    private static final Color RED = new Color(0.91f, 0.10f, 0.14f, 1f);
    private static final Color HAIR = new Color(0.67f, 0.76f, 0.86f, 0.35f);
    private static final Color SCRATCH = new Color();

    private static Field hbField;
    private static boolean reflected;

    private MenuNamePlate() {
    }

    public static boolean render(MainMenuScreen screen, SpriteBatch sb) {
        Hitbox hb = hitbox(screen);
        if (hb == null || MenuAssets.q() == null) {
            return false;
        }
        float s = UiLayout.scale();
        float dx = (hb.x - UiLayout.originX()) / s;
        float dh = hb.height / s;
        float dtop = 1080f - (hb.y + hb.height - UiLayout.originY()) / UiLayout.positionScaleY();

        float avatar = Math.max(46f, Math.min(56f, dh));
        float ax = dx;
        float ay = Math.max(6f, Math.min(dtop + (dh - avatar) * 0.5f, 64f - avatar));
        float aw = avatar;

        SCRATCH.set(0.02f, 0.03f, 0.05f, 0.72f);
        UiRenderer.rect(sb, ax, ay, aw, avatar, SCRATCH);
        // Q art is a full-body chibi; use the head crop as the avatar
        int texW = MenuAssets.q().getWidth();
        int texH = MenuAssets.q().getHeight();
        int cropH = Math.max(1, (int) (texH * 0.52f));
        int cropW = Math.min(texW, cropH);
        int cropX = (texW - cropW) / 2;
        UiRenderer.imageCrop(sb, MenuAssets.q(), cropX, 0, cropW, cropH, ax, ay, aw, avatar, 1f);
        UiRenderer.rect(sb, ax, ay, 2f, avatar, hb.hovered ? RED : HAIR);
        UiRenderer.rect(sb, ax, ay, aw, 1f, hb.hovered ? RED : HAIR);

        String name = CardCrawlGame.playerName;
        if (name == null || name.isEmpty()) {
            name = CardCrawlGame.alias;
        }
        UiRenderer.text(sb, MenuFonts.small(), name, ax + aw + 12f, ay + 8f, 20f, PAPER);
        UiRenderer.text(sb, MenuFonts.tiny(),
                hb.hovered ? "\u70b9\u51fb\u7f16\u8f91" : "ARCHIVE SUBJECT",
                ax + aw + 12f, ay + 34f, 11f, hb.hovered ? RED : DIM);
        UiRenderer.reset(sb);
        return true;
    }

    private static Hitbox hitbox(MainMenuScreen screen) {
        resolve();
        if (hbField != null) {
            try {
                Object value = hbField.get(screen);
                if (value instanceof Hitbox) {
                    return (Hitbox) value;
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
        try {
            hbField = MainMenuScreen.class.getDeclaredField("nameEditHb");
            hbField.setAccessible(true);
        } catch (Throwable ignored) {
            hbField = null;
        }
    }
}
