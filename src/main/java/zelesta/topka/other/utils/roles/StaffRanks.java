package zelesta.topka.other.utils.roles;

import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;

@Environment(EnvType.CLIENT)
public final class StaffRanks {
    public static final String STAR_AND_RANK = "Star + rank";
    public static final String STAR = "Star";
    public static final String RANK = "Rank";
    public static final String NAMES = "Names only";
    public static final String SYMBOLS = "★☆✦✧✪✩✫✬✭✮✯⭐✰❂⚝✴✵✶✷✸✹⍟";
    public static final List<String> WORDS = List.of(
        "coowner",
        "owner",
        "manager",
        "administrator",
        "admin",
        "developer",
        "dev",
        "srmod",
        "seniormod",
        "moderator",
        "mod",
        "srhelper",
        "seniorhelper",
        "helper",
        "trialmod",
        "trial",
        "builder",
        "support",
        "staff"
    );
    public static final String WORDS_TEXT = String.join(", ", WORDS);
    private static final Map<String, String> MAP = Map.ofEntries(
        Map.entry("coowner", "Co-Owner"),
        Map.entry("owner", "Owner"),
        Map.entry("manager", "Manager"),
        Map.entry("administrator", "Admin"),
        Map.entry("admin", "Admin"),
        Map.entry("developer", "Dev"),
        Map.entry("dev", "Dev"),
        Map.entry("srmod", "Sr. Mod"),
        Map.entry("seniormod", "Sr. Mod"),
        Map.entry("moderator", "Mod"),
        Map.entry("mod", "Mod"),
        Map.entry("srhelper", "Sr. Helper"),
        Map.entry("seniorhelper", "Sr. Helper"),
        Map.entry("helper", "Helper"),
        Map.entry("trialmod", "Trial Mod"),
        Map.entry("trial", "Trial"),
        Map.entry("builder", "Builder"),
        Map.entry("support", "Support"),
        Map.entry("staff", "Staff")
    );
    private static final Map<String, String> MAP_2 = Map.ofEntries(
        Map.entry("head", "Head"),
        Map.entry("sr", "Sr."),
        Map.entry("senior", "Sr."),
        Map.entry("jr", "Jr."),
        Map.entry("junior", "Jr."),
        Map.entry("chat", "Chat"),
        Map.entry("co", "Co-"),
        Map.entry("lead", "Lead"),
        Map.entry("trial", "Trial"),
        Map.entry("assistant", "Assistant"),
        Map.entry("global", "Global"),
        Map.entry("network", "Network"),
        Map.entry("community", "Community"),
        Map.entry("super", "Super")
    );
    private static final List<String> LIST = List.of("media", "youtuber", "youtube", "streamer", "creator");

    private StaffRanks() {
    }

    public static String label(String text, String text2) {
        String s = MAP.get(text);
        String s1 = s != null ? s : (text.isEmpty() ? "Staff" : Character.toUpperCase(text.charAt(0)) + text.substring(1));
        if (text2 != null && !s1.startsWith(text2)) {
            return text2.endsWith("-") ? text2 + s1 : text2 + " " + s1;
        } else {
            return s1;
        }
    }

    public static List<String> words(String text) {
        String s = Normalizer.normalize(text, Form.NFKC).toLowerCase(Locale.ROOT);
        ArrayList list = new ArrayList();
        StringBuilder builder = new StringBuilder();
        int i = 0;

        while (i < s.length()) {
            int j = s.codePointAt(i);
            i += Character.charCount(j);
            if (j == 167) {
                i += i < s.length() ? Character.charCount(s.codePointAt(i)) : 0;
                j = 32;
            }

            int index = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡʏᴢ".indexOf(j);
            char c0 = index >= 0 ? "abcdefghijklmnopqrstuvwyz".charAt(index) : (j < 128 ? (char)j : 0);
            if (c0 >= 'a' && c0 <= 'z') {
                builder.append(c0);
            } else if (!builder.isEmpty()) {
                list.add(builder.toString());
                builder.setLength(0);
            }
        }

        if (!builder.isEmpty()) {
            list.add(builder.toString());
        }

        return list;
    }

    public static boolean icon(int var0) {
        return var0 >= 57344 && var0 <= 63743 || var0 >= 983040 && var0 <= 1048573 || var0 >= 1048576 && var0 <= 1114109;
    }

