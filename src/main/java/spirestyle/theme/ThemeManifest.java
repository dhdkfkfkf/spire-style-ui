package spirestyle.theme;

import spirestyle.util.StyleLog;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Properties;

/** theme.properties in the theme root. All fields are optional. */
public final class ThemeManifest {
    public final String id;
    public final String name;
    public final String version;
    public final String author;
    public final String gameVersion;

    private ThemeManifest(Properties p) {
        id = p.getProperty("id", "unnamed");
        name = p.getProperty("name", id);
        version = p.getProperty("version", "0");
        author = p.getProperty("author", "unknown");
        gameVersion = p.getProperty("gameVersion", "");
    }

    public static ThemeManifest read(File dir) {
        File f = new File(dir, "theme.properties");
        if (!f.isFile()) {
            return null;
        }
        Properties p = new Properties();
        Reader reader = null;
        try {
            reader = new InputStreamReader(new FileInputStream(f), "UTF-8");
            p.load(reader);
            return new ThemeManifest(p);
        } catch (Throwable t) {
            StyleLog.warn("theme.properties unreadable: " + t.getMessage());
            return null;
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public String describe() {
        return name + " v" + version + " (" + id + ", by " + author + ")";
    }
}
