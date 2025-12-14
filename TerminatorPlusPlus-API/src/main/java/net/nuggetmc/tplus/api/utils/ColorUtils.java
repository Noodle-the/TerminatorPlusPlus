package net.nuggetmc.tplus.api.utils;

import java.util.Random;
import static java.util.Map.entry;

import java.util.Map;

import org.bukkit.Color;

import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.util.HSVLike;

public class ColorUtils {
    // Hard-coded names for the cast members (if I remember to put them in here)
    private static final Map<String, TextColor> usernameToCol = Map.ofEntries(
        entry("In_No_Relation",   TextColor.color(0x8251bf)),
        entry("Noodle",           TextColor.color(0x8251bf)),

        entry("Nappy3",           TextColor.color(0xfff760)),
        entry("Nappy",            TextColor.color(0xfff760)),
        
        entry("BlueLego_",        TextColor.color(0x5670e2)),
        entry("Lego",             TextColor.color(0x5670e2)),
        
        entry("Monday_________",  TextColor.color(0xea4447)),
        entry("Hammy",            TextColor.color(0xea4447)),
        
        entry("_Nidgey",          TextColor.color(0xd30a41)),

        entry("elisquaredy",      TextColor.color(0xffa843)),//0xffb864)),

        entry("Supa_Mario",       TextColor.color(0x0b8f6c)),//0xff9966)),
        entry("MrPtezd",          TextColor.color(0x0b8f6c)),

        entry("PolychromePerkeo", TextColor.color(0x73aaff)),
        entry("crackbox1",        TextColor.color(0x73aaff)),
        entry("Crackbox1",        TextColor.color(0x73aaff))
    );
    public static TextColor getTextColorFromUsername(String name) {
        // Try to find a hard-coded color
        TextColor col = usernameToCol.getOrDefault(name, null);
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