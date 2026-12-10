package spirestyle.patches.mainmenu;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.screens.charSelect.CharacterSelectScreen;
import spirestyle.ui.pages.CharSelectPage;

/** Suppresses the vanilla character select drawing; CharSelectPage redraws it. */
public final class CharSelectRenderPatch {
    private CharSelectRenderPatch() {
    }

    @SpirePatch(clz = CharacterSelectScreen.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(CharacterSelectScreen __instance, SpriteBatch sb) {
            return CharSelectPage.isActive() ? SpireReturn.Return() : SpireReturn.Continue();
        }
    }
}