    public static String withoutName(String text, String text2) {
        StringBuilder builder = new StringBuilder(text.length());
        String s = text.toLowerCase(Locale.ROOT);
        String s1 = text2.toLowerCase(Locale.ROOT);
        int i = 0;

        for (int index = s.indexOf(s1); index >= 0; index = s.indexOf(s1, i)) {
            builder.append(text, i, index).append(' ');
            i = index + s1.length();
        }

        return builder.append(text, i, text.length()).toString();
    }

    public static StaffRanks.Staff classify(String text, Text prefix, Text prefix2, Text prefix3, String name, StaffRanks.Data_im starRank) {
        if (text != null && !text.isEmpty()) {
            String s = starRank.names().get(text.toLowerCase(Locale.ROOT));
            StaffRanks.Data_fe data = null;
            if (starRank.stars()) {
                for (Text text2 : new Text[]{prefix, prefix2, prefix3}) {
                    StaffRanks.Data_fe data2 = extractRank(text2, starRank);
                    if (data2 != null && (data == null || data.icon() && !data2.icon())) {
                        data = data2;
                    }
                }
            }

            StaffRanks.Rank rank = null;
            if (starRank.ranks()) {
                String s8 = textOrEmpty(prefix);
                String s9 = textOrEmpty(prefix2);
                String s10 = textOrEmpty(prefix3);
                String name2 = name == null ? "" : name;
                String s5 = s8 + " " + s9 + " " + s10 + " " + name2;
                rank = rank(withoutName(s5, text), starRank.words());
            }

            String s6 = starRank.mode();

            boolean flag = switch (s6) {
                case "Star" -> data != null;
                case "Rank" -> rank != null;
                case "Names only" -> false;
                default -> data != null || rank != null;
            };
            if (s == null && !flag) {
                return null;
            } else {
                List list = starRank.words();
                String rank2;
                int priority;
                if (rank != null) {
                    rank2 = label((String)list.get(rank.index()), rank.qualifier());
                    priority = list.size() - rank.index();
                } else if (s != null && !s.isEmpty()) {
                    StaffRanks.Rank rank3 = rank(s, list);
                    rank2 = pretty(s, list);
                    priority = rank3 != null ? list.size() - rank3.index() : 1;
                } else {
                    rank2 = "";
                    priority = data != null ? 1 : 0;
                }

                boolean iconOnly = data != null && data.icon() && rank == null && s == null;
                return new StaffRanks.Staff(rank2, data != null ? data.color() : 0, priority, iconOnly);
            }
        } else {
            return null;
        }
    }

    public static StaffRanks.Rank rank(String text, List<String> list) {
        List list2 = words(text);
        StaffRanks.Rank rank = null;

        for (int i = 0; i < list2.size(); i++) {
            rank = matchRank(rank, (String)list2.get(i), list);
            if (i + 1 < list2.size()) {
                rank = matchRank(rank, (String)list2.get(i) + (String)list2.get(i + 1), list);
            }
        }

        return rank;
    }

    private static StaffRanks.Data_fe extractRank(Text text, StaffRanks.Data_im starRank) {
        if (text == null) {
            return null;
        } else {
            StaffRanks.Data_fe[] data_fes = new StaffRanks.Data_fe[]{null};
            StaffRanks.Data_fe data = (StaffRanks.Data_fe)text.visit((style, text2) -> {
                TextColor color = style.getColor();
                int color2 = color != null ? 0xFF000000 | color.getRgb() : 0;
                int j = 0;

                while (j < text2.length()) {
                    int k = text2.codePointAt(j);
                    j += Character.charCount(k);
                    if (k == 167 && j < text2.length()) {
                        Formatting formatting = Formatting.byCode(text2.charAt(j));
                        if (formatting != null && formatting.getColorValue() != null) {
                            color2 = 0xFF000000 | formatting.getColorValue();
                        } else if (formatting == Formatting.RESET) {
                            color2 = color != null ? 0xFF000000 | color.getRgb() : 0;
                        }

                        j++;
                    } else {
                        if (starRank.symbols().indexOf(k) >= 0) {
                            return Optional.of(new StaffRanks.Data_fe(color2, false));
                        }

                        if (starRank.serverIcons() && icon(k) && data_fes[0] == null) {
                            data_fes[0] = new StaffRanks.Data_fe(color2, true);
                        }
                    }
                }

                return Optional.empty();
            }, Style.EMPTY).orElse(null);
            return data != null ? data : data_fes[0];
        }
    }

