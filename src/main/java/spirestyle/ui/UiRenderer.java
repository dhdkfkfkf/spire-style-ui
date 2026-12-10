package spirestyle.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;

/**
 * Thin SpriteBatch wrapper. Takes design-space coordinates, never touches
 * begin()/end() (callers run inside the game's open batch), and always leaves
 * the batch colour at white.
 */
public final class UiRenderer {
    private static final com.badlogic.gdx.graphics.g2d.GlyphLayout LAYOUT =
            new com.badlogic.gdx.graphics.g2d.GlyphLayout();

    private UiRenderer() {
    }

    public static void image(SpriteBatch sb, Texture texture, float designX, float designTop,
                             float designW, float designH, float alpha) {
        if (texture == null) {
            return;
        }
        sb.setColor(1f, 1f, 1f, alpha);
        sb.draw(texture, UiLayout.x(designX), UiLayout.bottom(designTop, designH),
                UiLayout.w(designW), UiLayout.w(designH));
    }

    public static void rect(SpriteBatch sb, float designX, float designTop,
                            float designW, float designH, Color color) {
        sb.setColor(color);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, UiLayout.x(designX), UiLayout.bottom(designTop, designH),
                UiLayout.w(designW), UiLayout.w(designH));
    }

    /** Draws text with its top edge at {@code designTop}, scaled to designPx. */
    public static void text(SpriteBatch sb, BitmapFont font, String value,
                            float designX, float designTop, float designPx, Color color) {
        if (font == null || value == null) {
            return;
        }
        BitmapFont.BitmapFontData data = font.getData();
        float oldX = data.scaleX;
        float oldY = data.scaleY;
        float line = data.lineHeight > 0f ? data.lineHeight : 1f;
        data.setScale(UiLayout.px(designPx) / line);
        FontHelper.renderFont(sb, font, value, UiLayout.x(designX), UiLayout.top(designTop), color);
        data.setScale(oldX, oldY);
    }

    /** Text with per-character tracking (design px). */
    public static void textTracked(SpriteBatch sb, BitmapFont font, String value,
                                   float designX, float designTop, float designPx,
                                   Color color, float tracking) {
        if (font == null || value == null) {
            return;
        }
        BitmapFont.BitmapFontData data = font.getData();
        float oldX = data.scaleX;
        float oldY = data.scaleY;
        float line = data.lineHeight > 0f ? data.lineHeight : 1f;
        data.setScale(UiLayout.px(designPx) / line);
        float x = UiLayout.x(designX);
        float y = UiLayout.top(designTop);
        float step = UiLayout.px(tracking);
        for (int i = 0; i < value.length(); i++) {
            String ch = String.valueOf(value.charAt(i));
            FontHelper.renderFont(sb, font, ch, x, y, color);
            LAYOUT.setText(font, ch);
            x += LAYOUT.width + step;
        }
        data.setScale(oldX, oldY);
    }

    /** Right-aligned text; {@code designRightX} is the design-space right edge. */
    public static void textRight(SpriteBatch sb, BitmapFont font, String value,
                                 float designRightX, float designTop, float designPx, Color color) {
        if (font == null || value == null) {
            return;
        }
        BitmapFont.BitmapFontData data = font.getData();
        float oldX = data.scaleX;
        float oldY = data.scaleY;
        float line = data.lineHeight > 0f ? data.lineHeight : 1f;
        data.setScale(UiLayout.px(designPx) / line);
        LAYOUT.setText(font, value);
        FontHelper.renderFont(sb, font, value, UiLayout.x(designRightX) - LAYOUT.width,
                UiLayout.top(designTop), color);
        data.setScale(oldX, oldY);
    }

    /** Rotated sprite around its centre (used for stamps/bubbles). */
    public static void imageRotated(SpriteBatch sb, Texture texture, float designX, float designTop,
                                    float designW, float designH, float alpha, float degrees) {
        if (texture == null) {
            return;
        }
        sb.setColor(1f, 1f, 1f, alpha);
        float w = UiLayout.w(designW);
        float h = UiLayout.w(designH);
        sb.draw(texture, UiLayout.x(designX), UiLayout.bottom(designTop, designH), w * 0.5f, h * 0.5f,
                w, h, 1f, 1f, degrees, 0, 0, texture.getWidth(), texture.getHeight(), false, false);
    }

    /** Image drawn from a source sub-rect (e.g. avatar head crop). */
    public static void imageCrop(SpriteBatch sb, Texture texture, int srcX, int srcY, int srcW, int srcH,
                                 float designX, float designTop, float designW, float designH, float alpha) {
        if (texture == null) {
            return;
        }
        sb.setColor(1f, 1f, 1f, alpha);
        sb.draw(texture, UiLayout.x(designX), UiLayout.bottom(designTop, designH),
                UiLayout.w(designW), UiLayout.w(designH),
                srcX, srcY, srcW, srcH, false, false);
    }

    /** Image anchored by its bottom edge (design bottom). */
    public static void imageBottom(SpriteBatch sb, Texture texture, float designX, float designBottom,
                                   float designW, float designH, float alpha) {
        if (texture == null) {
            return;
        }
        sb.setColor(1f, 1f, 1f, alpha);
        sb.draw(texture, UiLayout.x(designX), designBottom * UiLayout.positionScaleY(),
                UiLayout.w(designW), UiLayout.w(designH));
    }

    /** Rect anchored by its bottom edge (design bottom). */
    public static void rectBottom(SpriteBatch sb, float designX, float designBottom,
                                  float designW, float designH, Color color) {
        sb.setColor(color);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, UiLayout.x(designX),
                designBottom * UiLayout.positionScaleY(), UiLayout.w(designW), UiLayout.w(designH));
    }

    /** Full-window image, bypassing design-space mapping. */
    public static void worldImage(SpriteBatch sb, Texture texture, float alpha) {
        if (texture == null) {
            return;
        }
        sb.setColor(1f, 1f, 1f, alpha);
        sb.draw(texture, 0f, 0f, com.megacrit.cardcrawl.core.Settings.WIDTH,
                com.megacrit.cardcrawl.core.Settings.HEIGHT);
    }

    public static void worldRect(SpriteBatch sb, float x, float y, float w, float h, Color color) {
        sb.setColor(color);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y, w, h);
    }

    /** World-space line between two points (thickness in world px). */
    public static void lineWorld(SpriteBatch sb, float x1, float y1, float x2, float y2,
                                 float thickness, Color color) {
        sb.setColor(color);
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        float deg = (float) Math.toDegrees(Math.atan2(dy, dx));
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x1, y1, 0f, thickness * 0.5f,
                len, thickness, 1f, 1f, deg, 0, 0, 1, 1, false, false);
    }

    public static void reset(SpriteBatch sb) {
        sb.setColor(Color.WHITE);
    }
}
