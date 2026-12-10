package spirestyle.ui;

import com.megacrit.cardcrawl.core.Settings;

/**
 * Design-space mapping. All UI is authored at 1920x1080 with a top-left
 * origin; the game world is 0..Settings.WIDTH x 0..Settings.HEIGHT with a
 * bottom-left origin. Everything is uniformly scaled and centered so 16:10
 * does not stretch.
 */
public final class UiLayout {
    private UiLayout() {
    }

    public static float scale() {
        float sx = Settings.WIDTH / 1920f;
        float sy = Settings.HEIGHT / 1080f;
        return Math.min(sx, sy);
    }

    public static float originX() {
        return (Settings.WIDTH - 1920f * scale()) * 0.5f;
    }

    /** Positions fill the window height (avoids empty bands on 4:3 / 16:10). */
    public static float positionScaleY() {
        return Settings.HEIGHT / 1080f;
    }

    public static float originY() {
        return 0f;
    }

    public static float x(float designX) {
        return originX() + designX * scale();
    }

    public static float w(float designW) {
        return designW * scale();
    }

    /** World Y of the bottom edge of a top-left authored rect. */
    public static float bottom(float designTop, float designH) {
        return (1080f - designTop) * positionScaleY() - designH * scale();
    }

    /** World Y of a design top edge (text draws from its top). */
    public static float top(float designTop) {
        return (1080f - designTop) * positionScaleY();
    }

    public static float px(float designPx) {
        return designPx * scale();
    }
}
