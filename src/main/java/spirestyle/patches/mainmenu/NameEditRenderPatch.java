package spirestyle.patches.mainmenu;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;
import spirestyle.ui.pages.MainMenuPage;

/** Hides the vanilla "click to edit" name plate while the custom page is up. */
public final class NameEditRenderPatch {
    private NameEditRenderPatch() {
    }

    @SpirePatch(clz = MainMenuScreen.class, method = "renderNameEdit")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(MainMenuScreen __instance, SpriteBatch sb) {
            if (MainMenuPage.isActiveScene()) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }
}
