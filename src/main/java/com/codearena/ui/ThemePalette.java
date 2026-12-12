
package com.codearena.ui;

import com.codearena.util.Constants;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Daylight Arena color constants and bundled TTF font loader (Chapter 14).
 * Loads Space Grotesk, Inter 18pt, and JetBrains Mono from Maven resources.
 */
public final class ThemePalette {

    public static final Color PAPER = Color.web(Constants.COLOR_PAPER);
    public static final Color SURFACE = Color.web(Constants.COLOR_SURFACE);
    public static final Color LINE = Color.web(Constants.COLOR_LINE);
    public static final Color INK = Color.web(Constants.COLOR_INK);
    public static final Color MUTED = Color.web(Constants.COLOR_MUTED);
    public static final Color VIOLET = Color.web(Constants.COLOR_VIOLET);
    public static final Color VIOLET_TINT = Color.web(Constants.COLOR_VIOLET_TINT);
    public static final Color LIME = Color.web(Constants.COLOR_LIME);

    public static final Color GREEN_BG = Color.web(Constants.COLOR_GREEN_BG);
    public static final Color GREEN_FG = Color.web(Constants.COLOR_GREEN_FG);
    public static final Color RED_BG = Color.web(Constants.COLOR_RED_BG);
    public static final Color RED_FG = Color.web(Constants.COLOR_RED_FG);
    public static final Color AMBER_BG = Color.web(Constants.COLOR_AMBER_BG);
    public static final Color AMBER_FG = Color.web(Constants.COLOR_AMBER_FG);
    public static final Color BLUE_BG = Color.web(Constants.COLOR_BLUE_BG);
    public static final Color BLUE_FG = Color.web(Constants.COLOR_BLUE_FG);

    private static String headingFamily = "Space Grotesk";
    private static String bodyFamily = "Inter 18pt";
    private static String monoFamily = "JetBrains Mono";
    private static boolean fontsLoaded = false;

    private ThemePalette() {
    }

    public static void loadFonts() {
        if (fontsLoaded) {
            return;
        }
        fontsLoaded = true;

        String[] spaceFiles = {
                "/fonts/Space-Grotesk/SpaceGrotesk-Regular.ttf",
                "/fonts/Space-Grotesk/SpaceGrotesk-Medium.ttf",
                "/fonts/Space-Grotesk/SpaceGrotesk-SemiBold.ttf",
                "/fonts/Space-Grotesk/SpaceGrotesk-Bold.ttf"
        };

        for (String path : spaceFiles) {
            Font f = loadSingleFont(path);
            if (f != null) {
                headingFamily = f.getFamily();
            }
        }

        String[] interFiles = {
                "/fonts/Inter/Inter_18pt-Regular.ttf",
                "/fonts/Inter/Inter_18pt-Medium.ttf",
                "/fonts/Inter/Inter_18pt-SemiBold.ttf",
                "/fonts/Inter/Inter_18pt-Bold.ttf"
        };

        for (String path : interFiles) {
            Font f = loadSingleFont(path);
            if (f != null) {
                bodyFamily = f.getFamily();
            }
        }

        String[] monoFiles = {
                "/fonts/JetBrains-Mono/JetBrainsMono-Regular.ttf",
                "/fonts/JetBrains-Mono/JetBrainsMono-Medium.ttf",
                "/fonts/JetBrains-Mono/JetBrainsMono-SemiBold.ttf",
                "/fonts/JetBrains-Mono/JetBrainsMono-Bold.ttf"
        };

        for (String path : monoFiles) {
            Font f = loadSingleFont(path);
            if (f != null) {
                monoFamily = f.getFamily();
            }
        }
    }

    private static Font loadSingleFont(String resourcePath) {
        try (var fontStream = ThemePalette.class.getResourceAsStream(resourcePath)) {
            if (fontStream == null) {
                System.err.println("Font not found: " + resourcePath);
                return null;
            }

            return Font.loadFont(fontStream, 16);

        } catch (Exception e) {
            System.err.println("Could not load font: " + resourcePath);
            e.printStackTrace();
            return null;
        }
    }

    public static Font headingFont(double size) {
        return Font.font(headingFamily, FontWeight.BOLD, size);
    }

    public static Font bodyFont(double size) {
        return Font.font(bodyFamily, FontWeight.NORMAL, size);
    }

    public static Font bodyMedium(double size) {
        return Font.font(bodyFamily, FontWeight.MEDIUM, size);
    }

    public static Font bodyBold(double size) {
        return Font.font(bodyFamily, FontWeight.BOLD, size);
    }

    public static Font monoFont(double size) {
        return Font.font(monoFamily, FontWeight.NORMAL, size);
    }

    public static Font monoBold(double size) {
        return Font.font(monoFamily, FontWeight.BOLD, size);
    }
}
