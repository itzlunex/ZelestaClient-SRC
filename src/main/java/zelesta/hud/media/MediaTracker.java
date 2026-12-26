package zelesta.hud.media;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.sun.jna.Platform;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.BaseTSD.ULONG_PTR;
import com.sun.jna.platform.win32.WinDef.DWORD;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinDef.WORD;
import com.sun.jna.platform.win32.WinUser.INPUT;
import com.sun.jna.ptr.IntByReference;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage.Format;
import zelesta.hud.ZelestaHud;

@Environment(EnvType.CLIENT)
public final class MediaTracker {
    private static final int INT_VALUE = 176;
    private static final int INT_VALUE_2 = 177;
    private static final int INT_VALUE_3 = 179;
    private static final int INT_VALUE_4 = 2;
    private static final String TEXT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private static final Map<String, Integer> MAP = new ConcurrentHashMap<>();
    private static final String TEXT_2 = "zelesta/1.0.0 (https://github.com/zelesta)";
    private static final int INT_VALUE_5 = 2;
    private static final long LONG_VALUE = 3L;
    private static final Pattern PATTERN = Pattern.compile("\\s*[|—-]\\s*[^|—-]*SoundCloud$");
    private static final Pattern PATTERN_2 = Pattern.compile("^[▶►]?\\s*(?:(?:Stream|Strumieniuj)\\s+)?");
    private static final Pattern PATTERN_3 = Pattern.compile("^(.+?)\\s+(?:by|autora)\\s+(.+)$");
    private static volatile MediaTracker.Track track = MediaTracker.Track.NONE;
    private static volatile MediaTracker.Mode_u modeU = MediaTracker.Mode_u.ANY;
    private static volatile long longValue;
    private static ScheduledExecutorService scheduledExecutorService;
    private static volatile int intValue;
    private static volatile MediaTracker.Track track2;
    private static volatile String text;
    private static volatile String text2 = "";
    private static volatile String text3 = "";
    private static volatile String text4 = "";
    private static volatile Identifier identifier = null;
    private static final Map<String, Identifier> MAP_2 = new ConcurrentHashMap<>();
    private static volatile String text5 = "";
    private static volatile List<MediaTracker.Line> list = null;
    private static volatile long longValue2;
    private static volatile MediaTracker.Data_cp dataCp;
    private static final long LONG_VALUE_2 = 250L;
    private static final long LONG_VALUE_3 = 1200L;
    private static final long LONG_VALUE_4 = 2600L;
    private static final Pattern PATTERN_4 = Pattern.compile("\\s*\\[(\\d{1,6}):(\\d{1,2})(?:\\.(\\d{1,3}))?\\]");
    private static final long LONG_VALUE_5 = 215L;
    private static final long LONG_VALUE_6 = 160L;
    private static final double DOUBLE_VALUE = 1.25;
    private static final String TEXT_3 = "aeiouyàáâãäåæèéêëìíîïòóôõöøùúûüýÿąęóаеёиоуыэюяіїєőű";

    private MediaTracker() {
    }

    public static void next() {
        priv_zar(16, 176);
        if (scheduledExecutorService != null) {
            scheduledExecutorService.schedule(MediaTracker::priv_dar, 150L, TimeUnit.MILLISECONDS);
        }
    }

    public static MediaTracker.Track parse(String var0, String var1, MediaTracker.Mode_u var2) {
        boolean flag = var0.equals("spotify.exe");
        if (flag && var2 != MediaTracker.Mode_u.YOUTUBE) {
            String s3 = var1.toLowerCase(Locale.ROOT);
            if (s3.startsWith("spotify")) {
                return new MediaTracker.Track("", "Spotify", false, "Spotify");
            } else {
                int l = var1.indexOf(" - ");
                return l > 0
                    ? new MediaTracker.Track(var1.substring(0, l).trim(), var1.substring(l + 3).trim(), true, "Spotify")
                    : new MediaTracker.Track("", var1, true, "Spotify");
            }
        } else {
            Predicate predicate = var0x -> var0x.equals("chrome.exe")
                    || var0x.equals("msedge.exe")
                    || var0x.equals("firefox.exe")
                    || var0x.equals("opera.exe")
                    || var0x.equals("browser.exe")
                    || var0x.equals("yandex.exe")
                    || var0x.equals("brave.exe")
                    || var0x.equals("vivaldi.exe")
                    || var0x.equals("arc.exe")
                    || var0x.equals("zen.exe");
            if (predicate.test(var0) && var2 != MediaTracker.Mode_u.SPOTIFY) {
                String s = var1.replaceAll(" [—-] (Google Chrome|Microsoft Edge|Mozilla Firefox|Opera|Яндекс Браузер|Brave|Vivaldi|Arc|Zen Browser|Zen)$", "");
                s = s.replaceFirst("^\\(\\d+\\)\\s*", "").trim();
                if (s.endsWith(" - YouTube Music")) {
                    String s6 = s.substring(0, s.length() - " - YouTube Music".length()).trim();
                    int i1 = s6.lastIndexOf(" • ");
                    return i1 > 0
                        ? new MediaTracker.Track(s6.substring(i1 + 3).trim(), cleanTitle(s6.substring(0, i1).trim()), true, "YouTube Music")
                        : new MediaTracker.Track("", cleanTitle(s6), true, "YouTube Music");
                }

                if (s.endsWith(" - YouTube") || s.endsWith(" | YouTube") || s.endsWith(" • YouTube")) {
                    String s5 = s.replaceAll(" [—-|•] YouTube$", "").trim();
                    String s7 = s5.contains(" - ") ? " - " : (s5.contains(" – ") ? " – " : (s5.contains(" — ") ? " — " : null));
                    if (s7 != null) {
                        int j1 = s5.indexOf(s7);
                        String s9 = s5.substring(0, j1).trim();
                        String s10 = cleanTitle(s5.substring(j1 + s7.length()).trim());
                        return new MediaTracker.Track(s9, s10, true, "YouTube");
                    }

                    return new MediaTracker.Track("", cleanTitle(s5), true, "YouTube");
                }

                if (s.endsWith("SoundCloud")) {
                    String s4 = PATTERN.matcher(s).replaceFirst("");
                    s4 = PATTERN_2.matcher(s4).replaceFirst("").trim();
                    if (s4.isEmpty()) {
                        return null;
                    }

                    Matcher matcher = PATTERN_3.matcher(s4);
                    String s8 = matcher.matches() ? matcher.group(2).trim() : "";
                    String s2 = matcher.matches() ? matcher.group(1).trim() : s4;
                    int k = s2.indexOf(" - ");
                    if (k > 0) {
                        return new MediaTracker.Track(s2.substring(0, k).trim(), cleanTitle(s2.substring(k + 3).trim()), true, "SoundCloud");
                    }

                    return new MediaTracker.Track(s8, cleanTitle(s2), true, "SoundCloud");
                }

                if (s.endsWith(" - Spotify") || s.contains("Spotify – Web Player") || s.contains("Spotify - Web Player") || s.startsWith("Spotify - ")) {
                    String s1 = s.replaceAll(" [—-] Spotify.*$", "").trim();
                    int i = s1.indexOf(" • ");
                    if (i > 0) {
                        return new MediaTracker.Track(s1.substring(i + 3).trim(), cleanTitle(s1.substring(0, i).trim()), true, "Spotify");
                    }

                    int j = s1.indexOf(" - ");
                    if (j > 0) {
                        return new MediaTracker.Track(s1.substring(0, j).trim(), cleanTitle(s1.substring(j + 3).trim()), true, "Spotify");
                    }

                    if (!s1.isEmpty() && !s1.equalsIgnoreCase("Spotify") && !s1.contains("Web Player")) {
                        return new MediaTracker.Track("", cleanTitle(s1), true, "Spotify");
                    }
                }
            }

            return null;
        }
    }

