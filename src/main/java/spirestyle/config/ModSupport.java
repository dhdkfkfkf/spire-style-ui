package spirestyle.config;

import java.io.File;

/**
 * Detects mods whose UI lives inside the screens we would otherwise take over.
 * In compat mode those screens fall back to vanilla rendering so both mods keep
 * working; the main menu skin stays.
 */
public final class ModSupport {
    private static Boolean compat;

    private ModSupport() {
    }

    public static boolean compatMode() {
        if (compat == null) {
            compat = new File("mods/spire-pilot.jar").isFile()
                    || new File("mods/inruncompendium.jar").isFile()
                    || new File("spire-style-compat.flag").isFile();
            if (compat) {
                spirestyle.util.StyleLog.info("compat mode: in-run screen takeovers disabled "
                        + "(spire-pilot / inruncompendium detected)");
            }
        }
        return compat;
    }
}
