package spirestyle.ui.mainmenu;

import basemod.interfaces.PostUpdateSubscriber;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import spirestyle.ui.UiManager;
import spirestyle.ui.pages.MainMenuPage;
import spirestyle.util.StyleLog;

/** Shows/hides the custom main menu page; UiDriver does the ticking/drawing. */
public final class MainMenuOverlay implements PostUpdateSubscriber {
    private static MainMenuPage page;
    private boolean shown;

    @Override
    public void receivePostUpdate() {
        if (!MainMenuPage.isActiveScene()) {
            if (shown) {
                UiManager.hide(page);
                shown = false;
            }
            return;
        }
        if (!MenuAssets.ensure() || !MenuFonts.ensure()) {
            return;
        }
        if (page == null) {
            page = new MainMenuPage();
        }
        if (!shown) {
            UiManager.show(page);
            shown = true;
            StyleLog.info("main-menu: active (" + Settings.WIDTH + "x" + Settings.HEIGHT + ")");
        }
    }
}
