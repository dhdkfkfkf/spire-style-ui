package spirestyle.ui;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.ArrayList;
import java.util.List;

/** One screen's widget tree plus its animation clock. */
public abstract class UiPage {
    /** Lower draws first. */
    public int z;

    private final List<UiComponent> components = new ArrayList<UiComponent>();

    protected final <T extends UiComponent> T add(T component) {
        components.add(component);
        return component;
    }

    public void update(float dt) {
        for (int i = 0; i < components.size(); i++) {
            components.get(i).update(dt);
        }
        onUpdate(dt);
    }

    public void render(SpriteBatch sb) {
        for (int i = 0; i < components.size(); i++) {
            components.get(i).render(sb);
        }
        onRender(sb);
    }

    protected void onUpdate(float dt) {
    }

    protected void onRender(SpriteBatch sb) {
    }

    /** Called once when the page becomes the active page. */
    public void onEnter() {
    }

    public void onExit() {
    }
}
