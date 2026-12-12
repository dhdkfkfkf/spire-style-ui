package spirestyle.config;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import spirestyle.util.StyleLog;

import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

/**
 * Persisted settings under AppData/Local/ModTheSpire/spirestyle/spire-style-settings.properties.
 * Mirrors the UI layer's [modules] + [display] sections.
 */
public final class StyleConfig {
    public static final String MOD_ID = "spirestyle";
    public static final String FILE = "spire-style-settings";
    public static final String DEFAULT_THEME = "spire-style-theme";

    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_THEME_PATH = "themePath";
    private static final String KEY_DEBUG = "debug";
    private static final String KEY_ALPHA = "overlayAlpha";
    private static final String KEY_BLUEPRINT = "blueprintAnim";
    private static final String KEY_SCANLINE = "scanline";

    private static final String KEY_THEME = "theme";
    private static final String KEY_SHAPE = "shape";
    private static final String KEY_LAYOUT = "layout";
    private static final String KEY_BANNER = "bannerPos";
    private static final String KEY_BRIGHTNESS = "brightness";
    private static final String KEY_UI_STYLE = "uiStyle";

    public static final String STYLE_ARCHIVE = "archive";
    public static final String STYLE_EDGE = "edge";

    public static final String SHAPE_AUTO = "auto";
    public static final String SHAPE_SLANT = "slant";
    public static final String SHAPE_RECT = "rect";

    private static SpireConfig config;
    private static boolean enabled = true;
    private static String themePath = DEFAULT_THEME;
    private static boolean debug;
    private static float overlayAlpha = 0.85f;
    private static boolean blueprintAnim = true;
    private static boolean scanline = true;

    private static String theme = "survey";
    private static String shape = SHAPE_AUTO;
    private static String layout = "standard";
    private static String bannerPos = "middle";
    private static float brightness = 1f;
    private static String uiStyle = STYLE_ARCHIVE;

    private static final Map<StyleModules, Boolean> MODULES = new EnumMap<StyleModules, Boolean>(StyleModules.class);

    static {
        for (StyleModules module : StyleModules.values()) {
            MODULES.put(module, Boolean.TRUE);
        }
    }

    private StyleConfig() {
    }

    public static synchronized void load() {
        try {
            Properties defaults = new Properties();
            defaults.setProperty(KEY_ENABLED, "true");
            defaults.setProperty(KEY_THEME_PATH, DEFAULT_THEME);
            defaults.setProperty(KEY_DEBUG, "false");
            defaults.setProperty(KEY_ALPHA, "0.85");
            defaults.setProperty(KEY_BLUEPRINT, "true");
            defaults.setProperty(KEY_SCANLINE, "true");
            defaults.setProperty(KEY_THEME, "survey");
            defaults.setProperty(KEY_SHAPE, SHAPE_AUTO);
            defaults.setProperty(KEY_LAYOUT, "standard");
            defaults.setProperty(KEY_BANNER, "middle");
            defaults.setProperty(KEY_BRIGHTNESS, "1.0");
            defaults.setProperty(KEY_UI_STYLE, STYLE_ARCHIVE);
            for (StyleModules module : StyleModules.values()) {
                defaults.setProperty(moduleKey(module), "true");
            }

            config = new SpireConfig(MOD_ID, FILE, defaults);
            config.load();
            enabled = config.getBool(KEY_ENABLED);
            themePath = config.getString(KEY_THEME_PATH);
            debug = config.getBool(KEY_DEBUG);
            overlayAlpha = config.getFloat(KEY_ALPHA);
            blueprintAnim = config.getBool(KEY_BLUEPRINT);
            scanline = config.getBool(KEY_SCANLINE);
            theme = config.getString(KEY_THEME);
            shape = config.getString(KEY_SHAPE);
            layout = config.getString(KEY_LAYOUT);
            bannerPos = config.getString(KEY_BANNER);
            brightness = config.getFloat(KEY_BRIGHTNESS);
            uiStyle = config.getString(KEY_UI_STYLE);
            for (StyleModules module : StyleModules.values()) {
                MODULES.put(module, config.getBool(moduleKey(module)));
            }
            StyleLog.info("config loaded: enabled=" + enabled + " theme=" + theme
                    + " themePath=" + themePath + " uiStyle=" + uiStyle() + " debug=" + debug);
        } catch (Throwable t) {
            StyleLog.error("config load failed; using defaults", t);
            config = null;
        }
    }

    private static String moduleKey(StyleModules module) {
        return "module." + module.key;
    }

    public static boolean enabled() {
        return enabled;
    }

    public static String themePath() {
        return themePath == null || themePath.trim().isEmpty() ? DEFAULT_THEME : themePath.trim();
    }

    public static boolean debug() {
        return debug;
    }

    public static float overlayAlpha() {
        return overlayAlpha;
    }

    public static boolean blueprintAnim() {
        return blueprintAnim;
    }

    public static boolean scanline() {
        return scanline;
    }

    public static String theme() {
        return theme == null ? "survey" : theme;
    }

    public static String shape() {
        return shape == null ? SHAPE_AUTO : shape;
    }

    public static String layout() {
        return layout == null ? "standard" : layout;
    }

    public static String bannerPos() {
        return bannerPos == null ? "middle" : bannerPos;
    }

    public static float brightness() {
        return brightness;
    }

    /** archive = current H1 dossier look; edge = optional cut-corner industrial layer. */
    public static String uiStyle() {
        return STYLE_EDGE.equalsIgnoreCase(uiStyle) ? STYLE_EDGE : STYLE_ARCHIVE;
    }

    /** Null module means "general UI", which has no switch and stays themed. */
    public static boolean moduleEnabled(StyleModules module) {
        if (module == null) {
            return true;
        }
        if (module == StyleModules.CARD_FRAMES && !moduleEnabled(StyleModules.CARDS_RELICS)) {
            return false;
        }
        if (module == StyleModules.CHAR_SELECT && !moduleEnabled(StyleModules.MENUS)) {
            return false;
        }
        Boolean value = MODULES.get(module);
        return value == null || value;
    }

    public static synchronized void setEnabled(boolean value) {
        enabled = value;
        if (config != null) {
            config.setBool(KEY_ENABLED, value);
            saveQuietly();
        }
    }

    public static synchronized void setThemePath(String value) {
        themePath = value;
        if (config != null) {
            config.setString(KEY_THEME_PATH, value);
            saveQuietly();
        }
    }

    public static synchronized void setDebug(boolean value) {
        debug = value;
        if (config != null) {
            config.setBool(KEY_DEBUG, value);
            saveQuietly();
        }
    }

    public static synchronized void setTheme(String value) {
        theme = value;
        if (config != null) {
            config.setString(KEY_THEME, value);
            saveQuietly();
        }
    }

    public static synchronized void setShape(String value) {
        shape = value;
        if (config != null) {
            config.setString(KEY_SHAPE, value);
            saveQuietly();
        }
    }

    public static synchronized void setUiStyle(String value) {
        uiStyle = STYLE_EDGE.equalsIgnoreCase(value) ? STYLE_EDGE : STYLE_ARCHIVE;
        if (config != null) {
            config.setString(KEY_UI_STYLE, uiStyle);
            saveQuietly();
        }
    }

    public static synchronized void setModuleEnabled(StyleModules module, boolean value) {
        MODULES.put(module, value);
        if (config != null) {
            config.setBool(moduleKey(module), value);
            saveQuietly();
        }
    }

    private static void saveQuietly() {
        try {
            config.save();
        } catch (Throwable t) {
            StyleLog.warn("config save failed: " + t.getMessage());
        }
    }
}
