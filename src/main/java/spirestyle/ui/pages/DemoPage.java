package spirestyle.ui.pages;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.helpers.FontHelper;
import spirestyle.ui.UiAnimation;
import spirestyle.ui.UiButton;
import spirestyle.ui.UiPage;
import spirestyle.ui.UiRenderer;
import spirestyle.ui.demo.DemoAssets;
import spirestyle.util.StyleLog;

/**
 * First page built on the framework: the same probe that was validated in game,
 * now expressed as a page + widgets. Runs only while the demo flag exists.
 */
public final class DemoPage extends UiPage {
    private static final float PANEL_X = 1224f;
    private static final float PANEL_Y = 744f;
    private static final float PANEL_W = 680f;
    private static final float PANEL_H = 320f;
    private static final float IN_X = PANEL_X + 20f;
    private static final float IN_Y = PANEL_Y + 20f;
    private static final float IN_W = PANEL_W - 40f;
    private static final float IN_H = PANEL_H - 40f;
    private static final float ICON_X = IN_X + 20f;
    private static final float ICON_Y = IN_Y + 18f;
    private static final float ICON_SIZE = 88f;
    private static final float TEXT_X = IN_X + 124f;
    private static final float BTN_X = IN_X + 20f;
    private static final float BTN_Y = IN_Y + 206f;
    private static final float BTN_W = 288f;
    private static final float BTN_H = 50f;
    private static final float STATUS_X = IN_X + 336f;

    private static final Color C_PAPER = new Color(0.945f, 0.925f, 0.878f, 1f);
    private static final Color C_DIM = new Color(0.55f, 0.57f, 0.60f, 1f);
    private static final Color C_RED_HOVER = new Color(0.93f, 0.24f, 0.27f, 1f);
    private static final Color C_SWEEP = new Color(0.82f, 0.15f, 0.18f, 0.55f);
    private static final Color C_GLOW = new Color(0.85f, 0.15f, 0.18f, 0.10f);

    private final UiAnimation appear = new UiAnimation(0f, 1f, 0.42f, UiAnimation.LINEAR);
    private final UiButton button;

    private int clicks;
    private float elapsed;
    private float pulse;
    private boolean shown;
    private boolean lastShown;

    public DemoPage() {
        z = 10;
        button = add(new UiButton("\u89e6\u53d1\u6d4b\u8bd5\u56de\u8c03", 20f, new UiButton.Listener() {
            @Override
            public void onClick(UiButton b) {
                clicks++;
                pulse = 1f;
                appear.setProgress(0.35f);
                StyleLog.info("ui-demo: button callback fired, clicks=" + clicks);
            }
        }));
        button.setBounds(BTN_X, BTN_Y, BTN_W, BTN_H);
    }

    @Override
    protected void onUpdate(float dt) {
        if (shown && !lastShown) {
            appear.restart(); // replay the entrance every time the page comes back
        }
        lastShown = shown;
        appear.update(dt);
        if (pulse > 0f) {
            pulse = Math.max(0f, pulse - dt * 2.6f);
        }
        elapsed += dt;
        button.enabled = shown;
    }


    /** Visibility is instant; only the fade-in is animated, the exit must not overlap the next screen. */
    public void setShown(boolean value) {
        shown = value;
    }

    @Override
    public void render(SpriteBatch sb) {
        Texture panel = DemoAssets.panel();
        Texture bg = DemoAssets.bg();
        Texture icon = DemoAssets.icon();
        if (panel == null || bg == null || icon == null) {
            return;
        }
        if (!shown) {
            return;
        }
        float alpha = appear.value();
        float dy = (1f - appear.value()) * 14f;
        float pulseValue = pulse;

        UiRenderer.image(sb, panel, PANEL_X, PANEL_Y + dy, PANEL_W, PANEL_H, alpha);
        UiRenderer.image(sb, bg, IN_X, IN_Y + dy, IN_W, IN_H, alpha);
        UiRenderer.image(sb, icon, ICON_X, ICON_Y + dy, ICON_SIZE, ICON_SIZE, alpha);

        UiRenderer.text(sb, FontHelper.buttonLabelFont, "\u5c16\u5854\u98ce\u683c UI",
                TEXT_X, IN_Y + 18f + dy, 30f, C_PAPER);
        UiRenderer.text(sb, FontHelper.charDescFont, "\u7ec4\u4ef6\u9a8c\u8bc1 // SPRITE \u00b7 FONT \u00b7 HITBOX",
                TEXT_X, IN_Y + 56f + dy, 18f, C_DIM);
        UiRenderer.text(sb, FontHelper.charDescFont, "\u60ac\u505c\u4e0e\u70b9\u51fb\u90fd\u63a5\u539f\u7248 Hitbox",
                TEXT_X, IN_Y + 82f + dy, 17f, C_DIM);
        UiRenderer.text(sb, FontHelper.charDescFont, "CLICKS  " + clicks,
                TEXT_X, IN_Y + 124f + dy, 20f, C_PAPER);

        float t = (elapsed % 1.6f) / 1.6f;
        UiRenderer.text(sb, FontHelper.charDescFont, "TWEEN  " + String.format("%.2f", t),
                TEXT_X, IN_Y + 152f + dy, 16f, C_DIM);

        UiRenderer.text(sb, FontHelper.charDescFont, "HOVER", STATUS_X, IN_Y + 94f + dy, 14f, C_DIM);
        UiRenderer.text(sb, FontHelper.charDescFont, button.hovered() ? "YES" : "NO",
                STATUS_X, IN_Y + 112f + dy, 20f, button.hovered() ? C_RED_HOVER : C_DIM);
        UiRenderer.text(sb, FontHelper.charDescFont, "STATE", STATUS_X, IN_Y + 146f + dy, 14f, C_DIM);
        UiRenderer.text(sb, FontHelper.charDescFont,
                button.pressed() ? "DOWN" : (pulseValue > 0.2f ? "PULSE" : "IDLE"),
                STATUS_X, IN_Y + 164f + dy, 20f, C_PAPER);

        C_SWEEP.a = 0.55f * alpha;
        float sweepX = IN_X + 8f + t * (IN_W - 16f);
        UiRenderer.rect(sb, sweepX, IN_Y + 4f + dy, 2f, IN_H - 8f, C_SWEEP);

        super.render(sb);

        if (pulseValue > 0f) {
            C_GLOW.a = 0.10f * pulseValue * alpha;
            UiRenderer.rect(sb, IN_X, IN_Y + dy, IN_W, IN_H, C_GLOW);
        }
        UiRenderer.reset(sb);
    }
}
