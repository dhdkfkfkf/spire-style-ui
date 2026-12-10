package spirestyle.ui;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import java.util.ArrayList;
import java.util.List;

/**
 * Page registry. Pages can coexist (main menu + dev probe); later registrations
 * draw on top. update/render order matches registration order.
 */
public final class UiManager {
    private static final List<UiPage> PAGES = new ArrayList<UiPage>();

    private UiManager() {
    }

    public static void show(UiPage page) {
        if (page != null && !PAGES.contains(page)) {
            PAGES.add(page);
            page.onEnter();
        }
    }

    public static void hide(UiPage page) {
        if (page != null && PAGES.remove(page)) {
            page.onExit();
        }
    }

    public static boolean isShown(UiPage page) {
        return PAGES.contains(page);
    }

    public static void update(float dt) {
        for (int i = 0; i < PAGES.size(); i++) {
            PAGES.get(i).update(dt);
        }
    }

    public static void render(SpriteBatch sb) {
        // insertion-order stable sort by z (tiny list, no comparator allocation)
        for (int i = 1; i < PAGES.size(); i++) {
            UiPage page = PAGES.get(i);
            int j = i - 1;
            while (j >= 0 && PAGES.get(j).z > page.z) {
                PAGES.set(j + 1, PAGES.get(j));
                j--;
            }
            PAGES.set(j + 1, page);
        }
        for (int i = 0; i < PAGES.size(); i++) {
            PAGES.get(i).render(sb);
        }
        if (!PAGES.isEmpty()) {
            UiRenderer.reset(sb);
        }
    }
}