    public static void override(MediaTracker.Track var0) {
        track2 = var0;
    }

    public static void getPrevious() {
        priv_zar(17, 177);
        if (scheduledExecutorService != null) {
            scheduledExecutorService.schedule(MediaTracker::priv_dar, 150L, TimeUnit.MILLISECONDS);
        }
    }

    public static long displayEndMs(MediaTracker.Line var0) {
        long i = vocalEndMs(var0) + 1200L;
        return var0.endMs() - i >= 2600L ? i : var0.endMs();
    }

    public static boolean isInstrumentalText(String var0) {
        if (var0 == null) {
            return true;
        } else {
            String s = var0.trim();
            if (s.isEmpty()) {
                return true;
            } else {
                String s1 = s.replaceAll("^[\\(\\[\\{\\s]+|[\\)\\]\\}\\s]+$", "").trim().toLowerCase(Locale.ROOT);
                if (s1.isEmpty()) {
                    return true;
                } else if (s1.matches(
                    "^(sounds?|music|instrumental(\\s*break)?|guitar(\\s*solo)?|drum(\\s*solo)?|piano(\\s*solo)?|sax(ophone)?(\\s*solo)?|solo|intro(duction)?|outro|applause|cheering|cheers|laughter|laughing|whistling|beatboxing?|interlude|bridge|silence|pause|drop|break|vocalizing|ambient(\\s*sounds?)?|crowd|horns?)$"
                )) {
                    return true;
                } else {
                    boolean flag = true;

                    for (int i = 0; i < s1.length(); i++) {
                        char c0 = s1.charAt(i);
                        if (Character.isLetterOrDigit(c0)) {
                            flag = false;
                            break;
                        }
                    }

                    return flag;
                }
            }
        }
    }

    public static int lineIndexAt(List<MediaTracker.Line> var0, long var1) {
        int i = -1;
        int j = 0;

        while (j < var0.size() && var0.get(j).startMs() <= var1) {
            i = j++;
        }

        return i;
    }

    public static List<MediaTracker.Line> parseRawLrcString(String var0) {
        if (var0 != null && !var0.trim().isEmpty()) {
            var0 = priv_war(var0);
            ArrayList arraylist = new ArrayList();
            ArrayList arraylist1 = new ArrayList();

            @Environment(EnvType.CLIENT)
            record Data_ao(long timeMs, String text) {
            }

            for (String s : var0.split("\n")) {
                Matcher matcher = PATTERN_4.matcher(s);
                ArrayList<Long> arraylist2 = new ArrayList<>();

                int i;
                for (i = 0; matcher.region(i, s.length()).lookingAt(); i = matcher.end()) {
                    long j = Long.parseLong(matcher.group(1));
                    long k = Long.parseLong(matcher.group(2));
                    String s1 = matcher.group(3);
                    long l = s1 == null ? 0L : Long.parseLong((s1 + "00").substring(0, 3));
                    arraylist2.add(j * 60000L + k * 1000L + l);
                }

                String s5 = s.substring(i).trim();

                for (long l1 : arraylist2) {
                    arraylist1.add(new Data_ao(l1, s5));
                }
            }

            arraylist1.sort(Comparator.comparingLong(Data_ao::timeMs));
            int i1 = 0;

            while (i1 < arraylist1.size()) {
                long j1 = ((Data_ao)arraylist1.get(i1)).timeMs();
                ArrayList arraylist3 = new ArrayList();
                String s2 = "";

                do {
                    String s3 = ((Data_ao)arraylist1.get(i1++)).text();
                    String s4 = sanitizeLyricText(s3);
                    if (!s4.isEmpty()) {
                        if (!arraylist3.contains(s4)) {
                            arraylist3.add(s4);
                        }
                    } else if (s2.isEmpty()) {
                        s2 = cueLabel(s3);
                    }
                } while (i1 < arraylist1.size() && ((Data_ao)arraylist1.get(i1)).timeMs() == j1);

                long k1 = i1 < arraylist1.size() ? ((Data_ao)arraylist1.get(i1)).timeMs() : j1 + 4500L;
                if (!arraylist3.isEmpty()) {
                    String s6 = String.join(" ", arraylist3);
                    arraylist.add(new MediaTracker.Line(j1, k1, s6, s6.split("\\s+"), false));
                } else if (!s2.isEmpty()) {
                    arraylist.add(new MediaTracker.Line(j1, k1, s2, new String[0], true));
                }
            }

            return arraylist;
        } else {
            return List.of();
        }
    }

    public static boolean hasSyncedLyrics(MediaTracker.Track var0) {
        if (var0 != null && var0.present()) {
            List listx = lyrics(var0);
            return listx != null && !listx.isEmpty();
        } else {
            return false;
        }
    }

    public static int durationSec(MediaTracker.Track var0) {
        if (var0 != null && var0.present()) {
            String s = (var0.artist() + ":::" + var0.message()).toLowerCase(Locale.ROOT);
            Integer integer = MAP.get(s);
            return integer != null && integer > 5 ? integer : 180;
        } else {
            return 180;
        }
    }

    public static String cueLabel(String var0) {
        if (var0 == null) {
            return "";
        } else {
            String s = var0.replaceAll("[\\(\\)\\[\\]\\{\\}]", " ").replaceAll("\\s+", " ").trim().toLowerCase(Locale.ROOT);

            for (int i = 0; i < s.length(); i++) {
                if (Character.isLetterOrDigit(s.charAt(i))) {
                    return s;
                }
            }

            return "";
        }
    }

    private static MediaTracker.Data_cp priv_har(MediaTracker.Track var0, long var1, long var3, MediaTracker.Data_cp var5) {
        long i = TimeUnit.SECONDS.toMillis(var1);
        boolean flag = var0.isPlaying();
        long j = i;
        if (var5 != null && var5.matches(var0) && var5.playing() && flag) {
            long k = var5.at(var3);
            if (i == var5.reportedMs()) {
                j = k;
            } else {
                if (i == var5.reportedMs() + 1000L) {
                    j = i + Math.min(250L, (var3 - var5.sampledAt()) / 2L);
                }

                if (Math.abs(j - k) <= 250L) {
                    j = k;
                }
            }
        }

        return new MediaTracker.Data_cp(var0, i, j, var3, flag);
    }

    public static boolean supported() {
        return Platform.isWindows();
    }

