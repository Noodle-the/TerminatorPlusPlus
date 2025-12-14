package net.nuggetmc.tplus.api.utils;

import org.bukkit.Color;

public class ColorUtils {
    public static Color getRandomColor(int saturation, int value) {
        return getRandomColor(saturation / 255.0f, value / 255.0f);
    }
    public static Color getRandomColor(float saturation, float value) {
        return fromHSV((float)Math.random(), saturation, value);
    }
    public static Color fromHSV(float h, float s, float v) {
        var awtColor = java.awt.Color.getHSBColor(h, s, v);
        return Color.fromRGB(awtColor.getRed(), awtColor.getBlue(), awtColor.getGreen());
    }
}