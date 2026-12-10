package spirestyle.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import spirestyle.util.StyleLog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** ArkUI glyph masks recoloured as white icons, loaded on demand. */
public final class UiIcons {
    private static final String ROOT = "spire-style-icons";
    private static final Map<String, Texture> CACHE = new HashMap<String, Texture>();

    private UiIcons() {
    }

    public static synchronized Texture get(String name) {
        if (CACHE.containsKey(name)) {
            return CACHE.get(name);
        }
        Texture texture = null;
        try {
            if (Gdx.gl != null) {
                File dir = new File(ROOT);
                if (!dir.isDirectory()) {
                    dir.mkdirs();
                }
                File out = new File(dir, name + ".png");
                if (!out.isFile()) {
                    InputStream in = UiIcons.class.getResourceAsStream("/spire-style-icons/" + name + ".png");
                    if (in != null) {
                        FileOutputStream os = new FileOutputStream(out);
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            os.write(buf, 0, n);
                        }
                        os.close();
                        in.close();
                    }
                }
                if (out.isFile()) {
                    texture = new Texture(Gdx.files.absolute(out.getAbsolutePath()));
                    texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                }
            }
        } catch (Throwable t) {
            StyleLog.warn("icon load failed: " + name);
        }
        CACHE.put(name, texture);
        return texture;
    }
}
