package spirestyle.patches.menu;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.screens.options.ConfirmPopup;
import spirestyle.ui.UiLayout;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.mainmenu.MenuFonts;

/** Restyles the confirm popup (abandon run, quit, ...) while keeping its hitboxes. */
public final class ConfirmPopupSkinPatch {
    private ConfirmPopupSkinPatch() {
    }

    @SpirePatch(clz = ConfirmPopup.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(ConfirmPopup __instance, SpriteBatch sb) {
            if (!__instance.shown || CardCrawlGame.mode != CardCrawlGame.GameMode.CHAR_SELECT) {
                return SpireReturn.Continue();
            }
            Color paper = new Color(0.945f, 0.925f, 0.878f, 1f);
            Color ink = new Color(0.05f, 0.06f, 0.09f, 1f);
            Color red = new Color(0.91f, 0.10f, 0.14f, 1f);
            Color dim = new Color(0.50f, 0.54f, 0.58f, 1f);

            UiRenderer.rect(sb, 560f, 300f, 800f, 420f, new Color(0.03f, 0.045f, 0.065f, 0.97f));
            UiRenderer.rect(sb, 560f, 300f, 5f, 420f, red);
            UiRenderer.rect(sb, 560f, 300f, 800f, 2f, red);
            UiRenderer.text(sb, MenuFonts.small(), "SPIRE ARCHIVE // CONFIRM", 592f, 326f, 13f, red);
            if (__instance.title != null) {
                UiRenderer.text(sb, MenuFonts.title(), __instance.title, 592f, 358f, 40f, paper);
            }
            if (__instance.desc != null) {
                UiRenderer.text(sb, MenuFonts.small(), __instance.desc, 592f, 440f, 18f, dim);
            }
            button(sb, __instance.yesHb, "\u786e\u8ba4", red, paper, ink);
            button(sb, __instance.noHb, "\u53d6\u6d88", new Color(0.10f, 0.11f, 0.14f, 1f), paper, paper);
            UiRenderer.reset(sb);
            return SpireReturn.Return();
        }

        private static void button(SpriteBatch sb, com.megacrit.cardcrawl.helpers.Hitbox hb,
                                   String label, Color face, Color text, Color textHover) {
            if (hb == null) {
                return;
            }
            float s = UiLayout.scale();
            float dx = (hb.x - UiLayout.originX()) / s;
            float dtop = 1080f - (hb.y + hb.height - UiLayout.originY()) / UiLayout.positionScaleY();
            float dw = Math.max(180f, hb.width / s);
            float dh = Math.max(56f, hb.height / s);
            UiRenderer.rect(sb, dx, dtop, dw, dh, hb.hovered ? face : new Color(face.r * 0.86f, face.g * 0.86f, face.b * 0.86f, 1f));
            UiRenderer.text(sb, MenuFonts.body(), label, dx + 26f, dtop + 12f, 24f,
                    hb.hovered ? textHover : text);
        }
    }
}