    private static long priv_jar() {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime());
    }

    private static String priv_rar(HWND var0) {
        IntByReference intbyreference = new IntByReference();
        User32.INSTANCE.GetWindowThreadProcessId(var0, intbyreference);
        Optional optional = ProcessHandle.of((long)intbyreference.getValue()).flatMap(var0x -> var0x.info().command());
        if (optional.isEmpty()) {
            return "";
        } else {
            String s = (String)optional.get();
            int i = Math.max(s.lastIndexOf(92), s.lastIndexOf(47));
            return s.substring(i + 1).toLowerCase(Locale.ROOT);
        }
    }

    private static void priv_zar(int var0, int var1) {
        String s = text;
        ScheduledExecutorService scheduledexecutorservice = scheduledExecutorService;
        if (s != null && scheduledexecutorservice != null) {
            scheduledexecutorservice.execute(() -> {
                try {
                    if (!WindowsMedia.command(s, var0)) {
                        priv_kas(var1);
                    }
                } catch (Throwable var4) {
                    priv_kas(var1);
                }
            });
        } else {
            priv_kas(var1);
        }
    }

    private static synchronized void priv_kar() {
        if (scheduledExecutorService == null) {
            scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(var0 -> {
                Thread thread = new Thread(var0, "zelesta Now Playing");
                thread.setDaemon(true);
                return thread;
            });
            scheduledExecutorService.scheduleWithFixedDelay(MediaTracker::priv_dar, 0L, 200L, TimeUnit.MILLISECONDS);
        }
    }

    private static void priv_kas(int var0) {
        if (supported()) {
            try {
                priv_has(var0, 0);
                priv_has(var0, 2);
                longValue = System.currentTimeMillis();
                if (scheduledExecutorService != null) {
                    scheduledExecutorService.schedule(MediaTracker::priv_dar, 350L, TimeUnit.MILLISECONDS);
                }
            } catch (Throwable var2) {
                ZelestaHud.LOGGER.warn("[zelesta] media keys are unavailable: {}", var2.toString());
            }
        }
    }

    private static MediaTracker.Track priv_qar(MediaTracker.Mode_u var0) {
        MediaTracker.Track[] amediatracker$track = new MediaTracker.Track[]{MediaTracker.Track.NONE};
        char[] achar = new char[256];
        User32.INSTANCE.EnumWindows((var3, var4) -> {
            if (!User32.INSTANCE.IsWindowVisible(var3)) {
                return true;
            } else {
                int i = User32.INSTANCE.GetWindowTextLength(var3);
                if (i > 0 && i <= 512) {
                    char[] acharx = new char[i + 1];
                    User32.INSTANCE.GetWindowText(var3, acharx, acharx.length);
                    String s = new String(acharx).replace(String.valueOf('\u0000'), "").trim();
                    if (s.isEmpty()) {
                        return true;
                    }

                    User32.INSTANCE.GetClassName(var3, achar, achar.length);
                    String s1 = new String(achar).replace(String.valueOf('\u0000'), "").trim();
                    if ("Chrome_WidgetWin_0".equalsIgnoreCase(s1) || "Chrome_WidgetWin_1".equalsIgnoreCase(s1)) {
                        String s2 = priv_rar(var3);
                        if (s2.equalsIgnoreCase("spotify.exe")) {
                            if (s.equalsIgnoreCase("Spotify") || s.startsWith("Spotify Free") || s.startsWith("Spotify Premium")) {
                                amediatracker$track[0] = MediaTracker.Track.NONE;
                                return false;
                            }

                            if (s.contains(" - ")) {
                                int j = s.indexOf(" - ");
                                String s3 = s.substring(0, j).trim();
                                String s4 = s.substring(j + 3).trim();
                                amediatracker$track[0] = new MediaTracker.Track(s3, s4, true, "Spotify");
                                return false;
                            }
                        }
                    }

                    String s5 = priv_rar(var3);
                    MediaTracker.Track mediatracker$track = parse(s5, s, var0);
                    if (mediatracker$track != null) {
                        amediatracker$track[0] = mediatracker$track;
                        return !mediatracker$track.isPlaying();
                    }
                }

                return true;
            }
        }, null);
        return amediatracker$track[0];
    }

    private static void priv_dar() {
        if (System.currentTimeMillis() - longValue <= 5000L) {
            try {
                MediaTracker.Track mediatracker$track = null;

                try {
                    WindowsMedia.Session windowsmedia$session = null;
                    MediaTracker.Track mediatracker$track1 = null;

                    for (WindowsMedia.Session windowsmedia$session1 : WindowsMedia.sessions()) {
                        String s = windowsmedia$session1.owner();
                        String s1 = windowsmedia$session1.title().trim();
                        String s2 = windowsmedia$session1.artist().trim();
                        boolean flag = windowsmedia$session1.playing();
                        String s3 = s2.toLowerCase(Locale.ROOT);
                        boolean flag1 = s2.isEmpty()
                            || s3.contains("youtube")
                            || s3.contains("soundcloud")
                            || s3.contains("spotify")
                            || s3.contains("chrome")
                            || s3.contains("edge")
                            || s3.contains("firefox");
                        if (flag1 && (s1.contains(" - ") || s1.contains(" – ") || s1.contains(" — "))) {
                            String s4 = s1.contains(" - ") ? " - " : (s1.contains(" – ") ? " – " : " — ");
                            int i = s1.indexOf(s4);
                            s2 = s1.substring(0, i).trim();
                            s1 = s1.substring(i + s4.length()).trim();
                        }

                        s1 = cleanTitle(s1);
                        MediaTracker.Track mediatracker$track3 = new MediaTracker.Track(s2, s1, flag, s);
                        if (flag) {
                            windowsmedia$session = windowsmedia$session1;
                            mediatracker$track1 = mediatracker$track3;
                            break;
                        }

                        if (mediatracker$track1 == null) {
                            windowsmedia$session = windowsmedia$session1;
                            mediatracker$track1 = mediatracker$track3;
                        }
                    }

                    if (windowsmedia$session != null) {
                        text = windowsmedia$session.owner();
                        mediatracker$track = mediatracker$track1;
                        long j = windowsmedia$session.positionSeconds();
                        long k = windowsmedia$session.durationSeconds();
                        dataCp = j >= 0L ? priv_har(mediatracker$track1, j, priv_jar(), dataCp) : null;
                        if (k > 5L && k <= 2147483647L) {
                            String s5 = (mediatracker$track1.artist() + ":::" + mediatracker$track1.message()).toLowerCase(Locale.ROOT);
                            MAP.put(s5, (int)k);
                        }
                    } else {
                        text = null;
                        dataCp = null;
                    }
                } catch (Throwable var13) {
                    dataCp = null;
                    System.out.println("[NowPlayingDebug] MediaPlayerInfo failed: " + var13);
                }

                if (mediatracker$track != null) {
                    text2 = mediatracker$track.message();
                    text3 = mediatracker$track.artist();
                    track = mediatracker$track;
                    return;
                }

                MediaTracker.Track mediatracker$track2 = priv_qar(modeU);
                if (mediatracker$track2 != null && mediatracker$track2.present()) {
                    text2 = mediatracker$track2.message();
                    text3 = mediatracker$track2.artist();
                    track = mediatracker$track2;
                } else {
                    text2 = "";
                    text3 = "";
                    track = MediaTracker.Track.NONE;
                }

                intValue = 0;
            } catch (Throwable var14) {
                intValue++;
                if (intValue == 1 || intValue % 150 == 0) {
                    ZelestaHud.LOGGER.warn("[zelesta] now playing poll failed (attempt {}): {}", intValue, var14.toString());
                }
            }
        }
    }

    public static String cleanTitle(String var0) {
        return var0 == null
            ? ""
            : var0.replaceAll(
                    "(?i)\\s*[\\[\\(](speed\\s*up|sped\\s*up|slowed|reverb|nightcore|remix|official\\s*(music\\s*)?(video|audio)?|lyric\\s*video|lyrics|teledysk|klip|audio|visualizer|video|hd|4k|hq|clip\\s*officiel|feat\\.?\\s*[^)\\]]+|ft\\.?\\s*[^)\\]]+|prod\\.?\\s*(by\\s*)?[^)\\]]+)[\\]\\)]",
                    ""
                )
                .replaceAll("(?i)\\s*-\\s*(speed\\s*up|sped\\s*up|slowed|nightcore|topic|official\\s*video|teledysk)", "")
                .replaceAll("^\\(\\d+\\)\\s*", "")
                .replaceAll("^[\"']|[\"']$", "")
                .trim();
    }

    public static void playPause() {
        priv_zar(track.isPlaying() ? 11 : 10, 179);
        if (track.present()) {
            track = new MediaTracker.Track(track.artist(), track.message(), !track.isPlaying(), track.app());
        }

        if (scheduledExecutorService != null) {
            scheduledExecutorService.schedule(MediaTracker::priv_dar, 100L, TimeUnit.MILLISECONDS);
        }
    }

    private static NativeImage priv_sar(String var0, String var1) {
        short short1 = 128;
        NativeImage nativeimage = new NativeImage(Format.RGBA, short1, short1, false);
        float f = (float)short1 / 2.0F;
        float f1 = (float)short1 / 2.0F;
        int i = Math.abs((var0 + "::" + var1).hashCode());
        int j = 120 + i % 110;
        int k = 80 + (i >> 8) % 110;
        int l = 180 + (i >> 16) % 75;

        for (int i1 = 0; i1 < short1; i1++) {
            for (int j1 = 0; j1 < short1; j1++) {
                float f2 = (float)j1 - f;
                float f3 = (float)i1 - f1;
                float f4 = (float)Math.sqrt((double)(f2 * f2 + f3 * f3));
                int k1;
                if (f4 > f) {
                    k1 = 0;
                } else if (f4 > f - 2.0F) {
                    float f5 = Math.clamp((f - f4) / 2.0F, 0.0F, 1.0F);
                    k1 = (int)(f5 * 255.0F) << 24 | 1118486;
                } else if (f4 > 28.0F) {
                    float f8 = (float)Math.sin((double)(f4 * 1.8F));
                    int l1 = 22 + (int)(f8 * 10.0F);
                    float f6 = (float)Math.atan2((double)f3, (double)f2);
                    float f7 = (float)Math.pow(Math.abs(Math.cos((double)(f6 * 2.0F + 0.5F))), 8.0) * 35.0F;
                    l1 = Math.clamp((long)(l1 + (int)f7), 12, 85);
                    k1 = 0xFF000000 | l1 << 16 | l1 << 8 | l1 + 4;
                } else if (f4 > 9.0F) {
                    float f9 = (f4 - 9.0F) / 19.0F;
                    int i2 = Math.clamp((long)((int)((float)j * (1.0F - f9 * 0.4F))), 0, 255);
                    int j2 = Math.clamp((long)((int)((float)k * (1.0F - f9 * 0.4F))), 0, 255);
                    int k2 = Math.clamp((long)((int)((float)l * (1.0F - f9 * 0.4F))), 0, 255);
                    k1 = 0xFF000000 | i2 << 16 | j2 << 8 | k2;
                } else {
                    k1 = -16250870;
                }

                nativeimage.setColorArgb(j1, i1, k1);
            }
        }

        return nativeimage;
    }

    private static void priv_xar(String var0, NativeImage var1) {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        minecraftclient.execute(() -> {
            try {
                NativeImageBackedTexture nativeimagebackedtexture = new NativeImageBackedTexture(() -> "album_art", var1);
                nativeimagebackedtexture.upload();
                Identifier identifierx = Identifier.of("zelesta", "album_" + Math.abs(var0.hashCode()));
                minecraftclient.getTextureManager().registerTexture(identifierx, nativeimagebackedtexture);
                MAP_2.put(var0, identifierx);
                identifier = identifierx;
            } catch (Throwable var5) {
            }
        });
    }

    public static int syllables(String var0) {
        if (var0 != null && !var0.isEmpty()) {
            int i = 0;
            boolean flag = false;
            boolean flag1 = false;
            String s = var0.toLowerCase(Locale.ROOT);

            for (int j = 0; j < s.length(); j++) {
                char c0 = s.charAt(j);
                if (!Character.isIdeographic(c0) && (c0 < 12352 || c0 > 12543) && (c0 < '가' || c0 > '\ud7af')) {
                    if (!Character.isLetterOrDigit(c0)) {
                        flag = false;
                    } else {
                        flag1 = true;
                        boolean flag2 = "aeiouyàáâãäåæèéêëìíîïòóôõöøùúûüýÿąęóаеёиоуыэюяіїєőű".indexOf(c0) >= 0;
                        if (flag2 && !flag) {
                            i++;
                        }

                        flag = flag2;
                    }
                } else {
                    i++;
                    flag = false;
                }
            }

            return i == 0 && flag1 ? 1 : i;
        } else {
            return 0;
        }
    }

    public static Identifier albumCover(MediaTracker.Track var0) {
        if (var0 != null && var0.present()) {
            String s = (var0.artist() + ":::" + var0.message()).toLowerCase(Locale.ROOT);
            if (MAP_2.containsKey(s)) {
                return MAP_2.get(s);
            } else {
                if (!s.equals(text4)) {
                    text4 = s;
                    CompletableFuture.runAsync(
                        () -> {
                            try {
                                byte[] abyte = null;
                                String s1 = text;
                                if (s1 != null) {
                                    try {
                                        abyte = WindowsMedia.artwork(s1);
                                    } catch (Throwable var20) {
                                    }
                                }

                                if (abyte != null && abyte.length > 0 && abyte.length <= 5242880) {
                                    try {
                                        label162: {
                                            try (ByteArrayInputStream bytearrayinputstream = new ByteArrayInputStream(abyte)) {
                                                NativeImage nativeimage = NativeImage.read(bytearrayinputstream);
                                                if (nativeimage == null
                                                    || nativeimage.getWidth() <= 0
                                                    || nativeimage.getHeight() <= 0
                                                    || nativeimage.getWidth() > 2048
                                                    || nativeimage.getHeight() > 2048) {
                                                    if (nativeimage != null) {
                                                        nativeimage.close();
                                                    }
                                                    break label162;
                                                }

                                                priv_xar(s, nativeimage);
                                            }

                                            return;
                                        }
                                    } catch (Throwable var24) {
                                    }
                                }

                                String s8 = cleanTitle(var0.message());
                                String s9 = var0.artist();
                                String s2 = (s9 != null && !s9.isEmpty() ? s9 + " " : "") + s8;
                                if (s8.contains(" - ")) {
                                    s2 = s8.replace(" - ", " ");
                                }

                                String s3 = "https://itunes.apple.com/search?term=" + URLEncoder.encode(s2, StandardCharsets.UTF_8) + "&entity=song&limit=1";
                                HttpClient httpclient = HttpClient.newBuilder().followRedirects(Redirect.ALWAYS).connectTimeout(Duration.ofSeconds(3L)).build();
                                HttpRequest httprequest = HttpRequest.newBuilder(URI.create(s3))
                                    .timeout(Duration.ofSeconds(3L))
                                    .header(
                                        "User-Agent",
                                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                                    )
                                    .GET()
                                    .build();
                                HttpResponse httpresponse = httpclient.send(httprequest, BodyHandlers.ofString());
                                String s4 = null;
                                if (httpresponse.statusCode() == 200) {
                                    String s5 = (String)httpresponse.body();
                                    boolean flag = true;
                                    if (s9 != null && !s9.isEmpty()) {
                                        String s6 = s5.toLowerCase(Locale.ROOT);
                                        String s7 = s9.toLowerCase(Locale.ROOT);
                                        flag = s6.contains("\"artistname\":\"" + s7) || s6.contains(s7);
                                    }

                                    if (flag) {
                                        int j = s5.indexOf("\"artworkUrl100\":\"");
                                        if (j > 0) {
                                            int k = j + 17;
                                            int i = s5.indexOf("\"", k);
                                            if (i > k) {
                                                s4 = s5.substring(k, i).replace("100x100bb.jpg", "300x300bb.jpg");
                                            }
                                        }
                                    }
                                }

                                boolean flag1 = false;
                                if (s4 != null) {
                                    try {
                                        HttpRequest httprequest1 = HttpRequest.newBuilder(URI.create(s4))
                                            .timeout(Duration.ofSeconds(3L))
                                            .header(
                                                "User-Agent",
                                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                                            )
                                            .GET()
                                            .build();
                                        HttpResponse httpresponse1 = httpclient.send(httprequest1, BodyHandlers.ofByteArray());
                                        if (httpresponse1.statusCode() == 200
                                            && httpresponse1.body() != null
                                            && ((byte[])httpresponse1.body()).length > 0
                                            && ((byte[])httpresponse1.body()).length <= 5242880) {
                                            try (ByteArrayInputStream bytearrayinputstream1 = new ByteArrayInputStream((byte[])httpresponse1.body())) {
                                                NativeImage nativeimage2 = NativeImage.read(bytearrayinputstream1);
                                                if (nativeimage2 != null
                                                    && nativeimage2.getWidth() > 0
                                                    && nativeimage2.getHeight() > 0
                                                    && nativeimage2.getWidth() <= 2048
                                                    && nativeimage2.getHeight() <= 2048) {
                                                    priv_xar(s, nativeimage2);
                                                    flag1 = true;
                                                } else if (nativeimage2 != null) {
                                                    nativeimage2.close();
                                                }
                                            }
                                        }
                                    } catch (Throwable var22) {
                                    }
                                }

                                if (!flag1) {
                                    NativeImage nativeimage1 = priv_sar(s8, s9);
                                    priv_xar(s, nativeimage1);
                                }
                            } catch (Throwable var25) {
                            }
                        }
                    );
                }

                return identifier != null ? identifier : MAP_2.get(s);
            }
        } else {
            return null;
        }
    }

    public static long vocalEndMs(MediaTracker.Line var0) {
        if (var0.hasWordTimings() && var0.wordEndMs().length > 0) {
            return Math.max(var0.startMs() + 1L, var0.wordEndMs()[var0.wordEndMs().length - 1]);
        } else {
            long i = Math.max(1L, var0.endMs() - var0.startMs());
            int j = 0;
            if (var0.words() != null) {
                for (String s : var0.words()) {
                    j += syllables(s);
                }
            }

            long k = (long)((double)(160L + (long)Math.max(1, j) * 215L) * 1.25);
            long l = i - Math.min(300L, i / 12L);
            return var0.startMs() + Math.max(Math.min(i, 400L), Math.min(l, k));
        }
    }

    public static MediaTracker.Line activeLine(List<MediaTracker.Line> var0, long var1) {
        if (var0 != null && !var0.isEmpty()) {
            int i = lineIndexAt(var0, var1);
            if (i < 0) {
                return null;
            } else {
                MediaTracker.Line mediatracker$line = var0.get(i);
                if (!mediatracker$line.isInstrumental() && mediatracker$line.text() != null && !mediatracker$line.text().isBlank()) {
                    return var1 < displayEndMs(mediatracker$line) ? mediatracker$line : null;
                } else {
                    return null;
                }
            }
        } else {
            return null;
        }
    }

    private static String priv_war(String var0) {
        if (var0 != null && var0.contains("\\u")) {
            Matcher matcher = Pattern.compile("\\\\u([0-9a-fA-F]{4})").matcher(var0);
            StringBuilder stringbuilder = new StringBuilder();

            while (matcher.find()) {
                int i = Integer.parseInt(matcher.group(1), 16);
                matcher.appendReplacement(stringbuilder, Matcher.quoteReplacement(String.valueOf((char)i)));
            }

            matcher.appendTail(stringbuilder);
            return stringbuilder.toString();
        } else {
            return var0;
        }
    }

    private static boolean priv_ear(String var0) {
        if (var0 == null) {
            return false;
        } else {
            for (int i = 0; i < var0.length(); i++) {
                char c0 = var0.charAt(i);
                if (c0 >= 1024 && c0 <= 1279 || c0 >= 1280 && c0 <= 1327) {
                    return true;
                }
            }

            return false;
        }
    }

    private static boolean priv_iar(String var0, String var1, String var2) {
        if (var2 != null && !var2.isEmpty()) {
            boolean flag = priv_ear(var0) || priv_ear(var1);
            if (!flag) {
                int i = 0;
                int j = 0;

                for (int k = 0; k < var2.length(); k++) {
                    char c0 = var2.charAt(k);
                    if ((c0 < 1024 || c0 > 1279) && (c0 < 1280 || c0 > 1327)) {
                        if (c0 >= 'a' && c0 <= 'z' || c0 >= 'A' && c0 <= 'Z' || c0 >= 192 && c0 <= 591) {
                            j++;
                        }
                    } else {
                        i++;
                    }
                }

                if (i > 10 && (double)i > (double)j * 0.3) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    public static List<MediaTracker.Line> parseLrc(String var0, String var1, String var2, int var3, boolean var4, boolean var5) {
        JsonElement jsonelement;
        try {
            jsonelement = JsonParser.parseString(var0);
        } catch (JsonParseException var11) {
            ZelestaHud.LOGGER.warn("[zelesta] lyrics response is not valid JSON: {}", var11.toString());
            return null;
        }

        JsonArray jsonarray = new JsonArray();
        if (jsonelement.isJsonObject()) {
            jsonarray.add(jsonelement);
        } else if (jsonelement.isJsonArray()) {
            jsonarray = jsonelement.getAsJsonArray();
        }

        JsonObject jsonobject = priv_oar(jsonarray, var1, var2, var3, var4, var5);
        if (jsonobject == null) {
            return null;
        } else {
            String s = priv_par(jsonobject, "syncedLyrics");
            List listx = parseRawLrcString(s);
            if (!listx.isEmpty() && jsonobject.has("hasWordSync") && jsonobject.get("hasWordSync").getAsBoolean()) {
                listx = priv_var(listx, LyricsParser.parse(priv_par(jsonobject, "lyricsfile")));
            }

            return listx.isEmpty() ? null : listx;
        }
    }

    private static Set<String> priv_gar(String var0) {
        HashSet hashset = new HashSet();

        for (String s : var0.replaceAll("\\[[^\\]]*]", " ").toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            if (!s.isEmpty()) {
                hashset.add(s);
            }
        }

        return hashset;
    }

    private static boolean priv_far(Set<String> var0, Set<String> var1) {
        int i = 0;

        for (String s : var0) {
            if (var1.contains(s)) {
                i++;
            }
        }

        return i * 2 > var0.size() + var1.size() - i;
    }

    private static boolean priv_nar(JsonObject var0, String var1) {
        String s = var1 != null ? var1.trim().toLowerCase(Locale.ROOT) : "";
        if (s.isEmpty()) {
            return false;
        } else if (var0.has("artists") && var0.get("artists").isJsonArray()) {
            for (JsonElement jsonelement : var0.getAsJsonArray("artists")) {
                String s1 = jsonelement.isJsonObject() ? priv_par(jsonelement.getAsJsonObject(), "name") : null;
                if (s1 != null && !s1.isBlank()) {
                    String s2 = s1.toLowerCase(Locale.ROOT);
                    if (s.contains(s2) || s2.contains(s)) {
                        return true;
                    }
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private static boolean priv_mar(JsonObject var0, int var1) {
        return var1 > 0
            && var0.has("duration")
            && !var0.get("duration").isJsonNull()
            && Math.abs((double)var0.get("duration").getAsLong() / 1000.0 - (double)var1) <= 2.0;
    }

    private static List<MediaTracker.Line> priv_yar(HttpClient var0, String var1, String var2, String var3, int var4) {
        try {
            String s = "https://music.163.com/api/search/get/web?csrf_token=&hlpretag=&hlposttag=&s="
                + URLEncoder.encode(var1, StandardCharsets.UTF_8)
                + "&type=1&offset=0&total=true&limit=1";
            HttpRequest httprequest = HttpRequest.newBuilder(URI.create(s))
                .timeout(Duration.ofSeconds(3L))
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .GET()
                .build();
            HttpResponse httpresponse = var0.send(httprequest, BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (httpresponse.statusCode() == 200) {
                JsonElement jsonelement = JsonParser.parseString((String)httpresponse.body());
                if (jsonelement.isJsonObject()) {
                    JsonObject jsonobject = jsonelement.getAsJsonObject().getAsJsonObject("result");
                    if (jsonobject != null && jsonobject.has("songs")) {
                        JsonArray jsonarray = jsonobject.getAsJsonArray("songs");
                        if (jsonarray != null && !jsonarray.isEmpty()) {
                            JsonObject jsonobject1 = jsonarray.get(0).getAsJsonObject();
                            String s1 = jsonobject1.has("name") && !jsonobject1.get("name").isJsonNull() ? jsonobject1.get("name").getAsString() : "";
                            String s2 = cleanTitle(var2).toLowerCase(Locale.ROOT);
                            String s3 = s1.toLowerCase(Locale.ROOT);
                            if (s2.isEmpty() || s3.isEmpty() || !s2.contains(s3) && !s3.contains(s2)) {
                                return null;
                            }

                            if (!priv_nar(jsonobject1, var3) && !priv_mar(jsonobject1, var4)) {
                                return null;
                            }

                            long i = jsonobject1.get("id").getAsLong();
                            String s4 = "https://music.163.com/api/song/lyric?os=pc&id=" + i + "&lv=-1&kv=-1&tv=-1";
                            HttpRequest httprequest1 = HttpRequest.newBuilder(URI.create(s4))
                                .timeout(Duration.ofSeconds(3L))
                                .header(
                                    "User-Agent",
                                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                                )
                                .GET()
                                .build();
                            HttpResponse httpresponse1 = var0.send(httprequest1, BodyHandlers.ofString(StandardCharsets.UTF_8));
                            if (httpresponse1.statusCode() == 200) {
                                JsonObject jsonobject2 = JsonParser.parseString((String)httpresponse1.body()).getAsJsonObject();
                                if (jsonobject2.has("lrc")) {
                                    JsonObject jsonobject3 = jsonobject2.getAsJsonObject("lrc");
                                    if (jsonobject3.has("lyric")) {
                                        String s5 = jsonobject3.get("lyric").getAsString();
                                        if (!priv_lar(var1) && priv_lar(s5)) {
                                            return null;
                                        }

                                        if (priv_iar(var2, var1, s5)) {
                                            return null;
                                        }

                                        List listx = parseRawLrcString(s5);
                                        if (listx != null && !listx.isEmpty()) {
                                            return listx;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable var24) {
        }

        return null;
    }

    private static boolean priv_lar(String var0) {
        if (var0 == null) {
            return false;
        } else {
            for (int i = 0; i < var0.length(); i++) {
                char c0 = var0.charAt(i);
                if (c0 >= 19968 && c0 <= '龥') {
                    return true;
                }
            }

            return false;
        }
    }

    private static void priv_aaar(MediaTracker.Track var0) {
        String s = var0.artist() + ":::" + var0.message();
        Integer integer = MAP.get(s.toLowerCase(Locale.ROOT));
        int i = integer != null && integer > 5 ? integer : 0;
        CompletableFuture.runAsync(() -> {
            try {
                String s1 = var0.message();
                String s2 = cleanTitle(s1);
                String s3 = var0.artist() != null ? var0.artist().trim() : "";
                HttpClient httpclient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3L)).build();
                List listx = null;
                if (s2.contains(" - ") || s2.contains(" – ")) {
                    String s4 = s2.contains(" - ") ? " - " : " – ";
                    int j = s2.indexOf(s4);
                    String s5 = s2.substring(0, j).trim();
                    String s6 = s2.substring(j + s4.length()).trim();
                    listx = priv_cas(httpclient, priv_bas(s5, s6, i), s6, s5, i, false);
                    if (listx == null || listx.isEmpty()) {
                        listx = priv_cas(httpclient, priv_tas(s5 + " " + s6), s6, s5, i, false);
                    }

                    if (listx == null || listx.isEmpty()) {
                        listx = priv_yar(httpclient, s5 + " " + s6, s6, s5, i);
                    }
                }

                if ((listx == null || listx.isEmpty()) && !s3.isEmpty()) {
                    listx = priv_cas(httpclient, priv_bas(s3, s2, i), s2, s3, i, false);
                }

                if (listx == null || listx.isEmpty()) {
                    listx = priv_cas(httpclient, priv_tas((!s3.isEmpty() ? s3 + " " : "") + s2), s2, s3, i, false);
                }

                if ((listx == null || listx.isEmpty()) && !s3.isEmpty()) {
                    listx = priv_yar(httpclient, s3 + " " + s2, s2, s3, i);
                }

                if (listx == null || listx.isEmpty()) {
                    listx = priv_cas(httpclient, priv_tas(s2), s2, s3, i, false);
                }

                if (listx == null || listx.isEmpty()) {
                    listx = priv_yar(httpclient, s2, s2, s3, i);
                }

                if (listx == null || listx.isEmpty()) {
                    listx = priv_cas(httpclient, priv_tas(s1), s1, s3, i, false);
                }

                if (listx == null || listx.isEmpty()) {
                    listx = priv_yar(httpclient, s1, s1, s3, i);
                }

                if (listx == null || listx.isEmpty()) {
                    listx = priv_jas(httpclient, priv_tas((!s3.isEmpty() ? s3 + " " : "") + s2), s2, s3, i, false, true);
                }

                if (listx != null && !listx.isEmpty()) {
                    if (s.equals(text5)) {
                        list = listx;
                    }

                    if (i > 0 && !priv_bbar(listx)) {
                        priv_aas(httpclient, s, s2, s3, i, listx);
                    }
                } else {
                    ZelestaHud.LOGGER.info("[zelesta] no lyrics found for \"{}\" by \"{}\"", s2, s3);
                }
            } catch (Throwable var12) {
                ZelestaHud.LOGGER.warn("[zelesta] lyrics fetch failed: {}", var12.toString());
            }
        });
    }

    private static void priv_aas(HttpClient var0, String var1, String var2, String var3, int var4, List<MediaTracker.Line> var5) {
        String s = var2.contains(" - ") ? " - " : " – ";
        int i = var2.indexOf(s);
        String s1 = i >= 0 ? var2.substring(0, i).trim() : var3;
        String s2 = i >= 0 ? var2.substring(i + s.length()).trim() : var2;
        String s3 = s1.isEmpty() ? s2 : s1 + " " + s2;
        List listx = priv_cas(var0, priv_tas(s3), s2, s1, var4, true);
        if (listx != null && priv_bbar(listx) && var1.equals(text5) && list == var5) {
            List list1 = priv_var(var5, listx);
            if (priv_bbar(list1)) {
                list = list1;
            }
        }
    }

    private static boolean priv_bbar(List<MediaTracker.Line> var0) {
        return var0.stream().anyMatch(MediaTracker.Line::hasWordTimings);
    }

    private static String priv_tas(String var0) {
        return "https://lrclib.net/api/search?q=" + URLEncoder.encode(var0, StandardCharsets.UTF_8);
    }

    private static List<MediaTracker.Line> priv_cas(HttpClient var0, String var1, String var2, String var3, int var4, boolean var5) {
        return priv_jas(var0, var1, var2, var3, var4, var5, false);
    }

    private static JsonObject priv_oar(JsonArray var0, String var1, String var2, int var3, boolean var4, boolean var5) {
        String s = cleanTitle(var1).toLowerCase(Locale.ROOT);
        String s1 = var2 != null ? var2.toLowerCase(Locale.ROOT) : "";
        JsonObject jsonobject = null;
        double d0 = -1.0;
        boolean flag = false;
        ArrayList arraylist = new ArrayList();
        ArrayList arraylist1 = new ArrayList();
        int i = 0;

        for (JsonElement jsonelement : var0) {
            if (jsonelement.isJsonObject()) {
                JsonObject jsonobject1 = jsonelement.getAsJsonObject();
                String s2 = priv_par(jsonobject1, "syncedLyrics");
                if (s2 != null) {
                    String s3 = Optional.ofNullable(priv_par(jsonobject1, "trackName")).orElse("").toLowerCase(Locale.ROOT);
                    String s4 = Optional.ofNullable(priv_par(jsonobject1, "artistName")).orElse("").toLowerCase(Locale.ROOT);
                    boolean flag1 = !s3.isEmpty() && (s3.contains(s) || s.contains(s3));
                    boolean flag2 = !s1.isEmpty() && !s4.isEmpty() && (s4.contains(s1) || s1.contains(s4));
                    double d1 = var3 > 0 && jsonobject1.has("duration") && !jsonobject1.get("duration").isJsonNull()
                        ? Math.abs(jsonobject1.get("duration").getAsDouble() - (double)var3)
                        : Double.MAX_VALUE;
                    boolean flag4 = d1 <= 2.0;
                    if (jsonobject1.has("hasWordSync") && jsonobject1.get("hasWordSync").getAsBoolean()) {
                        boolean var39 = true;
                    } else {
                        boolean d4 = false;
                    }

                    if (flag1 && (flag2 || flag4)) {
                        arraylist.add(jsonobject1);
                        arraylist1.add(priv_gar(s2));
                        if (priv_iar(var1, var2, s2)) {
                            i++;
                        }
                    }
                }
            }
        }

        boolean flag5 = arraylist.size() >= 3 && i * 2 > arraylist.size();

        for (int k = 0; k < arraylist.size(); k++) {
            JsonObject jsonobject2 = (JsonObject)arraylist.get(k);
            boolean flag6 = priv_iar(var1, var2, priv_par(jsonobject2, "syncedLyrics"));
            if (var5 || flag6 == flag5) {
                String s5 = Optional.ofNullable(priv_par(jsonobject2, "artistName")).orElse("").toLowerCase(Locale.ROOT);
                boolean flag7 = !s1.isEmpty() && !s5.isEmpty() && (s5.contains(s1) || s1.contains(s5));
                double d3 = var3 > 0 && jsonobject2.has("duration") && !jsonobject2.get("duration").isJsonNull()
                    ? Math.abs(jsonobject2.get("duration").getAsDouble() - (double)var3)
                    : Double.MAX_VALUE;
                boolean flag8 = d3 <= 2.0;
                boolean flag3 = jsonobject2.has("hasWordSync") && jsonobject2.get("hasWordSync").getAsBoolean();
                if (!var4 || flag3 && flag8) {
                    int l = 0;

                    for (int j = 0; j < arraylist.size(); j++) {
                        if (j != k && priv_far((Set<String>)arraylist1.get(k), (Set<String>)arraylist1.get(j))) {
                            l++;
                        }
                    }

                    double d4 = arraylist.size() > 1 ? (double)l / (double)(arraylist.size() - 1) : 0.0;
                    double d2 = (double)(flag7 ? 2 : 0) + (s5.equals(s1) ? 0.5 : 0.0) + (double)(flag8 ? 4 : 0) + 3.0 * d4 + 1.0 / (1.0 + d3);
                    if (d2 > d0 || d2 == d0 && flag3 && !flag) {
                        d0 = d2;
                        jsonobject = jsonobject2;
                        flag = flag3;
                    }
                }
            }
        }

        return s.isEmpty() ? null : jsonobject;
    }

    private static List<MediaTracker.Line> priv_var(List<MediaTracker.Line> var0, List<MediaTracker.Line> var1) {
        HashMap hashmap = new HashMap();

        for (MediaTracker.Line mediatracker$line : var1) {
            if (mediatracker$line.hasWordTimings()) {
                hashmap.put(mediatracker$line.startMs(), mediatracker$line);
            }
        }

        ArrayList arraylist = new ArrayList(var0.size());

        for (MediaTracker.Line mediatracker$line1 : var0) {
            MediaTracker.Line mediatracker$line2 = (MediaTracker.Line)hashmap.get(mediatracker$line1.startMs());
            if (mediatracker$line2 != null && !mediatracker$line1.isInstrumental() && Arrays.equals(mediatracker$line1.words(), mediatracker$line2.words())) {
                arraylist.add(
                    new MediaTracker.Line(
                        mediatracker$line1.startMs(),
                        mediatracker$line1.endMs(),
                        mediatracker$line1.text(),
                        mediatracker$line1.words(),
                        false,
                        mediatracker$line2.wordStartMs(),
                        mediatracker$line2.wordEndMs()
                    )
                );
            } else {
                arraylist.add(mediatracker$line1);
            }
        }

        return arraylist;
    }

    private static String priv_par(JsonObject var0, String var1) {
        return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsString() : null;
    }

    private static void priv_has(int var0, int var1) {
        INPUT input = new INPUT();
        input.type = new DWORD(1L);
        input.input.setType("ki");
        input.input.ki.wVk = new WORD((long)var0);
        input.input.ki.wScan = new WORD(0L);
        input.input.ki.dwFlags = new DWORD((long)var1);
        input.input.ki.time = new DWORD(0L);
        input.input.ki.dwExtraInfo = new ULONG_PTR(0L);
        User32.INSTANCE.SendInput(new DWORD(1L), (INPUT[])input.toArray(1), input.size());
    }

    private static String priv_bas(String var0, String var1, int var2) {
        String s = "https://lrclib.net/api/get?artist_name="
            + URLEncoder.encode(var0, StandardCharsets.UTF_8)
            + "&track_name="
            + URLEncoder.encode(var1, StandardCharsets.UTF_8);
        return var2 > 0 ? s + "&duration=" + var2 : s;
    }

    private static List<MediaTracker.Line> priv_jas(HttpClient var0, String var1, String var2, String var3, int var4, boolean var5, boolean var6) {
        try {
            HttpRequest httprequest = HttpRequest.newBuilder(URI.create(var1))
                .timeout(Duration.ofSeconds(5L))
                .header("User-Agent", "zelesta/1.0.0 (https://github.com/zelesta)")
                .GET()
                .build();
            HttpResponse httpresponse = var0.send(httprequest, BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (httpresponse.statusCode() == 429 || httpresponse.statusCode() == 503) {
                long i = httpresponse.headers().firstValueAsLong("Retry-After").orElse(1L);
                Thread.sleep(Math.clamp(i, 1L, 3L) * 1000L);
                httpresponse = var0.send(httprequest, BodyHandlers.ofString(StandardCharsets.UTF_8));
            }

            if (httpresponse.statusCode() == 200) {
                List listx = parseLrc((String)httpresponse.body(), var2, var3, var4, var5, var6);
                if (listx != null && !listx.isEmpty()) {
                    return listx;
                }
            } else if (httpresponse.statusCode() != 404) {
                ZelestaHud.LOGGER.info("[zelesta] lyrics request {} returned HTTP {}", var1, httpresponse.statusCode());
            }
        } catch (InterruptedException var11) {
            Thread.currentThread().interrupt();
        } catch (Exception var12) {
            ZelestaHud.LOGGER.warn("[zelesta] lyrics request {} failed: {}", var1, var12.toString());
        }

        return null;
    }

    public static String sanitizeLyricText(String var0) {
        if (var0 == null) {
            return "";
        } else {
            String s = var0.trim();
            if (isInstrumentalText(s)) {
                return "";
            } else {
                s = s.replaceAll(
                    "(?i)[\\[\\(](sounds?|music|instrumental(\\s*break)?|guitar(\\s*solo)?|drum(\\s*solo)?|piano(\\s*solo)?|intro|outro|applause|cheering|laughter|whistling|solo|interlude)[\\]\\)]",
                    ""
                );
                return s.replaceAll("\\s+", " ").trim();
            }
        }
    }

    public static long getSessionPositionMs(MediaTracker.Track var0) {
        MediaTracker.Data_cp mediatracker$data_cp = dataCp;
        return mediatracker$data_cp != null && var0 != null && mediatracker$data_cp.matches(var0) ? mediatracker$data_cp.at(priv_jar()) : -1L;
    }

    public static long getSessionPositionMs() {
        return getSessionPositionMs(track);
    }

    public static List<MediaTracker.Line> lyrics(MediaTracker.Track var0) {
        if (var0 != null && var0.present()) {
            String s = var0.artist() + ":::" + var0.message();
            long i = System.currentTimeMillis();
            if (!s.equals(text5)) {
                text5 = s;
                list = null;
                longValue2 = i;
                priv_aaar(var0);
            } else if (list == null && i - longValue2 > 30000L) {
                longValue2 = i;
                priv_aaar(var0);
            }

            return list;
        } else {
            return null;
        }
    }

    private static List<MediaTracker.Line> priv_uar(String var0, String var1, String var2, int var3, boolean var4) {
        return parseLrc(var0, var1, var2, var3, var4, false);
    }

    public static MediaTracker.Track selection(MediaTracker.Mode_u var0) {
        if (track2 != null) {
            return track2;
        } else {
            modeU = var0;
            longValue = System.currentTimeMillis();
            if (supported() && scheduledExecutorService == null) {
                priv_kar();
            }

            return track;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cp(MediaTracker.Track track, long reportedMs, long positionMs, long sampledAt, boolean playing) {
        public boolean matches(MediaTracker.Track var1) {
            return this.track.artist().equals(var1.artist()) && this.track.message().equals(var1.message()) && this.track.app().equals(var1.app());
        }

        public long at(long var1) {
            return this.playing ? this.positionMs + (var1 - this.sampledAt) : this.positionMs;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Line(long startMs, long endMs, String text, String[] words, boolean isInstrumental, long[] wordStartMs, long[] wordEndMs) {
        public Line(long var1, long var3, String var5, String[] var6) {
            this(var1, var3, var5, var6, MediaTracker.isInstrumentalText(var5));
        }

        public Line(long var1, long var3, String var5, String[] var6, boolean var7) {
            this(var1, var3, var5, var6, var7, null, null);
        }

        public boolean hasWordTimings() {
            return this.wordStartMs != null
                && this.wordEndMs != null
                && this.words != null
                && this.wordStartMs.length == this.words.length
                && this.wordEndMs.length == this.words.length;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_u {
        SPOTIFY,
        YOUTUBE,
        ANY;
    }

    @Environment(EnvType.CLIENT)
    public static record Track(String artist, String message, boolean isPlaying, String app) {
        public static final MediaTracker.Track NONE = new MediaTracker.Track("", "", false, "");

        public boolean present() {
            return !this.message.isEmpty();
        }
    }
}
