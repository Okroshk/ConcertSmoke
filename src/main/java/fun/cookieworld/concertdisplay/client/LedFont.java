package fun.cookieworld.concertdisplay.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import fun.cookieworld.concertdisplay.ScreenData;
import org.apache.logging.log4j.LogManager;

/**
 * Dot-matrix font, 40 dots high. To add a font, put name.txt into assets/concertdisplay/led_fonts
 * and add the name to ScreenData.FONTS.
 */
final class LedFont {
    static final int ROWS = 40;
    private static final int SPACE = 8;
    private static final int GAP = 3;
    private static final Map<String, LedFont> CACHE = new HashMap<>();

    private final Map<Integer, Glyph> glyphs = new HashMap<>();

    private static final class Glyph {
        final int width;
        /** Horizontal runs of lit dots as x, y, length. */
        final List<int[]> runs = new ArrayList<>();

        Glyph(int width) {
            this.width = width;
        }
    }

    interface RunConsumer {
        void accept(int x, int y, int length);
    }

    static LedFont get(int index) {
        return CACHE.computeIfAbsent(ScreenData.FONTS[index], LedFont::new);
    }

    private LedFont(String name) {
        String path = "/assets/concertdisplay/led_fonts/" + name + ".txt";
        try (InputStream in = LedFont.class.getResourceAsStream(path);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.US_ASCII))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(" ");
                Glyph glyph = new Glyph(Integer.parseInt(parts[1]));
                for (int y = 0; y < ROWS; y++) {
                    long mask = Long.parseLong(parts[2 + y], 16);
                    for (int x = 0; x < glyph.width; x++) {
                        if ((mask >> x & 1) != 0) {
                            int start = x;
                            while (x + 1 < glyph.width && (mask >> (x + 1) & 1) != 0) {
                                x++;
                            }
                            glyph.runs.add(new int[] {start, y, x - start + 1});
                        }
                    }
                }
                glyphs.put(Integer.parseInt(parts[0]), glyph);
            }
        } catch (IOException | RuntimeException e) {
            LogManager.getLogger().error("Cannot load LED font {}", path, e);
        }
    }

    private Glyph glyph(char c) {
        Glyph glyph = glyphs.get((int) c);
        if (glyph == null) {
            glyph = glyphs.get((int) Character.toUpperCase(c));
        }
        // The condensed font has capitals only; unknown symbols become a question mark.
        return glyph != null ? glyph : glyphs.get((int) '?');
    }

    /** Use "|" in the text to start a new line. */
    static String[] lines(String text) {
        return text.split("\\|", -1);
    }

    int width(String line) {
        int width = 0;
        for (char c : line.toCharArray()) {
            Glyph glyph = c == ' ' ? null : glyph(c);
            width += (glyph == null ? SPACE : glyph.width) + GAP;
        }
        return Math.max(0, width - GAP);
    }

    int widest(String[] lines) {
        int width = 1;
        for (String line : lines) {
            width = Math.max(width, width(line));
        }
        return width;
    }

    void forEachRun(String line, RunConsumer consumer) {
        int cursor = 0;
        for (char c : line.toCharArray()) {
            Glyph glyph = c == ' ' ? null : glyph(c);
            if (glyph != null) {
                for (int[] run : glyph.runs) {
                    consumer.accept(cursor + run[0], run[1], run[2]);
                }
            }
            cursor += (glyph == null ? SPACE : glyph.width) + GAP;
        }
    }
}
