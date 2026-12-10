package spirestyle.patches.rooms;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.events.RoomEventDialog;
import spirestyle.ui.pages.EventPage;

/** Suppresses the vanilla event dialog drawing; EventPage redraws text/options. */
public final class EventDialogRenderPatch {
    private EventDialogRenderPatch() {
    }

    @SpirePatch(clz = RoomEventDialog.class, method = "render")
    public static class Render {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(RoomEventDialog __instance, SpriteBatch sb) {
            if (EventPage.isActive()) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }
}
