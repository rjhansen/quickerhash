package engineering.hansen;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.io.IOException;
import java.util.Properties;

public class AllTabs {
    private static Font baseFont;
    private static String version;

    /**
     * The application version, as set in build.gradle.kts. Gradle writes it
     * into /version.properties at build time.
     */
    public static String getVersion() {
        if (version == null) {
            version = loadVersion();
        }
        return version;
    }

    private static String loadVersion() {
        try (var in = AllTabs.class.getResourceAsStream("/version.properties")) {
            if (in == null) return "unknown";
            var props = new Properties();
            props.load(in);
            return props.getProperty("version", "unknown");
        } catch (IOException e) {
            return "unknown";
        }
    }

    public static Font getMonospaceFont(float pointSize) {
        if (baseFont == null) {
            baseFont = loadBaseFont();
        }
        return baseFont.deriveFont(pointSize);
    }

    private static Font loadBaseFont() {
        try {
            var fontFile = AllTabs.class.getResource("/fonts/JetBrainsMono-Regular.ttf");
            assert fontFile != null;
            return Font.createFont(Font.TRUETYPE_FONT, fontFile.openStream());
        } catch (IOException | FontFormatException e) {
            return new Font(Font.MONOSPACED, Font.PLAIN, 12);
        }
    }

    private static final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();

    public static String formatHash(byte[] bytes) {
        var out = new StringBuilder(bytes.length * 2 + bytes.length / 4);
        int hexIndex = 0;
        for (byte b : bytes) {
            for (int shift = 4; shift >= 0; shift -= 4) {
                if (hexIndex > 0 && hexIndex % 8 == 0) out.append(' ');
                out.append(HEX_DIGITS[(b >> shift) & 0xF]);
                hexIndex++;
            }
        }
        return out.toString();
    }

    public static int percentComplete(long bytesRead, long totalBytes) {
        return (int) (100.0 * ((float) bytesRead / (float) totalBytes));
    }

    /**
     * A DocumentFilter that silently drops any character that isn't a hex digit
     * (case-insensitive) or a space, instead of rejecting the whole edit.
     */
    public static DocumentFilter hexOrSpaceFilter() {
        return new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr) throws BadLocationException {
                super.insertString(fb, offset, keepHexAndSpaces(text), attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                super.replace(fb, offset, length, keepHexAndSpaces(text), attrs);
            }
        };
    }

    private static String keepHexAndSpaces(String text) {
        var kept = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.digit(c, 16) != -1 || c == ' ') kept.append(c);
        }
        return kept.toString();
    }
}
