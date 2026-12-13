package ink.lemonmc.lemoncasino.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextUtil {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY_AMPERSAND = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private static final Pattern GRADIENT_TAG = Pattern.compile(
            "<gradient:([^>]+)>(.*?)</gradient>",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );
    private static final Pattern ANGLE_HEX = Pattern.compile("<#([A-Fa-f0-9]{6})>");
    private static final Pattern AMP_HEX = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final Pattern RAW_HEX = Pattern.compile("(?<!&|<)#([A-Fa-f0-9]{6})");
    private static final Pattern BUNGEE_HEX = Pattern.compile(
            "&x&([A-Fa-f0-9])&([A-Fa-f0-9])&([A-Fa-f0-9])&([A-Fa-f0-9])&([A-Fa-f0-9])&([A-Fa-f0-9])",
            Pattern.CASE_INSENSITIVE
    );

    private static final Map<Character, Character> SMALL_CAPS_MAP = new HashMap<>();

    static {
        String normal = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String small  = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ";
        for (int i = 0; i < normal.length(); i++) {
            SMALL_CAPS_MAP.put(normal.charAt(i), small.charAt(i));
        }
    }

    private TextUtil() {
    }

    /**
     * Converts standard ASCII letters to Unicode Small Caps while preserving:
     * - Placeholders (%...%)
     * - Color/Formatting codes (&a, &#FFFFFF, &x&F&F...)
     * - MiniMessage / Hex tags (<gradient:...>, <#FFFFFF>)
     */
    public static String toSmallCaps(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(input.length());
        boolean inPercent = false;
        boolean inTag = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (c == '<') {
                inTag = true;
                out.append(c);
                continue;
            }
            if (c == '>' && inTag) {
                inTag = false;
                out.append(c);
                continue;
            }
            if (inTag) {
                out.append(c);
                continue;
            }

            if (c == '%') {
                inPercent = !inPercent;
                out.append(c);
                continue;
            }
            if (inPercent) {
                out.append(c);
                continue;
            }

            // Preserve legacy color codes like &a, &l, &x
            if ((c == '&' || c == '§') && i + 1 < input.length()) {
                out.append(c).append(input.charAt(i + 1));
                i++;
                continue;
            }

            // Preserve hex sequences like &#FFFFFF or #FFFFFF
            if (c == '#' && i + 6 < input.length() && isHex(input.substring(i + 1, i + 7))) {
                out.append(input, i, i + 7);
                i += 6;
                continue;
            }

            out.append(SMALL_CAPS_MAP.getOrDefault(c, c));
        }
        return out.toString();
    }

    private static boolean isHex(String s) {
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            boolean valid = (ch >= '0' && ch <= '9')
                    || (ch >= 'a' && ch <= 'f')
                    || (ch >= 'A' && ch <= 'F');
            if (!valid) return false;
        }
        return true;
    }

    /**
     * Parses RGB Birdflop / Minecraft RGB Gradient Creator outputs into Paper Adventure Components.
     * Supports:
     * 1. <gradient:#HEX1:#HEX2[:#HEX3...]>Text</gradient>
     * 2. <#HEX>Text
     * 3. &#HEXText and #HEXText
     * 4. &x&R&R&G&G&B&BText
     * 5. Legacy & color codes (&a, &l, etc.)
     */
    public static Component format(String raw, boolean applySmallCaps) {
        if (raw == null) {
            return Component.empty();
        }

        String text = applySmallCaps ? toSmallCaps(raw) : raw;

        // Normalize &x&R&R&G&G&B&B -> &#RRGGBB
        Matcher bungeeMatcher = BUNGEE_HEX.matcher(text);
        StringBuffer bungeeSb = new StringBuffer();
        while (bungeeMatcher.find()) {
            String hex = bungeeMatcher.group(1) + bungeeMatcher.group(2)
                    + bungeeMatcher.group(3) + bungeeMatcher.group(4)
                    + bungeeMatcher.group(5) + bungeeMatcher.group(6);
            bungeeMatcher.appendReplacement(bungeeSb, "&#" + hex);
        }
        bungeeMatcher.appendTail(bungeeSb);
        text = bungeeSb.toString();

        // Normalize <#RRGGBB> -> &#RRGGBB
        text = ANGLE_HEX.matcher(text).replaceAll("&#$1");

        // Expand <gradient:#HEX1:#HEX2...>content</gradient> into per-character &#RRGGBB codes
        text = expandGradients(text);

        // Normalize standalone #RRGGBB -> &#RRGGBB
        text = RAW_HEX.matcher(text).replaceAll("&#$1");

        return LEGACY_AMPERSAND.deserialize(text).decoration(TextDecoration.ITALIC, false);
    }

    private static String expandGradients(String input) {
        Matcher matcher = GRADIENT_TAG.matcher(input);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String spec = matcher.group(1);
            String content = matcher.group(2);

            String[] parts = spec.split(":");
            java.util.List<Color> colors = new java.util.ArrayList<>();
            StringBuilder activeFormats = new StringBuilder();

            for (String part : parts) {
                String clean = part.trim();
                if (clean.startsWith("#") && clean.length() == 7 && isHex(clean.substring(1))) {
                    colors.add(Color.decode(clean));
                } else if (clean.length() == 6 && isHex(clean)) {
                    colors.add(Color.decode("#" + clean));
                } else if (clean.equalsIgnoreCase("bold") || clean.equalsIgnoreCase("l")) {
                    activeFormats.append("&l");
                } else if (clean.equalsIgnoreCase("italic") || clean.equalsIgnoreCase("o")) {
                    activeFormats.append("&o");
                } else if (clean.equalsIgnoreCase("underlined") || clean.equalsIgnoreCase("n")) {
                    activeFormats.append("&n");
                }
            }

            if (colors.size() < 2) {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(content));
                continue;
            }

            String applied = applyMultiStopGradient(content, colors, activeFormats.toString());
            matcher.appendReplacement(sb, Matcher.quoteReplacement(applied));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static String applyMultiStopGradient(String content, java.util.List<Color> colors, String extraFormats) {
        // Count visible characters (skipping & codes)
        int visibleCount = 0;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if ((c == '&' || c == '§') && i + 1 < content.length()) {
                i++;
                continue;
            }
            visibleCount++;
        }

        if (visibleCount == 0) {
            return "";
        }

        StringBuilder out = new StringBuilder();
        StringBuilder inlineFormat = new StringBuilder(extraFormats);
        int visibleIndex = 0;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if ((c == '&' || c == '§') && i + 1 < content.length()) {
                char code = Character.toLowerCase(content.charAt(i + 1));
                if (code == 'r') {
                    inlineFormat.setLength(0);
                } else if ("lmno".indexOf(code) >= 0) {
                    inlineFormat.append('&').append(code);
                }
                i++;
                continue;
            }

            double t = (visibleCount == 1) ? 0.0 : (double) visibleIndex / (visibleCount - 1);
            Color interpolated = interpolateMulti(colors, t);
            String hex = String.format("&#%02X%02X%02X", interpolated.getRed(), interpolated.getGreen(), interpolated.getBlue());

            out.append(hex).append(inlineFormat).append(c);
            visibleIndex++;
        }

        return out.toString();
    }

    private static Color interpolateMulti(java.util.List<Color> colors, double t) {
        if (t <= 0.0) return colors.get(0);
        if (t >= 1.0) return colors.get(colors.size() - 1);

        int segments = colors.size() - 1;
        double scaled = t * segments;
        int idx = Math.min((int) Math.floor(scaled), segments - 1);
        double localT = scaled - idx;

        Color c1 = colors.get(idx);
        Color c2 = colors.get(idx + 1);

        int r = (int) Math.round(c1.getRed() + (c2.getRed() - c1.getRed()) * localT);
        int g = (int) Math.round(c1.getGreen() + (c2.getGreen() - c1.getGreen()) * localT);
        int b = (int) Math.round(c1.getBlue() + (c2.getBlue() - c1.getBlue()) * localT);
        return new Color(r, g, b);
    }
}
