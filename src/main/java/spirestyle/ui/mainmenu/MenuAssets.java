package spirestyle.ui.mainmenu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import spirestyle.util.StyleLog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/** Backdrop, glow, latin banner and the currently selected subject sprite set. */
public final class MenuAssets {
    private static final String ROOT = "spire-style-mainmenu";
    private static final String[] BASE = {"bg.png", "glow.png", "latin.png", "stamp.png"};

    private static Texture bg;
    private static Texture glow;
    private static Texture latin;
    private static Texture stamp;
    private static Texture figure;
    private static Texture ghost;
    private static Texture q;
    private static String subject = "chatgpt";
    private static boolean attempted;

    public static final String[] SUBJECTS = {
            "chatgpt", "claude", "deepseek", "gemini", "glm", "kimi", "qwen"
    };

    private MenuAssets() {
    }

    public static synchronized boolean ensure() {
        if (bg != null && figure != null) {
            return true;
        }
        if (attempted || Gdx.gl == null) {
            return false;
        }
        attempted = true;
        try {
            File dir = new File(ROOT);
            if (!dir.isDirectory() && !dir.mkdirs()) {
                StyleLog.warn("menu: cannot create " + dir.getAbsolutePath());
                return false;
            }
            for (String name : BASE) {
                if (!extract(dir, name)) {
                    return false;
                }
            }
            bg = load(new File(dir, "bg.png"));
            glow = load(new File(dir, "glow.png"));
            latin = load(new File(dir, "latin.png"));
            stamp = load(new File(dir, "stamp.png"));
            if (!loadSubject(dir, subject)) {
                return false;
            }
            StyleLog.info("menu assets ready: " + dir.getAbsolutePath());
            return bg != null && latin != null && figure != null;
        } catch (Throwable t) {
            StyleLog.error("menu asset init failed", t);
            return false;
        }
    }

    /** Switches the figure set; returns false if the files are unavailable. */
    public static synchronized boolean switchSubject(String name) {
        if (name == null || name.equals(subject)) {
            return true;
        }
        File dir = new File(ROOT);
        try {
            extract(dir, "char-" + name + ".png");
            extract(dir, "char-" + name + "-red.png");
            extract(dir, "char-" + name + "-q.png");
        } catch (Throwable t) {
            StyleLog.warn("menu: subject extract failed: " + name);
            return false;
        }
        Texture newFigure = load(new File(dir, "char-" + name + ".png"));
        Texture newGhost = load(new File(dir, "char-" + name + "-red.png"));
        Texture newQ = load(new File(dir, "char-" + name + "-q.png"));
        if (newFigure == null || newGhost == null || newQ == null) {
            StyleLog.warn("menu: subject unavailable: " + name);
            return false;
        }
        dispose(figure);
        dispose(ghost);
        dispose(q);
        figure = newFigure;
        ghost = newGhost;
        q = newQ;
        subject = name;
        StyleLog.info("main-menu: subject " + name);
        return true;
    }

    private static boolean loadSubject(File dir, String name) throws Exception {
        if (!extract(dir, "char-" + name + ".png")
                || !extract(dir, "char-" + name + "-red.png")
                || !extract(dir, "char-" + name + "-q.png")) {
            return false;
        }
        figure = load(new File(dir, "char-" + name + ".png"));
        ghost = load(new File(dir, "char-" + name + "-red.png"));
        q = load(new File(dir, "char-" + name + "-q.png"));
        return figure != null && ghost != null && q != null;
    }

    private static boolean extract(File dir, String name) throws Exception {
        InputStream in = MenuAssets.class.getResourceAsStream("/spire-style-mainmenu/" + name);
        if (in == null) {
            StyleLog.warn("menu: embedded resource missing: " + name);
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
            StyleLog.warn("menu: texture failed " + f.getName() + ": " + e.getMessage());
            return null;
        }
    }

    private static void dispose(Texture t) {
        if (t != null) {
            try {
                t.dispose();
            } catch (Throwable ignored) {
            }
        }
    }

    public static Texture bg() {
        return bg;
    }

    public static Texture glow() {
        return glow;
    }

    public static Texture latin() {
        return latin;
    }

    public static Texture stamp() {
        return stamp;
    }

    public static Texture figure() {
        return figure;
    }

    public static Texture ghost() {
        return ghost;
    }

    public static Texture q() {
        return q;
    }

    public static String subject() {
        return subject;
    }
}
