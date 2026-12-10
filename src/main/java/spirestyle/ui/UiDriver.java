package spirestyle.ui;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import basemod.interfaces.PostUpdateSubscriber;
import basemod.interfaces.RenderSubscriber;

/**
 * Single BaseMod subscriber that drives the page registry. Pages themselves are
 * shown/hidden by their owning overlay; this class only ticks and draws.
 */
public final class UiDriver implements PostUpdateSubscriber, RenderSubscriber {
    @Override
    public void receivePostUpdate() {
        if (CardCrawlGame.mode != null) {
            UiManager.update(Math.min(com.badlogic.gdx.Gdx.graphics.getDeltaTime(), 0.1f));
        }
    }

    @Override
    public void receiveRender(SpriteBatch sb) {
        UiManager.render(sb);
    }
}
