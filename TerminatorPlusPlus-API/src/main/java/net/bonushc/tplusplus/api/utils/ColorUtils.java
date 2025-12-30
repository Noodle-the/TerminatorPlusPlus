package net.bonushc.tplusplus.api.utils;

import java.util.Map;
import static java.util.Map.entry;
import java.util.Random;

import org.bukkit.Color;

import net.bonushc.tplusplus.api.extras.NamingHelper;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.util.HSVLike;

public class ColorUtils {
    // Hard-coded colors for guests
    private static final Map<String, TextColor> usernameToCol = Map.ofEntries(
        // regs
        entry(NamingHelper.IGN_NAP, TextColor.color(0xfff86f)), // highlight: fff761
        entry(NamingHelper.IGN_NOD, TextColor.color(0x8251bf)), // highlight: 8252bf
        entry(NamingHelper.IGN_LEG, TextColor.color(0x5c75ec)), // highlight: 5770e3, old: 5670e2
        entry(NamingHelper.IGN_HMY, TextColor.color(0xea4447)), // highlight: eb4547
        // guests
        entry(NamingHelper.IGN_NID, TextColor.color(0xd30a41)), // highlight: d30039
        entry(NamingHelper.IGN__AJ, TextColor.color(0x05966f)), // highlight: 007a59, old: ff9966
        entry(NamingHelper.IGN_CRK, TextColor.color(0x73aaff)), // highlight: 72a7f8
        entry(NamingHelper.IGN_MSN, TextColor.color(0xe92d64)), // highlight: e32c62
        entry(NamingHelper.ALT_MSN, TextColor.color(0xe92d64)), // ^^^
        entry(NamingHelper.IGN_ELI, TextColor.color(0xffa843)), // highlight: ffb864
        // old guests
        entry(NamingHelper.IGN_ZAP, TextColor.color(0xfe8ceb)), // highlight: ff99ee
        entry(NamingHelper.IGN_ORC, TextColor.color(0x83a1ee)), // highlight: 7f8ae5
        entry(NamingHelper.IGN_KAM, TextColor.color(0x7e7d83)), // highlight: 575757
        entry(NamingHelper.IGN_LIL, TextColor.color(0xfca0b7)), // highlight: ffadab
        entry(NamingHelper.IGN_COP, TextColor.color(0xf1523c)), // highlight: d74632
        entry(NamingHelper.IGN_ROY, TextColor.color(0xf73730)), // highlight: bd2722
        entry(NamingHelper.IGN_STR, TextColor.color(0xad3a3a)), // highlight: 752222
        entry(NamingHelper.IGN_TRI, TextColor.color(0x39c240)), // highlight: 298a2e
        entry(NamingHelper.IGN_ZEK, TextColor.color(0x92674b)), // highlight: 854f2d
        entry(NamingHelper.IGN_PNG, TextColor.color(0xda10d1)), // highlight: a3219d
        entry(NamingHelper.IGN_ATH, TextColor.color(0xfc543e)), // highlight: e05846
        entry(NamingHelper.IGN_JAM, TextColor.color(0x59f661)), // highlight: 5cdb62
        entry(NamingHelper.IGN_GST, TextColor.color(0x269745)), // highlight: 128030
        entry(NamingHelper.IGN_CRM, TextColor.color(0x56c225)), // highlight: 4a9926
        entry(NamingHelper.IGN_SNT, TextColor.color(0xe264db)), // highlight: 9c45a1
        entry(NamingHelper.IGN_KSH, TextColor.color(0x54beca)), // highlight: 43a5c0
        entry(NamingHelper.IGN_NIK, TextColor.color(0xff8d32)), // highlight: d67336
        entry(NamingHelper.IGN_DAR, TextColor.color(0x856754)), // highlight: 614838, old: 523d2f
        entry(NamingHelper.IGN_WAK, TextColor.color(0xff5906)), // highlight: ff5f0f
        entry(NamingHelper.IGN_PAD, TextColor.color(0x63e84e)), // highlight: 57963d
        entry(NamingHelper.IGN_MAR, TextColor.color(0x838383)), // highlight: 8f8f8f
        entry(NamingHelper.IGN_TOL, TextColor.color(0xe0426a)), // highlight: e32e5c
        entry(NamingHelper.IGN_OZY, TextColor.color(0xf4a856)), // highlight: f58c26
        entry(NamingHelper.IGN_SOD, TextColor.color(0xb83be5)), // highlight: ab36c9
        entry(NamingHelper.IGN_LUK, TextColor.color(0xff46ce)), // highlight: ff52d1
        entry(NamingHelper.IGN_FLT, TextColor.color(0x5ed6f7)), // highlight: 54c0dd
        entry(NamingHelper.IGN_PEP, TextColor.color(0x9beb24)), // highlight: 69b00b
        entry(NamingHelper.IGN_KYR, TextColor.color(0xd9975b))  // highlight: ff9739
    );
    public static TextColor getTextColorFromUsername(String username) {
        // Try to find a hard-coded color
        TextColor col = usernameToCol.getOrDefault(username, null);
        if (col != null)
            return col;
        
        // Otherwise, generate one from the name
        return getRandomTextColor(new Random(username.toLowerCase().hashCode()));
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