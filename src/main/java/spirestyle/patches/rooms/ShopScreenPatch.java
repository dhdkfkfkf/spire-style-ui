package spirestyle.patches.rooms;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.shop.ShopScreen;
import spirestyle.ui.pages.ShopPage;

/** Vanilla shop render/update step aside; ShopPage owns the layout and calls purchases. */
public final class ShopScreenPatch {
    private ShopScreenPatch() {
    }

    @SpirePatch(clz = ShopScreen.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(ShopScreen __instance, SpriteBatch sb) {
            return ShopPage.isActive() ? SpireReturn.Return() : SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = ShopScreen.class, method = "update")
    public static class Update {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(ShopScreen __instance) {
            return ShopPage.isActive() ? SpireReturn.Return() : SpireReturn.Continue();
        }
    }
}
