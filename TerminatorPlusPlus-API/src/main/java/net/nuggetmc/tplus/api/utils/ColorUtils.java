package net.nuggetmc.tplus.api.utils;

import java.util.Random;
import static java.util.Map.entry;

import java.util.Map;

import org.bukkit.Color;

import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.util.HSVLike;

public class ColorUtils {
    // Hard-coded names for the cast members (if I remember to put them in here)
    private static final Map<String, TextColor> usernameToHue = Map.ofEntries(
        entry("In_No_Relation", TextColor.color(115f / 255f, 74f  / 255f, 211f / 255f)),
        entry("Nappy3",         TextColor.color(247f / 255f, 249f / 255f, 102f / 255f)),
        entry("elisquaredy",    TextColor.color(255f / 255f, 184f / 255f, 100f / 255f))
    );
    public static TextColor getTextColorFromUsername(String name) {
        // Try to find a hard-coded color
        TextColor col = usernameToHue.getOrDefault(name, null);
        if (col != null)
            return col;
        
        // Otherwise, generate one from the name
        return getRandomTextColor(new Random(name.hashCode()));
    }

    public static TextColor getRandomTextColor(Random rand) {
        return getRandomTextColor(rand.nextFloat(), rand);
    }
    public static TextColor getRandomTextColor(float specifiedHue, Random rand) {
        return TextColor.color(HSVLike.hsvLike(specifiedHue, rand.nextFloat(0.65f, 1.0f), rand.nextFloat(0.915f, 1.0f)));
    }
    public static Color getRandomColor(float hue, Random rand) {
        return fromHSV(hue, rand.nextFloat(0.65f, 1.0f), rand.nextFloat(0.915f, 1.0f));
    }
    public static Color getRandomColor(int saturation, int value) {
        return getRandomColor(saturation / 255.0f, value / 255.0f);
    }
    public static Color getRandomColor(float saturation, float value) {
        return fromHSV((float)Math.random(), saturation, value);
    }
    public static Color fromHSV(float h, float s, float v) {
        var awtColor = TextColor.color(HSVLike.hsvLike(h, s, v));
        return Color.fromRGB(awtColor.red(), awtColor.blue(), awtColor.green());
    }
}