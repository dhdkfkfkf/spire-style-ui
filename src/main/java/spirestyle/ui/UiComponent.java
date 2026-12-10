package spirestyle.ui;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.input.InputHelper;

/**
 * Base widget. Bounds are authored in design space (top-left origin) and mapped
 * through UiLayout. The hitbox mirrors the same rectangle.
 *
 * Click contract (verified against vanilla MenuButton/ConfirmButton):
 * Hitbox.update() only consumes clickStarted and never clears clicked, so this
 * class sets clickStarted on press and clears clicked after dispatch.
 */
public abstract class UiComponent {
    private float designX;
    private float designTop;
    private float designW;
    private float designH;

    public boolean visible = true;
    public boolean enabled = true;
    public int z;

    protected final Hitbox hitbox = new Hitbox(0f, 0f, 1f, 1f);

    private float lastScale = -1f;
    private float lastX;
    private float lastY;
    private float lastW;
    private float lastH;

    public void setBounds(float x, float top, float w, float h) {
        designX = x;
        designTop = top;
        designW = w;
        designH = h;
    }

    public void update(float dt) {
        if (!visible || !enabled) {
            hitbox.unhover();
            hitbox.clickStarted = false;
            hitbox.clicked = false;
            return;
        }
        syncHitbox();
        hitbox.update();
        if (InputHelper.justClickedLeft && hitbox.hovered) {
            hitbox.clickStarted = true;
        }
        if (hitbox.clicked) {
            hitbox.clicked = false;
            onClick();
        }
    }

    public abstract void render(SpriteBatch sb);

    protected void onClick() {
    }

    public boolean hovered() {
        return hitbox.hovered;
    }

    public boolean pressed() {
        return hitbox.clickStarted && hitbox.hovered;
    }

    protected float designX() {
        return designX;
    }

    protected float designTop() {
        return designTop;
    }

    protected float designW() {
        return designW;
    }

    protected float designH() {
        return designH;
    }

    /** Keeps the hitbox on the drawn rect; move() takes the centre, not the corner. */
    private void syncHitbox() {
        float x = UiLayout.x(designX);
        float y = UiLayout.bottom(designTop, designH);
        float w = UiLayout.w(designW);
        float h = UiLayout.w(designH);
        float s = UiLayout.scale();
        if (s != lastScale || x != lastX || y != lastY || w != lastW || h != lastH) {
            hitbox.resize(w, h);
            hitbox.move(x + w * 0.5f, y + h * 0.5f);
            lastScale = s;
            lastX = x;
            lastY = y;
            lastW = w;
            lastH = h;
        }
    }
}
