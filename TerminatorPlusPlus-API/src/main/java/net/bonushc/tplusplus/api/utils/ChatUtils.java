package net.bonushc.tplusplus.api.utils;

import net.bonushc.tplusplus.api.extras.NamingHelper;
import net.bonushc.tplusplus.api.talking.BotChatConversationInfo;
import net.kyori.adventure.text.TextComponent;
import net.md_5.bungee.api.ChatColor;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import static java.util.Map.entry;

public class ChatUtils {
    public static final String LINE = ChatColor.GRAY + "------------------------------------------------";
    public static final String BULLET = "\u25AA";
    public static final String BULLET_FORMATTED = ChatColor.GRAY + " \u25AA " + ChatColor.RESET;
    public static final String EXCEPTION_MESSAGE = ChatColor.RED + "An exception has occured. Please try again.";

    public static final NumberFormat NUMBER_FORMAT = NumberFormat.getNumberInstance(Locale.US);

    public static final String ON = ChatColor.GREEN.toString();
    public static final String OFF = ChatColor.GRAY.toString();

    public static String trim16(String str) {
        return str.length() > 16 ? str.substring(0, 16) : str;
    }

    private static final Set<Character> ILLEGAL_USERNAME_CHARS = Set.of('*', '|', ':', '"', '<', '>', '?');
    public static String makeUsernameLegal(String str) {
        // This fuckin' thing allows literally any unicode character...
        // except for a select few of the most common symbols on the keyboard
        StringBuilder sb = null;
        for (int i = 0, j = 0; i < str.length(); ++i, ++j)
        {
            if (ILLEGAL_USERNAME_CHARS.contains(str.charAt(i))) {
                if (sb == null)
                    sb = new StringBuilder(str);
                sb.deleteCharAt(j);
                --j;
            }
        }
        String legal = sb == null ? str : sb.toString();
        if (legal.length() == 0)
            legal = "Player"; // just default it. whatever.

        String trimmed = trim16(legal);
        return trimmed;
    }

    public static String camelToDashed(String input) {
        StringBuilder result = new StringBuilder();

        for (char ch : input.toCharArray()) {
            if (Character.isUpperCase(ch)) {
                result.append("-").append(Character.toLowerCase(ch));
            } else {
                result.append(ch);
            }
        }

        return result.toString();
    }

    public static String pascalToDashed(String input) {
        StringBuilder result = new StringBuilder();
        boolean isFirst = true;

        for (char ch : input.toCharArray()) {
            if (Character.isUpperCase(ch) && !isFirst) {
                result.append("-").append(Character.toLowerCase(ch));
            } else {
                result.append(Character.toLowerCase(ch));
            }
            isFirst = false;
        }

        return result.toString();
    }


    public static String camelToSpaced(String input) {
        StringBuilder result = new StringBuilder();

        for (char ch : input.toCharArray()) {
            if (Character.isUpperCase(ch)) {
                result.append(" ").append(Character.toLowerCase(ch));
            } else {
                result.append(ch);
            }
        }

        return result.toString();
    }

    public static String pascalToSpaced(String input) {
        StringBuilder result = new StringBuilder();
        boolean isFirst = true;

        for (char ch : input.toCharArray()) {
            if (Character.isUpperCase(ch) && !isFirst) {
                result.append(" ").append(Character.toLowerCase(ch));
            } else {
                result.append(Character.toLowerCase(ch));
            }
            isFirst = false;
        }

        return result.toString();
    }

    public static String uppercaseUnderscoredToSpaced(String input) {
        StringBuilder result = new StringBuilder();

        for (char ch : input.toCharArray()) {
            if (ch == '_')
                result.append(" ");
            else
                result.append(Character.toLowerCase(ch));
        }

        return result.toString();
    }

