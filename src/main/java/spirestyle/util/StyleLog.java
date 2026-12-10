package spirestyle.util;

import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Minimal logger: stdout for the MTS console plus spire-style.log in the game root. */
public final class StyleLog {
    private static final String PREFIX = "[spire-style] ";
    private static final String FILE = "spire-style.log";
    private static final SimpleDateFormat STAMP = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss ");

    private StyleLog() {
    }

    public static void info(String message) {
        line("INFO", message);
    }

    public static void debug(String message) {
        if (spirestyle.config.StyleConfig.debug()) {
            line("DEBUG", message);
        }
    }

    public static void warn(String message) {
        line("WARN", message);
    }

    public static void error(String message, Throwable t) {
        line("ERROR", message);
        if (t != null) {
            t.printStackTrace(System.out);
            write(t.toString());
        }
    }

    private static void line(String level, String message) {
        String text = PREFIX + level + " " + message;
        System.out.println(text);
        write(text);
    }

    private static synchronized void write(String text) {
        Writer writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(FILE, true), "UTF-8");
            writer.write(STAMP.format(new Date()));
            writer.write(text);
            writer.write('\n');
        } catch (Throwable ignored) {
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
