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

    public static String label(String var0, String var1) {
        String s = MAP.get(var0);
        String s1 = s != null ? s : (var0.isEmpty() ? "Staff" : Character.toUpperCase(var0.charAt(0)) + var0.substring(1));
        if (var1 != null && !s1.startsWith(var1)) {
            return var1.endsWith("-") ? var1 + s1 : var1 + " " + s1;
        } else {
            return s1;
        }
    }

    public static List<String> words(String var0) {
        String s = Normalizer.normalize(var0, Form.NFKC).toLowerCase(Locale.ROOT);
        ArrayList arraylist = new ArrayList();
        StringBuilder stringbuilder = new StringBuilder();
        int i = 0;

        while (i < s.length()) {
            int j = s.codePointAt(i);
            i += Character.charCount(j);
            if (j == 167) {
                i += i < s.length() ? Character.charCount(s.codePointAt(i)) : 0;
                j = 32;
            }

            int k = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡʏᴢ".indexOf(j);
            char c0 = k >= 0 ? "abcdefghijklmnopqrstuvwyz".charAt(k) : (j < 128 ? (char)j : 0);
            if (c0 >= 'a' && c0 <= 'z') {
                stringbuilder.append(c0);
            } else if (!stringbuilder.isEmpty()) {
                arraylist.add(stringbuilder.toString());
                stringbuilder.setLength(0);
            }
        }

        if (!stringbuilder.isEmpty()) {
            arraylist.add(stringbuilder.toString());
        }

        return arraylist;
    }

    public static boolean icon(int var0) {
        return var0 >= 57344 && var0 <= 63743 || var0 >= 983040 && var0 <= 1048573 || var0 >= 1048576 && var0 <= 1114109;
    }

    public static String withoutName(String var0, String var1) {
        StringBuilder stringbuilder = new StringBuilder(var0.length());
        String s = var0.toLowerCase(Locale.ROOT);
        String s1 = var1.toLowerCase(Locale.ROOT);
        int i = 0;

        for (int j = s.indexOf(s1); j >= 0; j = s.indexOf(s1, i)) {
            stringbuilder.append(var0, i, j).append(' ');
            i = j + s1.length();
        }

        return stringbuilder.append(var0, i, var0.length()).toString();
    }

    public static StaffRanks.Staff classify(String var0, Text var1, Text var2, Text var3, String var4, StaffRanks.Data_im var5) {
        if (var0 != null && !var0.isEmpty()) {
            String s = var5.names().get(var0.toLowerCase(Locale.ROOT));
            StaffRanks.Data_fe staffranks$data_fe = null;
            if (var5.stars()) {
                for (Text text : new Text[]{var1, var2, var3}) {
                    StaffRanks.Data_fe staffranks$data_fe1 = priv_cta(text, var5);
                    if (staffranks$data_fe1 != null && (staffranks$data_fe == null || staffranks$data_fe.icon() && !staffranks$data_fe1.icon())) {
                        staffranks$data_fe = staffranks$data_fe1;
                    }
                }
            }

            StaffRanks.Rank staffranks$rank1 = null;
            if (var5.ranks()) {
                String s8 = priv_hta(var1);
                String s9 = priv_hta(var2);
                String s10 = priv_hta(var3);
                String s4 = var4 == null ? "" : var4;
                String s5 = s8 + " " + s9 + " " + s10 + " " + s4;
                staffranks$rank1 = rank(withoutName(s5, var0), var5.words());
            }

            String s6 = var5.mode();

            boolean flag = switch (s6) {
                case "Star" -> staffranks$data_fe != null;
                case "Rank" -> staffranks$rank1 != null;
                case "Names only" -> false;
                default -> staffranks$data_fe != null || staffranks$rank1 != null;
            };
            if (s == null && !flag) {
                return null;
            } else {
                List list = var5.words();
                String s7;
                int i;
                if (staffranks$rank1 != null) {
                    s7 = label((String)list.get(staffranks$rank1.index()), staffranks$rank1.qualifier());
                    i = list.size() - staffranks$rank1.index();
                } else if (s != null && !s.isEmpty()) {
                    StaffRanks.Rank staffranks$rank = rank(s, list);
                    s7 = pretty(s, list);
                    i = staffranks$rank != null ? list.size() - staffranks$rank.index() : 1;
                } else {
                    s7 = "";
                    i = staffranks$data_fe != null ? 1 : 0;
                }

                boolean flag1 = staffranks$data_fe != null && staffranks$data_fe.icon() && staffranks$rank1 == null && s == null;
                return new StaffRanks.Staff(s7, staffranks$data_fe != null ? staffranks$data_fe.color() : 0, i, flag1);
            }
        } else {
            return null;
        }
    }

    public static StaffRanks.Rank rank(String var0, List<String> var1) {
        List list = words(var0);
        StaffRanks.Rank staffranks$rank = null;

        for (int i = 0; i < list.size(); i++) {
            staffranks$rank = priv_jta(staffranks$rank, (String)list.get(i), var1);
            if (i + 1 < list.size()) {
                staffranks$rank = priv_jta(staffranks$rank, (String)list.get(i) + (String)list.get(i + 1), var1);
            }
        }

        return staffranks$rank;
    }

    private static StaffRanks.Data_fe priv_cta(Text var0, StaffRanks.Data_im var1) {
        if (var0 == null) {
            return null;
        } else {
            StaffRanks.Data_fe[] astaffranks$data_fe = new StaffRanks.Data_fe[]{null};
            StaffRanks.Data_fe staffranks$data_fe = (StaffRanks.Data_fe)var0.visit((var2x, var3x) -> {
                TextColor textcolor = var2x.getColor();
                int i = textcolor != null ? 0xFF000000 | textcolor.getRgb() : 0;
                int j = 0;

                while (j < var3x.length()) {
                    int k = var3x.codePointAt(j);
                    j += Character.charCount(k);
                    if (k == 167 && j < var3x.length()) {
                        Formatting formatting = Formatting.byCode(var3x.charAt(j));
                        if (formatting != null && formatting.getColorValue() != null) {
                            i = 0xFF000000 | formatting.getColorValue();
                        } else if (formatting == Formatting.RESET) {
                            i = textcolor != null ? 0xFF000000 | textcolor.getRgb() : 0;
                        }

                        j++;
                    } else {
                        if (var1.symbols().indexOf(k) >= 0) {
                            return Optional.of(new StaffRanks.Data_fe(i, false));
                        }

                        if (var1.serverIcons() && icon(k) && astaffranks$data_fe[0] == null) {
                            astaffranks$data_fe[0] = new StaffRanks.Data_fe(i, true);
                        }
                    }
                }

                return Optional.empty();
            }, Style.EMPTY).orElse(null);
            return staffranks$data_fe != null ? staffranks$data_fe : astaffranks$data_fe[0];
        }
    }

    private static String priv_hta(Text var0) {
        return var0 == null ? "" : var0.getString();
    }

    public static String pretty(String var0, List<String> var1) {
        StaffRanks.Rank staffranks$rank = rank(var0, var1);
        if (staffranks$rank != null && String.join("", words(var0)).length() <= var1.get(staffranks$rank.index()).length() + 9) {
            return label(var1.get(staffranks$rank.index()), staffranks$rank.qualifier());
        } else {
            StringBuilder stringbuilder = new StringBuilder();

            for (String s : var0.trim().split("\\s+")) {
                if (!s.isEmpty()) {
                    stringbuilder.append(stringbuilder.isEmpty() ? "" : " ").append(Character.toUpperCase(s.charAt(0))).append(s.substring(1));
                }
            }

            return stringbuilder.toString();
        }
    }

    public static boolean media(String var0, Text var1, Text var2, String var3) {
        if (var0 != null && !var0.isEmpty()) {
            String s = priv_hta(var1);
            int i = s.toLowerCase(Locale.ROOT).indexOf(var0.toLowerCase(Locale.ROOT));
            String s5 = i >= 0 ? s.substring(0, i) : s;
            String s3 = priv_hta(var2);
            String s1 = s5 + " " + s3;
            if (s1.indexOf(128249) < 0) {
                String s4 = var3 == null ? "" : var3;
                if (rank(withoutName(s1 + " " + s4, var0), LIST) == null) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static StaffRanks.Rank priv_jta(StaffRanks.Rank var0, String var1, List<String> var2) {
        if (var1.length() > 3 && var1.endsWith("s")) {
            var0 = priv_jta(var0, var1.substring(0, var1.length() - 1), var2);
        }

        int i = var0 == null ? var2.size() : var0.index();

        for (int j = 0; j < i; j++) {
            String s = var2.get(j);
            if (!s.isEmpty() && var1.endsWith(s)) {
                String s1 = var1.substring(0, var1.length() - s.length());
                if (s1.isEmpty()) {
                    return new StaffRanks.Rank(j, null);
                }

                String s2 = MAP_2.get(s1);
                if (s2 != null) {
                    return new StaffRanks.Rank(j, s2);
                }

                if (s1.chars().allMatch(var1x -> var1x == s1.charAt(0)) && s1.length() <= 4) {
                    return new StaffRanks.Rank(j, null);
                }
            }
        }

        return var0;
    }

    public static void parseNames(String var0, Map<String, String> var1) {
        for (String s : var0.split("[,;]+")) {
            String s1 = s.trim();
            int i = s1.indexOf(58);
            String s2 = i >= 0 ? s1.substring(0, i) : s1;
            String s3 = i >= 0 ? s1.substring(i + 1).trim() : "";

            for (String s4 : s2.trim().split("\\s+")) {
                if (!s4.isEmpty()) {
                    var1.put(s4.toLowerCase(Locale.ROOT), s3);
                }
            }
        }
    }

    public static List<String> parseWords(String var0) {
        ArrayList arraylist = new ArrayList();

        for (String s : var0.split("[,;\\s]+")) {
            String s1 = String.join("", words(s));
            if (!s1.isEmpty() && !arraylist.contains(s1)) {
                arraylist.add(s1);
            }
        }

        return arraylist;
    }

    public static int rankColor(String var0) {
        String s = String.join("", words(var0));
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
