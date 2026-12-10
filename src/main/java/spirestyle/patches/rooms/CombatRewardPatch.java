package spirestyle.patches.rooms;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.screens.CombatRewardScreen;
import spirestyle.ui.pages.RewardPage;

/** Vanilla reward render/update step aside; RewardPage claims through RewardItem. */
public final class CombatRewardPatch {
    private CombatRewardPatch() {
    }

    @SpirePatch(clz = CombatRewardScreen.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(CombatRewardScreen __instance, SpriteBatch sb) {
            return RewardPage.isActive() ? SpireReturn.Return() : SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = CombatRewardScreen.class, method = "update")
    public static class Update {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(CombatRewardScreen __instance) {
            return RewardPage.isActive() ? SpireReturn.Return() : SpireReturn.Continue();
        }
    }
}
