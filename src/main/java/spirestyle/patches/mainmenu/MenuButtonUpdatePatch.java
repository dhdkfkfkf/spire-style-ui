package spirestyle.patches.mainmenu;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.screens.mainMenu.MenuButton;
import spirestyle.ui.pages.MainMenuPage;

/**
 * The custom rows own the input while the page is up, so the vanilla button
 * hitboxes must not keep processing clicks behind them.
 */
public final class MenuButtonUpdatePatch {
    private MenuButtonUpdatePatch() {
    }

    @SpirePatch(clz = MenuButton.class, method = "update")
    public static class Update {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(MenuButton __instance) {
            if (MainMenuPage.isActiveScene()) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }
}
