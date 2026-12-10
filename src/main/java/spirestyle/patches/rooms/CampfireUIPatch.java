package spirestyle.patches.rooms;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.rooms.CampfireUI;
import spirestyle.ui.pages.RestPage;

/** Suppresses the vanilla campfire UI while the custom rest page owns it. */
public final class CampfireUIPatch {
    private CampfireUIPatch() {
    }

    @SpirePatch(clz = CampfireUI.class, method = "update")
    public static class Update {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(CampfireUI __instance) {
            if (RestPage.isActive()) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = CampfireUI.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(CampfireUI __instance, SpriteBatch sb) {
            if (RestPage.isActive()) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }
}
