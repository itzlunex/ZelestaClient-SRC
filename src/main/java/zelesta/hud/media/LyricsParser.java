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

    public static List<MediaTracker.Line> parse(String text) {
        if (text != null && !text.isBlank()) {
            ArrayList list = new ArrayList();
            LyricsParser.Inner_ce inner = null;
            LyricsParser.Word word = null;
            boolean flag = false;
            boolean flag1 = false;
            int deltaLength = -1;
            int deltaLength2 = -1;
            int deltaLength3 = -1;

            for (String s : text.split("\n")) {
                String s1 = s.stripTrailing();
                if (!s1.isBlank() && !s1.stripLeading().startsWith("#")) {
                    int deltaLength4 = s1.length() - s1.stripLeading().length();
                    if (deltaLength3 >= 0) {
                        if (deltaLength4 > deltaLength3) {
                            continue;
                        }

                        deltaLength3 = -1;
                    }

                    String s2 = s1.substring(deltaLength4);
                    if (deltaLength4 == 0 && !s2.startsWith("- ")) {
                        flag = s2.equals("lines:");
                        flag1 = false;
                        if (isBlockScalar(s2)) {
                            deltaLength3 = 0;
                        }
                    } else if (flag) {
                        boolean flag2 = s2.startsWith("- ");
                        if (!flag2 || deltaLength >= 0 && deltaLength4 != deltaLength) {
                            if (flag2 && flag1 && inner != null && (deltaLength2 < 0 || deltaLength4 == deltaLength2)) {
                                deltaLength2 = deltaLength4;
                                word = new LyricsParser.Word();
                                inner.words.add(word);
                                s2 = s2.substring(2);
                                deltaLength4 += 2;
                            }
                        } else {
                            deltaLength = deltaLength4;
                            inner = new LyricsParser.Inner_ce();
                            list.add(inner);
                            word = null;
                            flag1 = false;
                            s2 = s2.substring(2);
                            deltaLength4 += 2;
                        }

                        if (inner != null) {
                            int index = s2.indexOf(58);
                            if (index > 0) {
                                String s3 = s2.substring(0, index).trim();
                                String s4 = s2.substring(index + 1).trim();
                                if (isBlockScalar(s2)) {
                                    deltaLength3 = deltaLength4;
                                } else {
                                    boolean flag3 = flag1 && word != null && deltaLength4 >= deltaLength2 + 2;
                                    if (s3.equals("words")) {
                                        flag1 = true;
                                        word = null;
                                    } else if (flag3) {
                                        assignWordField(word, s3, s4);
                                    } else {
                                        assignLineField(inner, s3, s4);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            return buildLines(list);
        } else {
            return List.of();
        }
    }

    private static void assignLineField(LyricsParser.Inner_ce inner, String text, String text2) {
        switch (text) {
            case "text":
                inner.text = unquote(text2);
                break;
            case "start_ms":
                inner.startMs = parseLongOrInvalid(text2);
                break;
            case "end_ms":
                inner.endMs = parseLongOrInvalid(text2);
        }
    }

    private static void assignWordField(LyricsParser.Word word, String text, String text2) {
        switch (text) {
            case "text":
                word.text = unquote(text2);
                break;
            case "start_ms":
                word.startMs = parseLongOrInvalid(text2);
                break;
            case "end_ms":
                word.endMs = parseLongOrInvalid(text2);
        }
    }

    private static boolean isBlockScalar(String text) {
        int index = text.indexOf(58);
        if (index <= 0) {
            return false;
        } else {
            String s = text.substring(index + 1).trim();
            return s.startsWith("|") || s.startsWith(">");
        }
    }

    private static List<MediaTracker.Line> buildLines(List<LyricsParser.Inner_ce> list) {
        ArrayList list2 = new ArrayList(list.size());

        for (int i = 0; i < list.size(); i++) {
            LyricsParser.Inner_ce inner = list.get(i);
            if (inner.startMs >= 0L) {
                long startMs = i + 1 < list.size() ? list.get(i + 1).startMs : -1L;
                long endMs = inner.endMs > inner.startMs
                    ? inner.endMs
                    : (startMs > inner.startMs ? startMs : inner.startMs + 4500L);
                String text = MediaTracker.sanitizeLyricText(inner.text);
                if (text.isEmpty()) {
                    list2.add(
                        new MediaTracker.Line(inner.startMs, endMs, MediaTracker.cueLabel(inner.text), new String[0], true)
                    );
                } else {
                    list2.add(buildLine(inner, endMs, text));
                }
            }
        }

        return list2;
    }

    private static String unquote(String text) {
        if (text.length() >= 2 && text.startsWith("'") && text.endsWith("'")) {
            return text.substring(1, text.length() - 1).replace("''", "'");
        } else {
            return text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"") ? unescape(text.substring(1, text.length() - 1)) : text;
        }
    }

    private static long parseLongOrInvalid(String text) {
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException numberFormatException) {
            return -1L;
        }
    }

    private static String unescape(String text) {
        StringBuilder builder = new StringBuilder(text.length());

        for (int i = 0; i < text.length(); i++) {
            char c0 = text.charAt(i);
            if (c0 == '\\' && i + 1 < text.length()) {
                char c1 = text.charAt(++i);
                switch (c1) {
                    case 'n':
                        builder.append('\n');
                        break;
                    case 't':
                        builder.append('\t');
                        break;
                    case 'u':
                        if (i + 4 < text.length()) {
                            builder.append((char)Integer.parseInt(text.substring(i + 1, i + 5), 16));
                            i += 4;
                        }
                        break;
                    default:
                        builder.append(c1);
                }
            } else {
                builder.append(c0);
            }
        }

        return builder.toString();
    }

    private static MediaTracker.Line buildLine(LyricsParser.Inner_ce inner, long endMs, String text) {
        ArrayList list = new ArrayList(inner.words.size());

        for (LyricsParser.Word word : inner.words) {
            if (word.startMs >= 0L && word.text != null && !word.text.isBlank()) {
                list.add(word);
            }
        }

        if (list.isEmpty()) {
            return new MediaTracker.Line(inner.startMs, endMs, text, text.split("\\s+"), false);
        } else {
            int k = list.size();
            String[] words = new String[k];
            long[] wordStartMs = new long[k];
            long[] wordEndMs = new long[k];

            for (int i = 0; i < k; i++) {
                LyricsParser.Word word = (LyricsParser.Word)list.get(i);
                long j = i + 1 < k ? ((LyricsParser.Word)list.get(i + 1)).startMs : endMs;
                words[i] = word.text.trim();
                wordStartMs[i] = word.startMs;
                wordEndMs[i] = word.endMs > word.startMs ? word.endMs : Math.max(word.startMs + 1L, j);
            }

            return new MediaTracker.Line(inner.startMs, endMs, text, words, false, wordStartMs, wordEndMs);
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
