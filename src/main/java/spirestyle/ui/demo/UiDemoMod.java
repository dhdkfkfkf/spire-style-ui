package spirestyle.ui.demo;

import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import spirestyle.util.StyleLog;

/**
 * Opt-in UI probe. Registered separately from SpireStyleMod so it can be
 * verified or disabled on its own: it does nothing unless
 * {@code spire-style-demo.flag} exists in the game root.
 */
@SpireInitializer
public final class UiDemoMod {
    private UiDemoMod() {
    }

    public static void initialize() {
        BaseMod.subscribe(new UiDemoOverlay());
        StyleLog.info("ui-demo: subscribed; create spire-style-demo.flag in the game root to show the probe");
    }
}
