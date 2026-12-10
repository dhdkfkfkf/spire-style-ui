package spirestyle.ui.demo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import spirestyle.util.StyleLog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads the demo PNGs that ship inside the jar. They are extracted once to
 * {@code spire-style-demo/} in the game root so Texture loading keeps working
 * without relying on Gdx.files.classpath (unreliable under ModTheSpire).
 */
public final class DemoAssets {
    private static final String ROOT = "spire-style-demo";
    private static final String[] NAMES = {"panel.png", "bg.png", "icon.png"};

    private static Texture panel;
    private static Texture bg;
    private static Texture icon;
    private static boolean attempted;

    private DemoAssets() {
    }

    /** @return true when all three textures are ready. */
    public static synchronized boolean ensure() {
        if (panel != null && bg != null && icon != null) {
            return true;
        }
        if (attempted || Gdx.gl == null) {
            return false;
        }
        attempted = true;
        try {
            File dir = new File(ROOT);
            if (!dir.isDirectory() && !dir.mkdirs()) {
                StyleLog.warn("demo: cannot create " + dir.getAbsolutePath());
                return false;
            }
            List<String> missing = new ArrayList<String>();
            for (String name : NAMES) {
                File f = new File(dir, name);
                if (!f.isFile()) {
                    missing.add(name);
                }
            }
            for (String name : missing) {
                if (!extract(dir, name)) {
                    return false;
                }
            }
            panel = load(new File(dir, "panel.png"));
            bg = load(new File(dir, "bg.png"));
            icon = load(new File(dir, "icon.png"));
            StyleLog.info("demo assets ready: " + dir.getAbsolutePath());
            return panel != null && bg != null && icon != null;
        } catch (Throwable t) {
            StyleLog.error("demo asset init failed", t);
            return false;
        }
    }

    private static boolean extract(File dir, String name) throws Exception {
        InputStream in = DemoAssets.class.getResourceAsStream("/spire-style-demo/" + name);
        if (in == null) {
            StyleLog.warn("demo: embedded resource missing: " + name);
            return false;
        }
        File out = new File(dir, name);
        FileOutputStream os = new FileOutputStream(out);
        try {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                os.write(buf, 0, n);
            }
        } finally {
            os.close();
            in.close();
        }
        return out.isFile();
    }

    private static Texture load(File f) {
        if (!f.isFile()) {
            return null;
        }
        try {
            Texture t = new Texture(Gdx.files.absolute(f.getAbsolutePath()));
            t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            return t;
        } catch (Throwable e) {
            StyleLog.warn("demo: texture failed " + f.getName() + ": " + e.getMessage());
            return null;
        }
    }

    public static Texture panel() {
        return panel;
    }

    public static Texture bg() {
        return bg;
    }

    public static Texture icon() {
        return icon;
    }

    /** Idempotent; safe to call on hot reload / shutdown. */
    public static synchronized void dispose() {
        dispose(panel);
        dispose(bg);
        dispose(icon);
        panel = null;
        bg = null;
        icon = null;
        attempted = false;
    }

    private static void dispose(Texture t) {
        if (t != null) {
            try {
                t.dispose();
            } catch (Throwable ignored) {
            }
        }
    }
}
