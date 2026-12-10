package spirestyle.ui.demo;

import basemod.interfaces.PostUpdateSubscriber;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;
import spirestyle.ui.UiManager;
import spirestyle.ui.pages.DemoPage;
import spirestyle.util.StyleLog;

import java.io.File;

/**
 * Opt-in probe: draws DemoPage over the main menu while
 * {@code spire-style-demo.flag} exists in the game root. This class only gates
 * scene/flag and forwards to UiManager; drawing lives in the page.
 *
 * Hook facts (verified): receiveRender runs after the current screen render and
 * before DrawMaster/popups with the SpriteBatch already begun.
 */
public final class UiDemoOverlay implements PostUpdateSubscriber {
    private static final String FLAG = "spire-style-demo.flag";

    private static boolean flagOn;
    private static int flagCountdown;
    private static DemoPage page;

    private boolean activated;

    @Override
    public void receivePostUpdate() {
        boolean sceneActive = isActive();
        if (!sceneActive) {
            if (activated) {
                page.setShown(false);
                UiManager.hide(page);
                activated = false;
            }
            return;
        }
        if (!DemoAssets.ensure()) {
            return;
        }
        if (page == null) {
            page = new DemoPage();
        }
        if (!activated) {
            UiManager.show(page);
            activated = true;
            StyleLog.info("ui-demo: active (flag=" + FLAG + ", screen=" + Settings.WIDTH + "x" + Settings.HEIGHT + ")");
        }
        page.setShown(true);
    }



    private static boolean isActive() {
        if (!flag()) {
            return false;
        }
        if (CardCrawlGame.mode != CardCrawlGame.GameMode.CHAR_SELECT) {
            return false;
        }
        MainMenuScreen mm = CardCrawlGame.mainMenuScreen;
        if (mm == null) {
            return false;
        }
        // Draw on the idle main menu, and stay through the game's own fade-to-black
        // so the exit matches the transition instead of covering the next screen.
        if (mm.isFadingOut) {
            return true;
        }
        return mm.screen == MainMenuScreen.CurScreen.MAIN_MENU && !mm.isSettingsUp;
    }

    private static boolean flag() {
        if (flagCountdown <= 0) {
            flagOn = new File(FLAG).isFile();
            flagCountdown = 60;
        }
        flagCountdown--;
        return flagOn;
    }
}
