package spirestyle.theme;

import spirestyle.config.StyleConfig;
import spirestyle.config.StyleModules;
import spirestyle.util.StyleLog;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;

import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * External theme pack. Assets mirror the game's internal paths:
 * images/ui/topPanel/bar.png -> <themeRoot>/images/ui/topPanel/bar.png
 *
 * Missing files fall back to the vanilla texture, so a theme can cover only
 * the screens it is ready for.
 */
public final class StyleTheme {
    private static final Map<String, Texture> CACHE = new HashMap<String, Texture>();
    private static final Set<String> MISSING = new HashSet<String>();

    private static String root;
    private static ThemeManifest manifest;
    private static boolean resolved;
    private static boolean embedded;
    private static int overrides;

    private StyleTheme() {
    }

    public static synchronized void reset() {
        CACHE.clear();
        MISSING.clear();
        root = null;
        manifest = null;
        resolved = false;
        embedded = false;
        overrides = 0;
    }

    public static synchronized boolean available() {
        resolve();
        return root != null;
    }

    public static synchronized String root() {
        resolve();
        return root;
    }

    public static synchronized ThemeManifest manifest() {
        resolve();
        return manifest;
    }

    public static synchronized int overrideCount() {
        return overrides;
    }

    /** Paths the theme actually provides, for the self-test report. */
    public static synchronized Set<String> coveredPaths() {
        Set<String> out = new HashSet<String>();
        if (root == null) {
            return out;
        }
        File base = new File(root);
        for (String p : CACHE.keySet()) {
            out.add(p);
        }
        for (String p : MISSING) {
            if (new File(base, p).isFile()) {
                out.add(p);
            }
        }
        return out;
    }

    /**
     * @return a themed texture, or null when the theme has no replacement and
     *         the vanilla loader should run.
     */
    private static Boolean inRun;

    /** In-run skin is opt-in; default keeps every in-run screen vanilla. */
    private static boolean inRunEnabled() {
        if (inRun == null) {
            inRun = new java.io.File("spire-style-inrun.flag").isFile();
        }
        return inRun;
    }

    private static boolean isMenuAsset(String rel) {
        return rel.startsWith("images/ui/title_logo/") || rel.startsWith("images/ui/mainMenu/");
    }

    public static synchronized Texture override(String gamePath, boolean linear) {
        resolve();
        if (gamePath != null) {
            String probe = normalize(gamePath);
            if (!inRunEnabled() && !isMenuAsset(probe)) {
                return null;
            }
        }
        if (root == null || gamePath == null || gamePath.isEmpty()) {
            return null;
        }
        String rel = normalize(gamePath);
        if (!allowed(rel)) {
            StyleLog.debug("path blocked by module switch: " + rel);
            return null;
        }
        Texture cached = CACHE.get(rel);
        if (cached != null) {
            return cached;
        }
        if (MISSING.contains(rel)) {
            return null;
        }
        File file = new File(root, rel);
        if (!file.isFile()) {
            StyleLog.debug("theme miss: " + rel);
            MISSING.add(rel);
            return null;
        }
        try {
            if (Gdx.gl == null) {
                return null;
            }
            Texture texture = new Texture(Gdx.files.absolute(file.getAbsolutePath()));
            Texture.TextureFilter filter = linear
                    ? Texture.TextureFilter.Linear
                    : Texture.TextureFilter.Nearest;
            texture.setFilter(filter, filter);
            CACHE.put(rel, texture);
            overrides++;
            StyleLog.debug("override " + rel + " -> " + file.getAbsolutePath());
            return texture;
        } catch (Throwable t) {
            MISSING.add(rel);
            StyleLog.warn("failed to load " + rel + ": " + t.getMessage());
            return null;
        }
    }

    /** File existence only; does not create a GPU texture. */
    public static synchronized boolean hasOverride(String gamePath) {
        resolve();
        if (root == null || gamePath == null) {
            return false;
        }
        String rel = normalize(gamePath);
        if (!allowed(rel)) {
            return false;
        }
        if (CACHE.containsKey(rel)) {
            return true;
        }
        return new File(root, rel).isFile();
    }

