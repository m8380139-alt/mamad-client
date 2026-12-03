package ir.mamadcraft.client.modules;

import java.util.Locale;
import java.util.Set;

/** رنگی کردن اسم دوست (سبز) و دشمن (قرمز) در متن فرمت‌دار، حتی وقتی قبل از اسم کد رنگ باشد. */
final class NameTint {
    private NameTint() {}

    static String tint(String s, Set<String> friends, Set<String> enemies) {
        StringBuilder out = new StringBuilder(s.length() + 16);
        String color = "", style = "";   // فرمت فعال، تا بعد از اسم برگردد
        int i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c == '\u00a7' && i + 1 < n) {
                char code = Character.toLowerCase(s.charAt(i + 1));
                if (code == 'r') { color = ""; style = ""; }
                else if (code >= 'k' && code <= 'o') style += "\u00a7" + code;
                else { color = "\u00a7" + code; style = ""; }
                out.append(s, i, i + 2);
                i += 2;
            } else if (isNameChar(c)) {
                int j = i + 1;
                while (j < n && isNameChar(s.charAt(j))) j++;
                String word = s.substring(i, j);
                String key = word.toLowerCase(Locale.ROOT);
                String tint = friends.contains(key) ? "\u00a7a" : enemies.contains(key) ? "\u00a7c" : null;
                if (tint == null) out.append(word);
                else out.append(tint).append(style).append(word).append("\u00a7r").append(color).append(style);
                i = j;
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    private static boolean isNameChar(char c) {
        return c == '_' || (c >= '0' && c <= '9') || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }
}
