package org.zaproxy.zap.utils;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.util.EnumMap;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.text.StyleContext;

public class FontUtils {

    public static enum Size {
        smallest,
        much_smaller,
        smaller,
        standard,
        larger,
        much_larger,
        huge
    }

    public static enum FontType {
        general,
        workPanels
    }

    private static float scale = -1;
    private static EnumMap<FontType, Font> defaultFonts = new EnumMap<>(FontType.class);
    private static EnumMap<FontType, Boolean> defaultFontSets = new EnumMap<>(FontType.class);

    private static Font systemDefaultFont;
    private static Font quicksandBoldFont;

    public static Font getSystemDefaultFont() {
        if (systemDefaultFont == null) {
            systemDefaultFont = (Font) UIManager.getLookAndFeelDefaults().get("defaultFont");

            if (systemDefaultFont == null) {
                systemDefaultFont = new JLabel("").getFont();
            }
        }

        return systemDefaultFont;
    }

    public static Font getQuicksandBoldFont() {
        if (quicksandBoldFont == null) {
            try {
                quicksandBoldFont =
                        Font.createFont(
                                Font.TRUETYPE_FONT,
                                FontUtils.class.getResourceAsStream(
                                        "/resource/Quicksand-Bold.ttf"));
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(quicksandBoldFont);

                quicksandBoldFont =
                        quicksandBoldFont.deriveFont((float) getDefaultFont().getSize());
            } catch (IOException | FontFormatException e) {
                quicksandBoldFont = defaultFonts.get(FontType.general);
            }
        }
        return quicksandBoldFont;
    }

    public static boolean canChangeSize() {
        return UIManager.getLookAndFeelDefaults().get("defaultFont") != null;
    }

    public static void setDefaultFont(FontType fontType, Font font) {
        if (canChangeSize()) {
            getSystemDefaultFont(); 
            defaultFonts.put(fontType, font);
            scale = -1; 
            if (fontType == FontType.general) {
                UIManager.getLookAndFeelDefaults().put("defaultFont", font);
            }
        }
    }

    public static void setDefaultFont(FontType fontType, String name, int size) {

        if (size <= 5) {
            size = getDefaultFont().getSize();
        }

        defaultFontSets.put(fontType, (name != null && !name.isEmpty()));
        setDefaultFont(fontType, getFont(name, Font.PLAIN, size));
    }

    private static Font getDefaultFont() {
        return getDefaultFont(FontType.general);
    }

    private static Font getDefaultFont(FontType fontType) {
        if (defaultFonts.get(fontType) == null) {
            defaultFonts.put(fontType, Font.getFont("defaultFont"));
            if (defaultFonts.get(fontType) == null) {
                defaultFonts.put(fontType, new JLabel("").getFont());
            }
        }
        return defaultFonts.get(fontType);
    }

    public static Font getFont(String name) {
        return getFont(name, Font.PLAIN);
    }

    public static Font getFont(int style) {
        return getDefaultFont().deriveFont(style);
    }

    public static Font getFont(FontType fontType) {
        return getDefaultFont(fontType);
    }

    public static Font getFontWithFallback(FontType fontType, String fallbackFontName) {
        if (isDefaultFontSet(fontType)) {
            return getFont(fontType);
        } else {
            return getFont(fallbackFontName);
        }
    }

    public static Font getFont(String name, int style) {
        return getFont(name, style, getDefaultFont().getSize());
    }

    public static Font getFont(int style, Size size) {
        return getFont(getDefaultFont(), size).deriveFont(style);
    }

    public static Font getFont(Font font, int style, Size size) {
        return getFont(font, size).deriveFont(style);
    }

    public static Font getFont(Size size) {
        return getFont(getDefaultFont(), size);
    }

    public static Font getFont(Font font, Size size) {
        float s;
        switch (size) {
            case smallest:
                s = (float) (font.getSize() * 0.5);
                break;
            case much_smaller:
                s = (float) (font.getSize() * 0.7);
                break;
            case smaller:
                s = (float) (font.getSize() * 0.8);
                break;
            case standard:
                s = (float) font.getSize();
                break;
            case larger:
                s = (float) (font.getSize() * 1.5);
                break;
            case much_larger:
                s = (float) (font.getSize() * 3);
                break;
            case huge:
                s = (float) (font.getSize() * 4);
                break;
            default:
                s = (float) (font.getSize());
                break;
        }
        return font.deriveFont(s);
    }

    public static Font getFont(String name, int style, int size) {
        return StyleContext.getDefaultStyleContext().getFont(name, style, size);
    }

    public static float getScale() {
        if (scale == -1) {
            scale = getDefaultFont().getSize2D() / getSystemDefaultFont().getSize2D();
        }
        return scale;
    }

    public static boolean isDefaultFontSet() {
        return defaultFontSets.get(FontType.general);
    }

    public static boolean isDefaultFontSet(FontType fontType) {
        return defaultFontSets.get(fontType);
    }
}
