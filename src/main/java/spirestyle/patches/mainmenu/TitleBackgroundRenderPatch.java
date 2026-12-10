package spirestyle.patches.mainmenu;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.scenes.TitleBackground;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuAssets;
import spirestyle.ui.pages.MainMenuPage;

/** Skips the vanilla sky/clouds/logo/flames while the custom page is drawing. */
public final class TitleBackgroundRenderPatch {
    private TitleBackgroundRenderPatch() {
    }

    @SpirePatch(clz = TitleBackground.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(TitleBackground __instance, SpriteBatch sb) {
            if (!MainMenuPage.isMenuBackdrop() || !MenuAssets.ensure()) {
                return SpireReturn.Continue();
            }
            // Our backdrop stays behind every main-menu sub-screen.
            // slow drift (26s alternate) baked as a tiny offset
            float t = (System.currentTimeMillis() % 26000L) / 26000f;
            float drift = (float) Math.sin(t * Math.PI * 2.0) * 8f;
            sb.setColor(1f, 1f, 1f, 1f);
            sb.draw(MenuAssets.bg(), -Math.abs(drift), drift,
                    com.megacrit.cardcrawl.core.Settings.WIDTH + Math.abs(drift) * 2f,
                    com.megacrit.cardcrawl.core.Settings.HEIGHT + Math.abs(drift),
                    0, 0, MenuAssets.bg().getWidth(), MenuAssets.bg().getHeight(), false, false);
            UiRenderer.reset(sb);
            return SpireReturn.Return();
        }
    }
}
