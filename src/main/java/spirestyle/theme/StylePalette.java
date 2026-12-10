package spirestyle.theme;

import spirestyle.config.StyleConfig;
import com.badlogic.gdx.graphics.Color;

/**
 * Design tokens extracted from ArkUI's three themes. Values are reference
 * material for our own drawn overlays; no third-party art is bundled.
 */
public final class StylePalette {
    public final String id;
    public final String zh;
    public final String en;
    public final boolean light;

    public final Color primary;
    public final Color primaryBright;
    public final Color accent;
    public final Color accentSoft;

    public final Color paper;
    public final Color paperAlt;
    public final Color paperLine;

    public final Color ink;
    public final Color inkMuted;
    public final Color inkFaint;

    public final Color dark;
    public final Color darkAlt;
    public final Color panel;
    public final Color panelLine;

    public final Color gold;
    public final Color danger;
    public final Color dangerSoft;

    public final Color rarityCommon;
    public final Color rarityUncommon;
    public final Color rarityRare;

    private StylePalette(String id, String zh, String en, boolean light,
                       String primary, String primaryBright, String accent, String accentSoft,
                       String paper, String paperAlt, String paperLine,
                       String ink, String inkMuted, String inkFaint,
                       String dark, String darkAlt, String panel, String panelLine,
                       String gold, String danger, String dangerSoft,
                       String rarityCommon, String rarityUncommon, String rarityRare) {
        this.id = id;
        this.zh = zh;
        this.en = en;
        this.light = light;
        this.primary = Color.valueOf(primary);
        this.primaryBright = Color.valueOf(primaryBright);
        this.accent = Color.valueOf(accent);
        this.accentSoft = Color.valueOf(accentSoft);
        this.paper = Color.valueOf(paper);
        this.paperAlt = Color.valueOf(paperAlt);
        this.paperLine = Color.valueOf(paperLine);
        this.ink = Color.valueOf(ink);
        this.inkMuted = Color.valueOf(inkMuted);
        this.inkFaint = Color.valueOf(inkFaint);
        this.dark = Color.valueOf(dark);
        this.darkAlt = Color.valueOf(darkAlt);
        this.panel = Color.valueOf(panel);
        this.panelLine = Color.valueOf(panelLine);
        this.gold = Color.valueOf(gold);
        this.danger = Color.valueOf(danger);
        this.dangerSoft = Color.valueOf(dangerSoft);
        this.rarityCommon = Color.valueOf(rarityCommon);
        this.rarityUncommon = Color.valueOf(rarityUncommon);
        this.rarityRare = Color.valueOf(rarityRare);
    }

    public static final StylePalette SURVEY = new StylePalette(
            "survey", "白雾测绘", "SURVEY", true,
            "#0a4fd2", "#4a82ec", "#2fa8b4", "#4fb8c8",
            "#f5f6f6", "#e6eaea", "#c3cbd0",
            "#1d2126", "#5b6570", "#98a2aa",
            "#0f1318", "#0a0e13", "#11151a", "#3a434d",
            "#f5c400", "#d8343c", "#e8164e",
            "#0a4fd2", "#7a0a32", "#d0083f");

    public static final StylePalette DARKWOOD = new StylePalette(
            "blackflow", "幽暗树海", "DARKWOOD", false,
            "#2f9c8a", "#6fd6c0", "#c9a45c", "#e3c98a",
            "#ece6d6", "#c4bfae", "#3d4a43",
            "#ece6d6", "#c4bfae", "#aca898",
            "#0a0f0d", "#101814", "#2c3a33", "#3d4a43",
            "#e3c98a", "#e0353c", "#d8203a",
            "#3f8f6a", "#d0a020", "#b3202a");

    public static final StylePalette AMBER = new StylePalette(
            "rhine", "琥珀档案", "AMBER", true,
            "#ff9446", "#ffd60a", "#b8e636", "#ffd60a",
            "#faf9f6", "#e3dfd9", "#cbc6be",
            "#514c46", "#857f76", "#b9b3aa",
            "#080807", "#2a2724", "#f3f0eb", "#b9b3aa",
            "#ffd60a", "#dc2f36", "#e8164e",
            "#5f9a10", "#d0a020", "#dc2f36");

    private static final StylePalette[] ALL = {SURVEY, DARKWOOD, AMBER};

    public static StylePalette current() {
        String id = StyleConfig.theme();
        for (StylePalette palette : ALL) {
            if (palette.id.equals(id)) {
                return palette;
            }
        }
        return SURVEY;
    }

    public static StylePalette byId(String id) {
        for (StylePalette palette : ALL) {
            if (palette.id.equals(id)) {
                return palette;
            }
        }
        return SURVEY;
    }

    /** ArkUI: auto = slanted for SURVEY, square for the other two. */
    public static boolean slant() {
        String shape = StyleConfig.shape();
        if (StyleConfig.SHAPE_SLANT.equals(shape)) {
            return true;
        }
        if (StyleConfig.SHAPE_RECT.equals(shape)) {
            return false;
        }
        return "survey".equals(current().id);
    }
}