    private static String textOrEmpty(Text prefix) {
        return prefix == null ? "" : prefix.getString();
    }

    public static String pretty(String text, List<String> list) {
        StaffRanks.Rank rank = rank(text, list);
        if (rank != null && String.join("", words(text)).length() <= list.get(rank.index()).length() + 9) {
            return label(list.get(rank.index()), rank.qualifier());
        } else {
            StringBuilder builder = new StringBuilder();

            for (String s : text.trim().split("\\s+")) {
                if (!s.isEmpty()) {
                    builder.append(builder.isEmpty() ? "" : " ").append(Character.toUpperCase(s.charAt(0))).append(s.substring(1));
                }
            }

            return builder.toString();
        }
    }

    public static boolean media(String text, Text prefix, Text prefix2, String name) {
        if (text != null && !text.isEmpty()) {
            String s = textOrEmpty(prefix);
            int index = s.toLowerCase(Locale.ROOT).indexOf(text.toLowerCase(Locale.ROOT));
            String s5 = index >= 0 ? s.substring(0, index) : s;
            String s3 = textOrEmpty(prefix2);
            String s1 = s5 + " " + s3;
            if (s1.indexOf(128249) < 0) {
                String name2 = name == null ? "" : name;
                if (rank(withoutName(s1 + " " + name2, text), LIST) == null) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static StaffRanks.Rank matchRank(StaffRanks.Rank rank, String text, List<String> list) {
        if (text.length() > 3 && text.endsWith("s")) {
            rank = matchRank(rank, text.substring(0, text.length() - 1), list);
        }

        int i = rank == null ? list.size() : rank.index();

        for (int index = 0; index < i; index++) {
            String s = list.get(index);
            if (!s.isEmpty() && text.endsWith(s)) {
                String s1 = text.substring(0, text.length() - s.length());
                if (s1.isEmpty()) {
                    return new StaffRanks.Rank(index, null);
                }

                String qualifier = MAP_2.get(s1);
                if (qualifier != null) {
                    return new StaffRanks.Rank(index, qualifier);
                }

                if (s1.chars().allMatch(var1x -> var1x == s1.charAt(0)) && s1.length() <= 4) {
                    return new StaffRanks.Rank(index, null);
                }
            }
        }

        return rank;
    }

    public static void parseNames(String text, Map<String, String> map) {
        for (String s : text.split("[,;]+")) {
            String s1 = s.trim();
            int index = s1.indexOf(58);
            String s2 = index >= 0 ? s1.substring(0, index) : s1;
            String s3 = index >= 0 ? s1.substring(index + 1).trim() : "";

            for (String s4 : s2.trim().split("\\s+")) {
                if (!s4.isEmpty()) {
                    map.put(s4.toLowerCase(Locale.ROOT), s3);
                }
            }
        }
    }

    public static List<String> parseWords(String text) {
        ArrayList list = new ArrayList();

        for (String s : text.split("[,;\\s]+")) {
            String s1 = String.join("", words(s));
            if (!s1.isEmpty() && !list.contains(s1)) {
                list.add(s1);
            }
        }

        return list;
    }

    public static int rankColor(String text) {
        String s = String.join("", words(text));
        if (s.contains("owner") || s.contains("manager")) {
            return -34148;
        } else if (s.contains("admin") || s.contains("dev")) {
            return -28712;
        } else if (s.contains("mod")) {
            return -4158465;
        } else if (!s.contains("helper") && !s.contains("trial") && !s.contains("support")) {
            return !s.contains("builder") && !s.contains("team") ? -3954945 : -8523576;
        } else {
            return -7358209;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_fe(int color, boolean icon) {
    }

    @Environment(EnvType.CLIENT)
    public static record Data_im(String mode, Map<String, String> names, List<String> words, String symbols, boolean serverIcons) {
        public boolean stars() {
            return this.mode.equals("Star + rank") || this.mode.equals("Star");
        }

        public boolean ranks() {
            return this.mode.equals("Star + rank") || this.mode.equals("Rank");
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Rank(int index, String qualifier) {
    }

    @Environment(EnvType.CLIENT)
    public static record Staff(String rank, int color, int priority, boolean iconOnly) {
    }
}
