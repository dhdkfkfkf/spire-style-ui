package spirestyle.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import spirestyle.util.StyleLog;

/**
 * Generates menu fonts from the game's own CJK font at the sizes the design
 * needs. The built-in BitmapFonts are ~20-30px and blur badly when scaled up,
 * which is why the menu drew its own.
 *
 * Incremental generation keeps memory low: glyphs are rasterised on demand.
 */
public final class MenuFonts {
    private static FreeTypeFontGenerator generator;
    private static BitmapFont title;
    private static BitmapFont latin;
    private static BitmapFont body;
    private static BitmapFont small;
    private static BitmapFont tiny;
    private static boolean attempted;

    private MenuFonts() {
    }

    public static synchronized boolean ensure() {
        if (body != null && title != null) {
            return true;
        }
        if (attempted) {
            return false;
        }
        attempted = true;
        try {
            generator = new FreeTypeFontGenerator(Gdx.files.internal("font/zhs/NotoSansMonoCJKsc-Regular.otf"));
            title = generate(168);
            latin = generate(54);
            body = generate(28);
            small = generate(20);
            tiny = generate(14);
            StyleLog.info("menu fonts ready (freetype)");
            return true;
        } catch (Throwable t) {
            StyleLog.error("menu font init failed", t);
            return false;
        }
    }

    private static BitmapFont generate(int size) {
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = size;
        p.incremental = true;
        p.minFilter = Texture.TextureFilter.Linear;
        p.magFilter = Texture.TextureFilter.Linear;
        return generator.generateFont(p);
    }

    public static BitmapFont title() {
        return title;
    }

    public static BitmapFont latin() {
        return latin;
    }

    public static BitmapFont body() {
        return body;
    }

    public static BitmapFont small() {
        return small;
    }

    public static BitmapFont tiny() {
        return tiny;
    }
}
