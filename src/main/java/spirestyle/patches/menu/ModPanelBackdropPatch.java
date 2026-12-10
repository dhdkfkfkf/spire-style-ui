package spirestyle.patches.menu;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import spirestyle.ui.UiRenderer;

/**
 * Puts the H1 backdrop behind BaseMod's mod panel. The panel keeps drawing
 * itself on top, so mod list, config widgets and their input stay untouched.
 */
public final class ModPanelBackdropPatch {
    private ModPanelBackdropPatch() {
    }

    @SpirePatch(clz = basemod.ModPanel.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(basemod.ModPanel __instance, SpriteBatch sb) {
            if (!spirestyle.ui.mainmenu.MenuAssets.ensure()) {
                return SpireReturn.Continue();
            }
            UiRenderer.worldImage(sb, spirestyle.ui.mainmenu.MenuAssets.bg(), 1f);
            UiRenderer.worldRect(sb, 0f, 0f,
                    com.megacrit.cardcrawl.core.Settings.WIDTH,
                    com.megacrit.cardcrawl.core.Settings.HEIGHT,
                    new Color(0.01f, 0.015f, 0.025f, 0.72f));
            UiRenderer.reset(sb);
            return SpireReturn.Continue();
        }
    }
}
