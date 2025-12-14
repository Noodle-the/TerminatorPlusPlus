package net.bonushc.tplusplus.api.utils;

import net.md_5.bungee.api.ChatColor;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Set;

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
}
