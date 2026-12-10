package spirestyle.patches;

import spirestyle.debug.StyleSelfTest;
import spirestyle.theme.StyleTheme;
import spirestyle.util.StyleLog;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.helpers.ImageMaster;

/**
 * Every StS1 UI texture goes through ImageMaster.loadImage, so intercepting the
 * two overloads gives a complete, path-mirrored reskin without touching the 446
 * static fields one by one.
 */
public final class ImageMasterPatches {
    private ImageMasterPatches() {
    }

    @SpirePatch(clz = ImageMaster.class, method = "loadImage", paramtypez = {String.class})
    public static class LoadImageString {
        @SpirePrefixPatch
        public static SpireReturn<Texture> Prefix(String path) {
            Texture themed = StyleTheme.override(path, true);
            if (themed != null) {
                return SpireReturn.Return(themed);
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = ImageMaster.class, method = "loadImage", paramtypez = {String.class, boolean.class})
    public static class LoadImageStringBool {
        @SpirePrefixPatch
        public static SpireReturn<Texture> Prefix(String path, boolean linear) {
            Texture themed = StyleTheme.override(path, linear);
            if (themed != null) {
                return SpireReturn.Return(themed);
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = ImageMaster.class, method = "initialize")
    public static class AfterInitialize {
        @SpirePostfixPatch
        public static void Postfix() {
            StyleLog.info("ImageMaster initialized; " + StyleTheme.summary());
            StyleSelfTest.maybeRun();
        }
    }
}
