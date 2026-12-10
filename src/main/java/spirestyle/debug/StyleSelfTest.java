package spirestyle.debug;

import spirestyle.theme.StyleTheme;
import spirestyle.util.StyleLog;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Coverage report enabled by a spire-style-selftest.flag file in the game root. */
public final class StyleSelfTest {
    private static boolean ran;

    private StyleSelfTest() {
    }

    public static void maybeRun() {
        if (ran) {
            return;
        }
        if (!new File("spire-style-selftest.flag").isFile()) {
            return;
        }
        ran = true;
        run();
    }

    public static void run() {
        String root = StyleTheme.root();
        List<String> known = knownPaths();
        if (known.isEmpty()) {
            StyleLog.warn("selftest: image-paths.txt missing from jar");
            return;
        }
        List<String> covered = new ArrayList<String>();
        List<String> missing = new ArrayList<String>();
        for (String path : known) {
            if (StyleTheme.hasOverride(path)) {
                covered.add(path);
            } else {
                missing.add(path);
            }
        }
        Collections.sort(covered);
        Collections.sort(missing);
        int pct = (int) Math.round(covered.size() * 100.0 / known.size());
        StyleLog.info("selftest coverage: " + covered.size() + "/" + known.size() + " (" + pct + "%)");
        if (root == null) {
            StyleLog.warn("selftest: no theme root, report not written");
            return;
        }
        File report = new File(root, "coverage.txt");
        Writer writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(report), "UTF-8");
            writer.write("# spire-style coverage: " + covered.size() + "/" + known.size() + " (" + pct + "%)\n");
            writer.write("# theme: " + StyleTheme.summary() + "\n\n");
            writer.write("## covered\n");
            for (String path : covered) {
                writer.write(path);
                writer.write('\n');
            }
            writer.write("\n## missing\n");
            for (String path : missing) {
                writer.write(path);
                writer.write('\n');
            }
            StyleLog.info("selftest report: " + report.getAbsolutePath());
        } catch (Throwable t) {
            StyleLog.warn("selftest report failed: " + t.getMessage());
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static List<String> knownPaths() {
        List<String> out = new ArrayList<String>();
        InputStream in = null;
        BufferedReader reader = null;
        try {
            in = StyleSelfTest.class.getResourceAsStream("/spire-style/image-paths.txt");
            if (in == null) {
                return out;
            }
            reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    out.add(line);
                }
            }
        } catch (Throwable t) {
            StyleLog.warn("selftest path list failed: " + t.getMessage());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Throwable ignored) {
                }
            }
        }
        return out;
    }
}
