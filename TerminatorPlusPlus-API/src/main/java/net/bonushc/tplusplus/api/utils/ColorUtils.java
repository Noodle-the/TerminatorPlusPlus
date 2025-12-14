package net.bonushc.tplusplus.api.utils;

import java.util.Random;
import static java.util.Map.entry;

import java.util.Map;

import org.bukkit.Color;

import net.bonushc.tplusplus.api.extras.NamingHelper;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.util.HSVLike;

public class ColorUtils {
    // Hard-coded names for the cast members (if I remember to put them in here)
    private static final Map<String, TextColor> usernameToCol = Map.ofEntries(
        entry(NamingHelper.IGN_NOD, TextColor.color(0x8251bf)),
        entry(NamingHelper.NAM_NOD, TextColor.color(0x8251bf)),

        entry(NamingHelper.IGN_NAP, TextColor.color(0xfff760)),
        entry(NamingHelper.NAM_NAP, TextColor.color(0xfff760)),
        
        entry(NamingHelper.IGN_LEG, TextColor.color(0x5670e2)),
        entry(NamingHelper.NAM_LEG, TextColor.color(0x5670e2)),
        
        entry(NamingHelper.IGN_HMY, TextColor.color(0xea4447)),
        entry(NamingHelper.NAM_HMY, TextColor.color(0xea4447)),
        
        entry(NamingHelper.IGN_NID, TextColor.color(0xd30a41)),
        entry(NamingHelper.NAM_NID, TextColor.color(0xd30a41)),

        entry(NamingHelper.IGN_ELI, TextColor.color(0xffa843)),
        entry(NamingHelper.NAM_ELI, TextColor.color(0xffa843)),//0xffb864)),

        entry(NamingHelper.IGN__AJ, TextColor.color(0x0b8f6c)),
        entry(NamingHelper.NAM__AJ, TextColor.color(0x0b8f6c)),//0xff9966)),

        entry(NamingHelper.IGN_CRK, TextColor.color(0x73aaff)),
        entry(NamingHelper.NAM_CRK, TextColor.color(0x73aaff))
    );
    public static TextColor getTextColorFromUsername(String name) {
        // Try to find a hard-coded color
        TextColor col = usernameToCol.getOrDefault(name, null);
        if (col != null)
            return col;
        
        // Otherwise, generate one from the name
        return getRandomTextColor(new Random(name.toLowerCase().hashCode()));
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
        // idk why I need to flip it here, man. extacting the hue works normally but to rebuild it you gotta flip it???
        var rgb = TextColor.color(HSVLike.hsvLike(1.0f - h, s, v));
        //System.out.println("input hue: " + String.format("%.4f", h) + ", output hue: " + String.format("%.4f", getHueNormalized(rgb)));
        return Color.fromRGB(rgb.red(), rgb.blue(), rgb.green());
    }
    public static HSVLike toHSV(Color rgb) {
        return HSVLike.fromRGB(rgb.getRed(), rgb.getGreen(), rgb.getBlue());
    }
    public static float getHueNormalized(TextColor textColor) {
        return getHueNormalized(
            Color.fromRGB(textColor.red(), textColor.green(), textColor.blue())
            );
    }
    public static float getHueNormalized(Color rgb) {
        return toHSV(rgb).h() / 360.0f;
    }
}