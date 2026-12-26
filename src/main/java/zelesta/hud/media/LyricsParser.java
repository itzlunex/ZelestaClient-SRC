package zelesta.hud.media;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class LyricsParser {
    private static final long LONG_VALUE = 4500L;

    private LyricsParser() {
    }

    public static List<MediaTracker.Line> parse(String var0) {
        if (var0 != null && !var0.isBlank()) {
            ArrayList arraylist = new ArrayList();
            LyricsParser.Inner_ce lyricsparser$inner_ce = null;
            LyricsParser.Word lyricsparser$word = null;
            boolean flag = false;
            boolean flag1 = false;
            int i = -1;
            int j = -1;
            int k = -1;

            for (String s : var0.split("\n")) {
                String s1 = s.stripTrailing();
                if (!s1.isBlank() && !s1.stripLeading().startsWith("#")) {
                    int l = s1.length() - s1.stripLeading().length();
                    if (k >= 0) {
                        if (l > k) {
                            continue;
                        }

                        k = -1;
                    }

                    String s2 = s1.substring(l);
                    if (l == 0 && !s2.startsWith("- ")) {
                        flag = s2.equals("lines:");
                        flag1 = false;
                        if (priv_aaao(s2)) {
                            k = 0;
                        }
                    } else if (flag) {
                        boolean flag2 = s2.startsWith("- ");
                        if (!flag2 || i >= 0 && l != i) {
                            if (flag2 && flag1 && lyricsparser$inner_ce != null && (j < 0 || l == j)) {
                                j = l;
                                lyricsparser$word = new LyricsParser.Word();
                                lyricsparser$inner_ce.words.add(lyricsparser$word);
                                s2 = s2.substring(2);
                                l += 2;
                            }
                        } else {
                            i = l;
                            lyricsparser$inner_ce = new LyricsParser.Inner_ce();
                            arraylist.add(lyricsparser$inner_ce);
                            lyricsparser$word = null;
                            flag1 = false;
                            s2 = s2.substring(2);
                            l += 2;
                        }

                        if (lyricsparser$inner_ce != null) {
                            int i1 = s2.indexOf(58);
                            if (i1 > 0) {
                                String s3 = s2.substring(0, i1).trim();
                                String s4 = s2.substring(i1 + 1).trim();
                                if (priv_aaao(s2)) {
                                    k = l;
                                } else {
                                    boolean flag3 = flag1 && lyricsparser$word != null && l >= j + 2;
                                    if (s3.equals("words")) {
                                        flag1 = true;
                                        lyricsparser$word = null;
                                    } else if (flag3) {
                                        priv_aap(lyricsparser$word, s3, s4);
                                    } else {
                                        priv_bbao(lyricsparser$inner_ce, s3, s4);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            return priv_jap(arraylist);
        } else {
            return List.of();
        }
    }

    private static void priv_bbao(LyricsParser.Inner_ce var0, String var1, String var2) {
        switch (var1) {
            case "text":
                var0.text = priv_tap(var2);
                break;
            case "start_ms":
                var0.startMs = priv_bap(var2);
                break;
            case "end_ms":
                var0.endMs = priv_bap(var2);
        }
    }

    private static void priv_aap(LyricsParser.Word var0, String var1, String var2) {
        switch (var1) {
            case "text":
                var0.text = priv_tap(var2);
                break;
            case "start_ms":
                var0.startMs = priv_bap(var2);
                break;
            case "end_ms":
                var0.endMs = priv_bap(var2);
        }
    }

    private static boolean priv_aaao(String var0) {
        int i = var0.indexOf(58);
        if (i <= 0) {
            return false;
        } else {
            String s = var0.substring(i + 1).trim();
            return s.startsWith("|") || s.startsWith(">");
        }
    }

    private static List<MediaTracker.Line> priv_jap(List<LyricsParser.Inner_ce> var0) {
        ArrayList arraylist = new ArrayList(var0.size());

        for (int i = 0; i < var0.size(); i++) {
            LyricsParser.Inner_ce lyricsparser$inner_ce = var0.get(i);
            if (lyricsparser$inner_ce.startMs >= 0L) {
                long j = i + 1 < var0.size() ? var0.get(i + 1).startMs : -1L;
                long k = lyricsparser$inner_ce.endMs > lyricsparser$inner_ce.startMs
                    ? lyricsparser$inner_ce.endMs
                    : (j > lyricsparser$inner_ce.startMs ? j : lyricsparser$inner_ce.startMs + 4500L);
                String s = MediaTracker.sanitizeLyricText(lyricsparser$inner_ce.text);
                if (s.isEmpty()) {
                    arraylist.add(
                        new MediaTracker.Line(lyricsparser$inner_ce.startMs, k, MediaTracker.cueLabel(lyricsparser$inner_ce.text), new String[0], true)
                    );
                } else {
                    arraylist.add(priv_hap(lyricsparser$inner_ce, k, s));
                }
            }
        }

        return arraylist;
    }

    private static String priv_tap(String var0) {
        if (var0.length() >= 2 && var0.startsWith("'") && var0.endsWith("'")) {
            return var0.substring(1, var0.length() - 1).replace("''", "'");
        } else {
            return var0.length() >= 2 && var0.startsWith("\"") && var0.endsWith("\"") ? priv_cap(var0.substring(1, var0.length() - 1)) : var0;
        }
    }

    private static long priv_bap(String var0) {
        try {
            return Long.parseLong(var0);
        } catch (NumberFormatException var2) {
            return -1L;
        }
    }

    private static String priv_cap(String var0) {
        StringBuilder stringbuilder = new StringBuilder(var0.length());

        for (int i = 0; i < var0.length(); i++) {
            char c0 = var0.charAt(i);
            if (c0 == '\\' && i + 1 < var0.length()) {
                char c1 = var0.charAt(++i);
                switch (c1) {
                    case 'n':
                        stringbuilder.append('\n');
                        break;
                    case 't':
                        stringbuilder.append('\t');
                        break;
                    case 'u':
                        if (i + 4 < var0.length()) {
                            stringbuilder.append((char)Integer.parseInt(var0.substring(i + 1, i + 5), 16));
                            i += 4;
                        }
                        break;
                    default:
                        stringbuilder.append(c1);
                }
            } else {
                stringbuilder.append(c0);
            }
        }

        return stringbuilder.toString();
    }

    private static MediaTracker.Line priv_hap(LyricsParser.Inner_ce var0, long var1, String var3) {
        ArrayList arraylist = new ArrayList(var0.words.size());

        for (LyricsParser.Word lyricsparser$word : var0.words) {
            if (lyricsparser$word.startMs >= 0L && lyricsparser$word.text != null && !lyricsparser$word.text.isBlank()) {
                arraylist.add(lyricsparser$word);
            }
        }

        if (arraylist.isEmpty()) {
            return new MediaTracker.Line(var0.startMs, var1, var3, var3.split("\\s+"), false);
        } else {
            int k = arraylist.size();
            String[] astring = new String[k];
            long[] along = new long[k];
            long[] along1 = new long[k];

            for (int i = 0; i < k; i++) {
                LyricsParser.Word lyricsparser$word1 = (LyricsParser.Word)arraylist.get(i);
                long j = i + 1 < k ? ((LyricsParser.Word)arraylist.get(i + 1)).startMs : var1;
                astring[i] = lyricsparser$word1.text.trim();
                along[i] = lyricsparser$word1.startMs;
                along1[i] = lyricsparser$word1.endMs > lyricsparser$word1.startMs ? lyricsparser$word1.endMs : Math.max(lyricsparser$word1.startMs + 1L, j);
            }

            return new MediaTracker.Line(var0.startMs, var1, var3, astring, false, along, along1);
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_ce {
        public String text = "";
        public long startMs = -1L;
        public long endMs = -1L;
        public final List<LyricsParser.Word> words = new ArrayList<>();
    }

    @Environment(EnvType.CLIENT)
    private static final class Word {
        public String text;
        public long startMs = -1L;
        public long endMs = -1L;
    }
}