    /** Module switches gate a path before any theme file is touched. */
    private static boolean allowed(String rel) {
        return StyleConfig.moduleEnabled(StyleModules.forPath(rel));
    }

    public static synchronized String summary() {
        resolve();
        if (root == null) {
            return "theme disabled or not found";
        }
        String name = manifest == null ? "(no manifest)" : manifest.describe();
        return name + " root=" + root + (embedded ? " embedded" : "") + " loaded=" + overrides;
    }

    private static String normalize(String path) {
        String p = path.replace('\\', '/');
        while (p.startsWith("/")) {
            p = p.substring(1);
        }
        if (p.startsWith("assets/")) {
            p = p.substring("assets/".length());
        }
        if (p.startsWith("./")) {
            p = p.substring(2);
        }
        return p;
    }

    private static void resolve() {
        if (resolved) {
            return;
        }
        resolved = true;
        if (!StyleConfig.enabled()) {
            StyleLog.info("theme disabled by config");
            return;
        }
        String configured = StyleConfig.themePath();
        String[] candidates = {
                configured,
                "mods/" + configured,
                "mods/" + StyleConfig.MOD_ID + "/" + configured
        };
        for (String candidate : candidates) {
            File dir = new File(candidate);
            StyleLog.info("theme candidate: " + dir.getAbsolutePath() + " exists=" + dir.isDirectory());
            if (isThemeDir(dir)) {
                adopt(dir);
                StyleLog.info("theme: " + summary());
                return;
            }
        }
        String extracted = extractEmbeddedTheme();
        if (extracted != null) {
            adopt(new File(extracted));
            embedded = true;
            StyleLog.info("theme: " + summary());
            return;
        }
        StyleLog.info("no theme pack found; vanilla textures stay in place");
    }

    private static boolean isThemeDir(File dir) {
        if (dir == null || !dir.isDirectory()) {
            return false;
        }
        return new File(dir, "theme.properties").isFile()
                || new File(dir, "images").isDirectory();
    }

    private static void adopt(File dir) {
        root = dir.getAbsolutePath();
        manifest = ThemeManifest.read(dir);
    }

    /**
     * Local fat-jar fallback: an embedded theme is extracted once so Texture
     * file loading keeps working unchanged.
     */
    private static String extractEmbeddedTheme() {
        try {
            java.io.InputStream manifestStream = StyleTheme.class.getResourceAsStream("/spire-style-theme/theme-manifest.txt");
            if (manifestStream == null) {
                StyleLog.warn("embedded theme manifest missing from jar");
                return null;
            }
            java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(manifestStream, "UTF-8"));
            java.util.List<String> files = new java.util.ArrayList<String>();
            String line;
            while ((line = reader.readLine()) != null) {
                String rel = line.trim();
                if (!rel.isEmpty() && !"theme-manifest.txt".equals(rel)) {
                    files.add(rel);
                }
            }
            reader.close();
            File dir = new File("spire-style-theme-embedded");
            if (!dir.isDirectory() && !dir.mkdirs()) {
                StyleLog.warn("embedded theme dir cannot be created");
                return null;
            }
            int copied = 0;
            for (String rel : files) {
                java.io.InputStream src = StyleTheme.class.getResourceAsStream("/spire-style-theme/" + rel);
                if (src == null) {
                    StyleLog.warn("embedded theme file missing: " + rel);
                    continue;
                }
                File dst = new File(dir, rel);
                File parent = dst.getParentFile();
                if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                    src.close();
                    continue;
                }
                java.io.FileOutputStream out = new java.io.FileOutputStream(dst);
                byte[] buf = new byte[8192];
                int n;
                while ((n = src.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
                out.close();
                src.close();
                copied++;
            }
            StyleLog.info("embedded theme extracted: " + copied + " files -> " + dir.getAbsolutePath());
            return isThemeDir(dir) ? dir.getAbsolutePath() : null;
        } catch (Throwable t) {
            StyleLog.error("embedded theme extraction failed", t);
            return null;
        }
    }
}