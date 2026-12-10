package spirestyle.patches.mainmenu;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.screens.DungeonMapScreen;
import spirestyle.ui.pages.MapPage;

/** Suppresses the vanilla map drawing; MapPage redraws nodes/edges/legend. */
public final class DungeonMapRenderPatch {
    private DungeonMapRenderPatch() {
    }

    @SpirePatch(clz = DungeonMapScreen.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(DungeonMapScreen __instance, SpriteBatch sb) {
            return MapPage.isActive() ? SpireReturn.Return() : SpireReturn.Continue();
        }
    }
}
