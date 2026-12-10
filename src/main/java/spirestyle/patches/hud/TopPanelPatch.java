package spirestyle.patches.hud;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.ui.panels.TopPanel;
import spirestyle.ui.pages.EventPage;
import spirestyle.ui.pages.RestPage;
import spirestyle.ui.pages.RoomChromePage;
import spirestyle.ui.pages.TreasurePage;

/** The custom in-run pages own the top strip, so the vanilla bar steps aside. */
public final class TopPanelPatch {
    private TopPanelPatch() {
    }

    private static Boolean lastLogged;

    static boolean ownsTopBar() {
        boolean owns = RestPage.isActive() || TreasurePage.isActive() || EventPage.isActive() || RoomChromePage.isActive();
        if (lastLogged == null || lastLogged != owns) {
            lastLogged = owns;
            spirestyle.util.StyleLog.info("topbar: suppressed=" + owns);
        }
        return owns;
    }

    @SpirePatch(clz = TopPanel.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(TopPanel __instance, SpriteBatch sb) {
            return ownsTopBar() ? SpireReturn.Return() : SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = TopPanel.class, method = "update")
    public static class Update {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(TopPanel __instance) {
            return ownsTopBar() ? SpireReturn.Return() : SpireReturn.Continue();
        }
    }
}
