package spirestyle.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.helpers.FontHelper;

/**
 * Flat cut-corner style button drawn with the game's white square and an
 * optional label. States: normal / hover / pressed / disabled.
 */
public final class UiButton extends UiComponent {
    public interface Listener {
        void onClick(UiButton button);
    }

    private final String label;
    private final float labelPx;
    private final Listener listener;

    private Color faceNormal = new Color(0.10f, 0.11f, 0.14f, 0.95f);
    private Color faceHover = new Color(0.93f, 0.24f, 0.27f, 1f);
    private Color facePressed = new Color(0.98f, 0.38f, 0.40f, 1f);
    private Color border = new Color(0.30f, 0.09f, 0.11f, 1f);
    private Color borderHover = new Color(0.93f, 0.24f, 0.27f, 1f);
    private Color labelColor = new Color(0.945f, 0.925f, 0.878f, 1f);
    private final Color scratch = new Color();

    public UiButton(String label, float labelPx, Listener listener) {
        this.label = label;
        this.labelPx = labelPx;
        this.listener = listener;
    }

    public UiButton colors(Color normal, Color hover, Color pressed, Color border, Color text) {
        faceNormal = normal;
        faceHover = hover;
        facePressed = pressed;
        this.border = border;
        borderHover = hover;
        labelColor = text;
        return this;
    }

    @Override
    protected void onClick() {
        if (listener != null) {
            listener.onClick(this);
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        if (!visible) {
            return;
        }
        float x = designX();
        float top = designTop();
        float w = designW();
        float h = designH();
        boolean hover = enabled && hovered();
        boolean down = enabled && pressed();
        float sink = down ? 2f : 0f;

        Color face = !enabled ? faceNormal : (down ? facePressed : (hover ? faceHover : faceNormal));
        float alpha = enabled ? 1f : 0.45f;
        scratch.set(face.r, face.g, face.b, face.a * alpha);
        UiRenderer.rect(sb, x, top + sink, w, h, scratch);

        Color line = hover ? borderHover : border;
        UiRenderer.rect(sb, x, top + sink, w, 2f, line);
        UiRenderer.rect(sb, x, top + sink + h - 2f, w, 2f, border);
        UiRenderer.rect(sb, x, top + sink, 2f, h, border);
        UiRenderer.rect(sb, x + w - 2f, top + sink, 2f, h, border);

        UiRenderer.text(sb, FontHelper.charDescFont, label, x + 26f, top + sink + 15f, labelPx, labelColor);
    }
}
