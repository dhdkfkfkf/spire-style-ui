package spirestyle.patches.mainmenu;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.screens.mainMenu.MenuButton;
import spirestyle.ui.pages.MainMenuPage;

/**
 * While the custom page is up, the vanilla button drawing is skipped (the page
 * draws its own rows). update()/hitbox/buttonEffect() are left alone for the
 * sub-screens where the page steps aside.
 */
public final class MenuButtonRenderPatch {
    private MenuButtonRenderPatch() {
    }

    @SpirePatch(clz = MenuButton.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(MenuButton __instance, SpriteBatch sb) {
            if (MainMenuPage.isActiveScene()) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }
}