    private static final Map<String, String> usernameDict = Map.ofEntries(
        entry(NamingHelper.IGN_NAP, NamingHelper.NAM_NAP),
        entry(NamingHelper.IGN_NOD, NamingHelper.NAM_NOD),
        entry(NamingHelper.IGN_LEG, NamingHelper.NAM_LEG),
        entry(NamingHelper.IGN_HMY, NamingHelper.NAM_HMY),
        entry(NamingHelper.IGN_ZAP, NamingHelper.NAM_ZAP),
        entry(NamingHelper.IGN_ORC, NamingHelper.NAM_ORC),
        entry(NamingHelper.IGN_KYR, NamingHelper.NAM_KYR),
        entry(NamingHelper.IGN_KAM, NamingHelper.NAM_KAM),
        entry(NamingHelper.IGN_LIL, NamingHelper.NAM_LIL),
        entry(NamingHelper.IGN_COP, NamingHelper.NAM_COP),
        entry(NamingHelper.IGN_ROY, NamingHelper.NAM_ROY),
        entry(NamingHelper.IGN_STR, NamingHelper.NAM_STR),
        entry(NamingHelper.IGN_TRI, NamingHelper.NAM_TRI),
        entry(NamingHelper.IGN_ZEK, NamingHelper.NAM_ZEK),
        entry(NamingHelper.IGN_PNG, NamingHelper.NAM_PNG),
        entry(NamingHelper.IGN_ATH, NamingHelper.NAM_ATH),
        entry(NamingHelper.IGN_JAM, NamingHelper.NAM_JAM),
        entry(NamingHelper.IGN_GST, NamingHelper.NAM_GST),
        entry(NamingHelper.IGN_CRM, NamingHelper.NAM_CRM),
        entry(NamingHelper.IGN_SNT, NamingHelper.NAM_SNT),
        entry(NamingHelper.IGN_KSH, NamingHelper.NAM_KSH),
        entry(NamingHelper.IGN_NIK, NamingHelper.NAM_NIK),
        entry(NamingHelper.IGN_DAR, NamingHelper.NAM_DAR),
        entry(NamingHelper.IGN_WAK, NamingHelper.NAM_WAK),
        entry(NamingHelper.IGN_PAD, NamingHelper.NAM_PAD),
        entry(NamingHelper.IGN_MAR, NamingHelper.NAM_MAR),
        entry(NamingHelper.IGN_TOL, NamingHelper.NAM_TOL),
        entry(NamingHelper.IGN_OZY, NamingHelper.NAM_OZY),
        entry(NamingHelper.IGN_SOD, NamingHelper.NAM_SOD),
        entry(NamingHelper.IGN_LUK, NamingHelper.NAM_LUK),
        entry(NamingHelper.IGN_FLT, NamingHelper.NAM_FLT),
        entry(NamingHelper.IGN_PEP, NamingHelper.NAM_PEP),
        entry(NamingHelper.IGN_NID, NamingHelper.NAM_NID),
        entry(NamingHelper.IGN__AJ, NamingHelper.NAM__AJ),
        entry(NamingHelper.IGN_ELI, NamingHelper.NAM_ELI),
        entry(NamingHelper.IGN_CRK, NamingHelper.NAM_CRK),
        entry(NamingHelper.IGN_MSN, NamingHelper.NAM_MSN)
    );
    public static String getNameFromPlayer(Player p) {
        String name = p.getName();
        return usernameDict.getOrDefault(name, name);
    }
    public static String getNameFromGeneric(Object input) {
        if (input instanceof Player p)
            return getNameFromPlayer(p);
        if (input instanceof BotChatConversationInfo info)
            return getNameFromPlayer(info.getPlayer());
        if (input instanceof Entity e) {
            var name = e.customName();
            if (name != null) {
                String s = ((TextComponent)name).content();
                if (s.length() > 0)
                    return s;//ChatUtils.pascalToSpaced(s);
            }
            return ChatUtils.uppercaseUnderscoredToSpaced(e.getType().name());
        }
        // or sometimes just given the name directly. that works too
        if (input instanceof String s)
            return s;
        return null;
    }
}
