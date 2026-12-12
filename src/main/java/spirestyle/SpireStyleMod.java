package spirestyle;

import basemod.BaseMod;
import spirestyle.config.StyleConfig;
import spirestyle.theme.StyleTheme;
import spirestyle.ui.UiDriver;
import spirestyle.ui.mainmenu.MainMenuOverlay;
import spirestyle.ui.menu.MenuChromeOverlay;
import spirestyle.ui.rooms.RoomOverlay;
import spirestyle.util.StyleLog;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;

/**
 * Entry point. Real work is done by ImageMasterPatches, which is installed by
 * ModTheSpire when the class is loaded, before the game initializes its UI
 * textures.
 */
@SpireInitializer
public final class SpireStyleMod {
    private SpireStyleMod() {
    }

    public static void initialize() {
        StyleConfig.load();
        BaseMod.subscribe(new UiDriver());
        BaseMod.subscribe(new MainMenuOverlay());
        BaseMod.subscribe(new RoomOverlay());
        BaseMod.subscribe(new MenuChromeOverlay());
        StyleTheme.reset();
        StyleLog.info("spire-style initialize; theme available=" + StyleTheme.available());
        if (StyleTheme.available()) {
            StyleLog.info("spire-style theme: " + StyleTheme.summary());
        } else {
            StyleLog.info("spire-style running without a theme pack; vanilla textures stay in place");
        }
    }
}
