package spirestyle.ui.menu;

import basemod.interfaces.PostUpdateSubscriber;
import spirestyle.ui.UiManager;
import spirestyle.ui.pages.CharSelectPage;
import spirestyle.ui.pages.MenuChromePage;

/** Shows/hides the H1 header for main-menu sub-screens and result screens. */
public final class MenuChromeOverlay implements PostUpdateSubscriber {
    private MenuChromePage page;
    private CharSelectPage charSelect;
    private boolean shown;
    private boolean charShown;

    @Override
    public void receivePostUpdate() {
        boolean charActive = CharSelectPage.isActive();
        if (charActive) {
            if (charSelect == null) {
                charSelect = new CharSelectPage();
            }
            if (!charShown) {
                spirestyle.ui.UiManager.show(charSelect);
                charShown = true;
            }
        } else if (charShown) {
            spirestyle.ui.UiManager.hide(charSelect);
            charShown = false;
        }

        boolean active = MenuChromePage.isActive();
        if (active) {
            if (page == null) {
                page = new MenuChromePage();
            }
            if (!shown) {
                UiManager.show(page);
                shown = true;
            }
        } else if (shown) {
            UiManager.hide(page);
            shown = false;
        }
    }
}
