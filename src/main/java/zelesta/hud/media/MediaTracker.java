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
    private static volatile MediaTracker.Track none = MediaTracker.Track.NONE;
    private static volatile MediaTracker.Mode_u modeU = MediaTracker.Mode_u.ANY;
    private static volatile long lastTime;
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
    private static volatile List<MediaTracker.Line> rawLrcString = null;
    private static volatile long lastTime2;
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
        sendMediaKeyAsync(16, 176);
        if (scheduledExecutorService != null) {
            scheduledExecutorService.schedule(MediaTracker::pollTrack, 150L, TimeUnit.MILLISECONDS);
        }
    }

    public static MediaTracker.Track parse(String text, String message, MediaTracker.Mode_u mode) {
        boolean flag = text.equals("spotify.exe");
        if (flag && mode != MediaTracker.Mode_u.YOUTUBE) {
            String message2 = message.toLowerCase(Locale.ROOT);
            if (message2.startsWith("spotify")) {
                return new MediaTracker.Track("", "Spotify", false, "Spotify");
            } else {
                int index = message.indexOf(" - ");
                return index > 0
                    ? new MediaTracker.Track(message.substring(0, index).trim(), message.substring(index + 3).trim(), true, "Spotify")
                    : new MediaTracker.Track("", message, true, "Spotify");
            }
        } else {
            Predicate predicate = object -> object.equals("chrome.exe")
                    || object.equals("msedge.exe")
                    || object.equals("firefox.exe")
                    || object.equals("opera.exe")
                    || object.equals("browser.exe")
                    || object.equals("yandex.exe")
                    || object.equals("brave.exe")
                    || object.equals("vivaldi.exe")
                    || object.equals("arc.exe")
                    || object.equals("zen.exe");
            if (predicate.test(text) && mode != MediaTracker.Mode_u.SPOTIFY) {
                String s = message.replaceAll(" [—-] (Google Chrome|Microsoft Edge|Mozilla Firefox|Opera|Яндекс Браузер|Brave|Vivaldi|Arc|Zen Browser|Zen)$", "");
                s = s.replaceFirst("^\\(\\d+\\)\\s*", "").trim();
                if (s.endsWith(" - YouTube Music")) {
                    String message2 = s.substring(0, s.length() - " - YouTube Music".length()).trim();
                    int index = message2.lastIndexOf(" • ");
                    return index > 0
                        ? new MediaTracker.Track(message2.substring(index + 3).trim(), cleanTitle(message2.substring(0, index).trim()), true, "YouTube Music")
                        : new MediaTracker.Track("", cleanTitle(message2), true, "YouTube Music");
                }

                if (s.endsWith(" - YouTube") || s.endsWith(" | YouTube") || s.endsWith(" • YouTube")) {
                    String message2 = s.replaceAll(" [—-|•] YouTube$", "").trim();
                    String s7 = message2.contains(" - ") ? " - " : (message2.contains(" – ") ? " – " : (message2.contains(" — ") ? " — " : null));
                    if (s7 != null) {
                        int index = message2.indexOf(s7);
                        String artist = message2.substring(0, index).trim();
                        String message3 = cleanTitle(message2.substring(index + s7.length()).trim());
                        return new MediaTracker.Track(artist, message3, true, "YouTube");
                    }

                    return new MediaTracker.Track("", cleanTitle(message2), true, "YouTube");
                }

                if (s.endsWith("SoundCloud")) {
                    String s4 = PATTERN.matcher(s).replaceFirst("");
                    s4 = PATTERN_2.matcher(s4).replaceFirst("").trim();
                    if (s4.isEmpty()) {
                        return null;
                    }

                    Matcher matcher = PATTERN_3.matcher(s4);
                    String artist = matcher.matches() ? matcher.group(2).trim() : "";
                    String message2 = matcher.matches() ? matcher.group(1).trim() : s4;
                    int index = message2.indexOf(" - ");
                    if (index > 0) {
                        return new MediaTracker.Track(message2.substring(0, index).trim(), cleanTitle(message2.substring(index + 3).trim()), true, "SoundCloud");
                    }

                    return new MediaTracker.Track(artist, cleanTitle(message2), true, "SoundCloud");
                }

                if (s.endsWith(" - Spotify") || s.contains("Spotify – Web Player") || s.contains("Spotify - Web Player") || s.startsWith("Spotify - ")) {
                    String message2 = s.replaceAll(" [—-] Spotify.*$", "").trim();
                    int index = message2.indexOf(" • ");
                    if (index > 0) {
                        return new MediaTracker.Track(message2.substring(index + 3).trim(), cleanTitle(message2.substring(0, index).trim()), true, "Spotify");
                    }

                    int index2 = message2.indexOf(" - ");
                    if (index2 > 0) {
                        return new MediaTracker.Track(message2.substring(0, index2).trim(), cleanTitle(message2.substring(index2 + 3).trim()), true, "Spotify");
                    }

                    if (!message2.isEmpty() && !message2.equalsIgnoreCase("Spotify") && !message2.contains("Web Player")) {
                        return new MediaTracker.Track("", cleanTitle(message2), true, "Spotify");
                    }
                }
            }

            return null;
        }
    }

    public static void override(MediaTracker.Track track) {
        track2 = track;
    }

    public static void getPrevious() {
        sendMediaKeyAsync(17, 177);
        if (scheduledExecutorService != null) {
            scheduledExecutorService.schedule(MediaTracker::pollTrack, 150L, TimeUnit.MILLISECONDS);
        }
    }

    public static long displayEndMs(MediaTracker.Line line) {
        long i = vocalEndMs(line) + 1200L;
        return line.endMs() - i >= 2600L ? i : line.endMs();
    }

    public static boolean isInstrumentalText(String text) {
        if (text == null) {
            return true;
        } else {
            String text2 = text.trim();
            if (text2.isEmpty()) {
                return true;
            } else {
                String s1 = text2.replaceAll("^[\\(\\[\\{\\s]+|[\\)\\]\\}\\s]+$", "").trim().toLowerCase(Locale.ROOT);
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

    public static int lineIndexAt(List<MediaTracker.Line> list, long var1) {
        int i = -1;
        int j = 0;

        while (j < list.size() && list.get(j).startMs() <= var1) {
            i = j++;
        }

        return i;
    }

    public static List<MediaTracker.Line> parseRawLrcString(String lyric) {
        if (lyric != null && !lyric.trim().isEmpty()) {
            lyric = decodeUnicodeEscapes(lyric);
            ArrayList list = new ArrayList();
            ArrayList list2 = new ArrayList();

            @Environment(EnvType.CLIENT)
            record Data_ao(long timeMs, String text) {
            }

            for (String s : lyric.split("\n")) {
                Matcher matcher = PATTERN_4.matcher(s);
                ArrayList<Long> list3 = new ArrayList<>();

                int i;
                for (i = 0; matcher.region(i, s.length()).lookingAt(); i = matcher.end()) {
                    long j = Long.parseLong(matcher.group(1));
                    long k = Long.parseLong(matcher.group(2));
                    String s1 = matcher.group(3);
                    long l = s1 == null ? 0L : Long.parseLong((s1 + "00").substring(0, 3));
                    list3.add(j * 60000L + k * 1000L + l);
                }

                String text = s.substring(i).trim();

                for (long timeMs : list3) {
                    list2.add(new Data_ao(timeMs, text));
                }
            }

            list2.sort(Comparator.comparingLong(Data_ao::timeMs));
            int i1 = 0;

            while (i1 < list2.size()) {
                long j1 = ((Data_ao)list2.get(i1)).timeMs();
                ArrayList list3 = new ArrayList();
                String s2 = "";

                do {
                    String text = ((Data_ao)list2.get(i1++)).text();
                    String s4 = sanitizeLyricText(text);
                    if (!s4.isEmpty()) {
                        if (!list3.contains(s4)) {
                            list3.add(s4);
                        }
                    } else if (s2.isEmpty()) {
                        s2 = cueLabel(text);
                    }
                } while (i1 < list2.size() && ((Data_ao)list2.get(i1)).timeMs() == j1);

                long k1 = i1 < list2.size() ? ((Data_ao)list2.get(i1)).timeMs() : j1 + 4500L;
                if (!list3.isEmpty()) {
                    String s6 = String.join(" ", list3);
                    list.add(new MediaTracker.Line(j1, k1, s6, s6.split("\\s+"), false));
                } else if (!s2.isEmpty()) {
                    list.add(new MediaTracker.Line(j1, k1, s2, new String[0], true));
                }
            }

            return list;
        } else {
            return List.of();
        }
    }

    public static boolean hasSyncedLyrics(MediaTracker.Track none) {
        if (none != null && none.present()) {
            List list = lyrics(none);
            return list != null && !list.isEmpty();
        } else {
            return false;
        }
    }

    public static int durationSec(MediaTracker.Track track) {
        if (track != null && track.present()) {
            String s = (track.artist() + ":::" + track.message()).toLowerCase(Locale.ROOT);
            Integer integer = MAP.get(s);
            return integer != null && integer > 5 ? integer : 180;
        } else {
            return 180;
        }
    }

    public static String cueLabel(String text) {
        if (text == null) {
            return "";
        } else {
            String s = text.replaceAll("[\\(\\)\\[\\]\\{\\}]", " ").replaceAll("\\s+", " ").trim().toLowerCase(Locale.ROOT);

            for (int i = 0; i < s.length(); i++) {
                if (Character.isLetterOrDigit(s.charAt(i))) {
                    return s;
                }
            }

            return "";
        }
    }

    private static MediaTracker.Data_cp updatePlayback(MediaTracker.Track track, long var1, long sampledAt, MediaTracker.Data_cp data) {
        long reportedMs = TimeUnit.SECONDS.toMillis(var1);
        boolean isPlaying = track.isPlaying();
        long positionMs = reportedMs;
        if (data != null && data.matches(track) && data.playing() && isPlaying) {
            long reportedMs2 = data.at(sampledAt);
            if (reportedMs == data.reportedMs()) {
                positionMs = reportedMs2;
            } else {
                if (reportedMs == data.reportedMs() + 1000L) {
                    positionMs = reportedMs + Math.min(250L, (sampledAt - data.sampledAt()) / 2L);
                }

                if (Math.abs(positionMs - reportedMs2) <= 250L) {
                    positionMs = reportedMs2;
                }
            }
        }

        return new MediaTracker.Data_cp(track, reportedMs, positionMs, sampledAt, isPlaying);
    }

    public static boolean supported() {
        return Platform.isWindows();
    }

    private static long nowMs() {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime());
    }

    private static String processNameOf(HWND hwnd) {
        IntByReference intByReference = new IntByReference();
        User32.INSTANCE.GetWindowThreadProcessId(hwnd, intByReference);
        Optional optional = ProcessHandle.of((long)intByReference.getValue()).flatMap(processHandle -> processHandle.info().command());
        if (optional.isEmpty()) {
            return "";
        } else {
            String s = (String)optional.get();
            int index = Math.max(s.lastIndexOf(92), s.lastIndexOf(47));
            return s.substring(index + 1).toLowerCase(Locale.ROOT);
        }
    }

    private static void sendMediaKeyAsync(int var0, int var1) {
        String text2 = text;
        ScheduledExecutorService scheduledExecutorService2 = scheduledExecutorService;
        if (text2 != null && scheduledExecutorService2 != null) {
            scheduledExecutorService2.execute(() -> {
                try {
                    if (!WindowsMedia.command(text2, var0)) {
                        pressMediaKey(var1);
                    }
                } catch (Throwable throwable) {
                    pressMediaKey(var1);
                }
            });
        } else {
            pressMediaKey(var1);
        }
    }

    private static synchronized void ensurePollingStarted() {
        if (scheduledExecutorService == null) {
            scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(action -> {
                Thread thread = new Thread(action, "zelesta Now Playing");
                thread.setDaemon(true);
                return thread;
            });
            scheduledExecutorService.scheduleWithFixedDelay(MediaTracker::pollTrack, 0L, 200L, TimeUnit.MILLISECONDS);
        }
    }

    private static void pressMediaKey(int var0) {
        if (supported()) {
            try {
                sendKeyInput(var0, 0);
                sendKeyInput(var0, 2);
                lastTime = System.currentTimeMillis();
                if (scheduledExecutorService != null) {
                    scheduledExecutorService.schedule(MediaTracker::pollTrack, 350L, TimeUnit.MILLISECONDS);
                }
            } catch (Throwable throwable) {
                ZelestaHud.LOGGER.warn("[zelesta] media keys are unavailable: {}", throwable.toString());
            }
        }
    }

    private static MediaTracker.Track findPlayerWindow(MediaTracker.Mode_u mode) {
        MediaTracker.Track[] tracks = new MediaTracker.Track[]{MediaTracker.Track.NONE};
        char[] achar = new char[256];
        User32.INSTANCE.EnumWindows((hwnd, pointer) -> {
            if (!User32.INSTANCE.IsWindowVisible(hwnd)) {
                return true;
            } else {
                int i = User32.INSTANCE.GetWindowTextLength(hwnd);
                if (i > 0 && i <= 512) {
                    char[] acharx = new char[i + 1];
                    User32.INSTANCE.GetWindowText(hwnd, acharx, acharx.length);
                    String message = new String(acharx).replace(String.valueOf('\u0000'), "").trim();
                    if (message.isEmpty()) {
                        return true;
                    }

                    User32.INSTANCE.GetClassName(hwnd, achar, achar.length);
                    String s1 = new String(achar).replace(String.valueOf('\u0000'), "").trim();
                    if ("Chrome_WidgetWin_0".equalsIgnoreCase(s1) || "Chrome_WidgetWin_1".equalsIgnoreCase(s1)) {
                        String s2 = processNameOf(hwnd);
                        if (s2.equalsIgnoreCase("spotify.exe")) {
                            if (message.equalsIgnoreCase("Spotify") || message.startsWith("Spotify Free") || message.startsWith("Spotify Premium")) {
                                tracks[0] = MediaTracker.Track.NONE;
                                return false;
                            }

                            if (message.contains(" - ")) {
                                int index = message.indexOf(" - ");
                                String artist = message.substring(0, index).trim();
                                String message2 = message.substring(index + 3).trim();
                                tracks[0] = new MediaTracker.Track(artist, message2, true, "Spotify");
                                return false;
                            }
                        }
                    }

                    String s5 = processNameOf(hwnd);
                    MediaTracker.Track track = parse(s5, message, mode);
                    if (track != null) {
                        tracks[0] = track;
                        return !track.isPlaying();
                    }
                }

                return true;
            }
        }, null);
        return tracks[0];
    }

    private static void pollTrack() {
        if (System.currentTimeMillis() - lastTime <= 5000L) {
            try {
                MediaTracker.Track none2 = null;

                try {
                    WindowsMedia.Session session = null;
                    MediaTracker.Track none = null;

                    for (WindowsMedia.Session session2 : WindowsMedia.sessions()) {
                        String app = session2.owner();
                        String message = session2.title().trim();
                        String artist = session2.artist().trim();
                        boolean isPlaying = session2.playing();
                        String artist2 = artist.toLowerCase(Locale.ROOT);
                        boolean flag1 = artist.isEmpty()
                            || artist2.contains("youtube")
                            || artist2.contains("soundcloud")
                            || artist2.contains("spotify")
                            || artist2.contains("chrome")
                            || artist2.contains("edge")
                            || artist2.contains("firefox");
                        if (flag1 && (message.contains(" - ") || message.contains(" – ") || message.contains(" — "))) {
                            String s4 = message.contains(" - ") ? " - " : (message.contains(" – ") ? " – " : " — ");
                            int index = message.indexOf(s4);
                            artist = message.substring(0, index).trim();
                            message = message.substring(index + s4.length()).trim();
                        }

                        message = cleanTitle(message);
                        MediaTracker.Track track = new MediaTracker.Track(artist, message, isPlaying, app);
                        if (isPlaying) {
                            session = session2;
                            none = track;
                            break;
                        }

                        if (none == null) {
                            session = session2;
                            none = track;
                        }
                    }

                    if (session != null) {
                        text = session.owner();
                        none2 = none;
                        long j = session.positionSeconds();
                        long k = session.durationSeconds();
                        dataCp = j >= 0L ? updatePlayback(none, j, nowMs(), dataCp) : null;
                        if (k > 5L && k <= 2147483647L) {
                            String s5 = (none.artist() + ":::" + none.message()).toLowerCase(Locale.ROOT);
                            MAP.put(s5, (int)k);
                        }
                    } else {
                        text = null;
                        dataCp = null;
                    }
                } catch (Throwable throwable) {
                    dataCp = null;
                    System.out.println("[NowPlayingDebug] MediaPlayerInfo failed: " + throwable);
                }

                if (none2 != null) {
                    text2 = none2.message();
                    text3 = none2.artist();
                    none = none2;
                    return;
                }

                MediaTracker.Track playerWindow = findPlayerWindow(modeU);
                if (playerWindow != null && playerWindow.present()) {
                    text2 = playerWindow.message();
                    text3 = playerWindow.artist();
                    none = playerWindow;
                } else {
                    text2 = "";
                    text3 = "";
                    none = MediaTracker.Track.NONE;
                }

                intValue = 0;
            } catch (Throwable throwable) {
                intValue++;
                if (intValue == 1 || intValue % 150 == 0) {
                    ZelestaHud.LOGGER.warn("[zelesta] now playing poll failed (attempt {}): {}", intValue, throwable.toString());
                }
            }
        }
    }

    public static String cleanTitle(String message) {
        return message == null
            ? ""
            : message.replaceAll(
                    "(?i)\\s*[\\[\\(](speed\\s*up|sped\\s*up|slowed|reverb|nightcore|remix|official\\s*(music\\s*)?(video|audio)?|lyric\\s*video|lyrics|teledysk|klip|audio|visualizer|video|hd|4k|hq|clip\\s*officiel|feat\\.?\\s*[^)\\]]+|ft\\.?\\s*[^)\\]]+|prod\\.?\\s*(by\\s*)?[^)\\]]+)[\\]\\)]",
                    ""
                )
                .replaceAll("(?i)\\s*-\\s*(speed\\s*up|sped\\s*up|slowed|nightcore|topic|official\\s*video|teledysk)", "")
                .replaceAll("^\\(\\d+\\)\\s*", "")
                .replaceAll("^[\"']|[\"']$", "")
                .trim();
    }

    public static void playPause() {
        sendMediaKeyAsync(none.isPlaying() ? 11 : 10, 179);
        if (none.present()) {
            none = new MediaTracker.Track(none.artist(), none.message(), !none.isPlaying(), none.app());
        }

        if (scheduledExecutorService != null) {
            scheduledExecutorService.schedule(MediaTracker::pollTrack, 100L, TimeUnit.MILLISECONDS);
        }
    }

    private static NativeImage generatePlaceholderArt(String text, String text2) {
        short short1 = 128;
        NativeImage nativeImage = new NativeImage(Format.RGBA, short1, short1, false);
        float f = (float)short1 / 2.0F;
        float f1 = (float)short1 / 2.0F;
        int i = Math.abs((text + "::" + text2).hashCode());
        int j = 120 + i % 110;
        int k = 80 + (i >> 8) % 110;
        int l = 180 + (i >> 16) % 75;

        for (int i1 = 0; i1 < short1; i1++) {
            for (int j1 = 0; j1 < short1; j1++) {
                float f2 = (float)j1 - f;
                float f3 = (float)i1 - f1;
                float length = (float)Math.sqrt((double)(f2 * f2 + f3 * f3));
                int k1;
                if (length > f) {
                    k1 = 0;
                } else if (length > f - 2.0F) {
                    float clamped = Math.clamp((f - length) / 2.0F, 0.0F, 1.0F);
                    k1 = (int)(clamped * 255.0F) << 24 | 1118486;
                } else if (length > 28.0F) {
                    float sin = (float)Math.sin((double)(length * 1.8F));
                    int clamped = 22 + (int)(sin * 10.0F);
                    float angle = (float)Math.atan2((double)f3, (double)f2);
                    float f7 = (float)Math.pow(Math.abs(Math.cos((double)(angle * 2.0F + 0.5F))), 8.0) * 35.0F;
                    clamped = Math.clamp((long)(clamped + (int)f7), 12, 85);
                    k1 = 0xFF000000 | clamped << 16 | clamped << 8 | clamped + 4;
                } else if (length > 9.0F) {
                    float f9 = (length - 9.0F) / 19.0F;
                    int clamped = Math.clamp((long)((int)((float)j * (1.0F - f9 * 0.4F))), 0, 255);
                    int clamped2 = Math.clamp((long)((int)((float)k * (1.0F - f9 * 0.4F))), 0, 255);
                    int clamped3 = Math.clamp((long)((int)((float)l * (1.0F - f9 * 0.4F))), 0, 255);
                    k1 = 0xFF000000 | clamped << 16 | clamped2 << 8 | clamped3;
                } else {
                    k1 = -16250870;
                }

                nativeImage.setColorArgb(j1, i1, k1);
            }
        }

        return nativeImage;
    }

    private static void registerAlbumArt(String text, NativeImage nativeImage) {
        MinecraftClient client = MinecraftClient.getInstance();
        client.execute(() -> {
            try {
                NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(() -> "album_art", nativeImage);
                nativeImageBackedTexture.upload();
                Identifier id = Identifier.of("zelesta", "album_" + Math.abs(text.hashCode()));
                client.getTextureManager().registerTexture(id, nativeImageBackedTexture);
                MAP_2.put(text, id);
                identifier = id;
            } catch (Throwable throwable) {
            }
        });
    }

    public static int syllables(String word) {
        if (word != null && !word.isEmpty()) {
            int i = 0;
            boolean flag = false;
            boolean flag1 = false;
            String word2 = word.toLowerCase(Locale.ROOT);

            for (int j = 0; j < word2.length(); j++) {
                char c0 = word2.charAt(j);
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

    public static Identifier albumCover(MediaTracker.Track track) {
        if (track != null && track.present()) {
            String s = (track.artist() + ":::" + track.message()).toLowerCase(Locale.ROOT);
            if (MAP_2.containsKey(s)) {
                return MAP_2.get(s);
            } else {
                if (!s.equals(text4)) {
                    text4 = s;
                    CompletableFuture.runAsync(
                        () -> {
                            try {
                                byte[] abyte = null;
                                String text2 = text;
                                if (text2 != null) {
                                    try {
                                        abyte = WindowsMedia.artwork(text2);
                                    } catch (Throwable throwable) {
                                    }
                                }

                                if (abyte != null && abyte.length > 0 && abyte.length <= 5242880) {
                                    try {
                                        label162: {
                                            try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(abyte)) {
                                                NativeImage nativeImage = NativeImage.read(byteArrayInputStream);
                                                if (nativeImage == null
                                                    || nativeImage.getWidth() <= 0
                                                    || nativeImage.getHeight() <= 0
                                                    || nativeImage.getWidth() > 2048
                                                    || nativeImage.getHeight() > 2048) {
                                                    if (nativeImage != null) {
                                                        nativeImage.close();
                                                    }
                                                    break label162;
                                                }

                                                registerAlbumArt(s, nativeImage);
                                            }

                                            return;
                                        }
                                    } catch (Throwable throwable) {
                                    }
                                }

                                String s8 = cleanTitle(track.message());
                                String s9 = track.artist();
                                String s2 = (s9 != null && !s9.isEmpty() ? s9 + " " : "") + s8;
                                if (s8.contains(" - ")) {
                                    s2 = s8.replace(" - ", " ");
                                }

                                String s3 = "https://itunes.apple.com/search?term=" + URLEncoder.encode(s2, StandardCharsets.UTF_8) + "&entity=song&limit=1";
                                HttpClient httpClient = HttpClient.newBuilder().followRedirects(Redirect.ALWAYS).connectTimeout(Duration.ofSeconds(3L)).build();
                                HttpRequest request = HttpRequest.newBuilder(URI.create(s3))
                                    .timeout(Duration.ofSeconds(3L))
                                    .header(
                                        "User-Agent",
                                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                                    )
                                    .GET()
                                    .build();
                                HttpResponse response = httpClient.send(request, BodyHandlers.ofString());
                                String s4 = null;
                                if (response.statusCode() == 200) {
                                    String s5 = (String)response.body();
                                    boolean flag = true;
                                    if (s9 != null && !s9.isEmpty()) {
                                        String s6 = s5.toLowerCase(Locale.ROOT);
                                        String s7 = s9.toLowerCase(Locale.ROOT);
                                        flag = s6.contains("\"artistname\":\"" + s7) || s6.contains(s7);
                                    }

                                    if (flag) {
                                        int index = s5.indexOf("\"artworkUrl100\":\"");
                                        if (index > 0) {
                                            int k = index + 17;
                                            int index2 = s5.indexOf("\"", k);
                                            if (index2 > k) {
                                                s4 = s5.substring(k, index2).replace("100x100bb.jpg", "300x300bb.jpg");
                                            }
                                        }
                                    }
                                }

                                boolean flag1 = false;
                                if (s4 != null) {
                                    try {
                                        HttpRequest request2 = HttpRequest.newBuilder(URI.create(s4))
                                            .timeout(Duration.ofSeconds(3L))
                                            .header(
                                                "User-Agent",
                                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                                            )
                                            .GET()
                                            .build();
                                        HttpResponse response2 = httpClient.send(request2, BodyHandlers.ofByteArray());
                                        if (response2.statusCode() == 200
                                            && response2.body() != null
                                            && ((byte[])response2.body()).length > 0
                                            && ((byte[])response2.body()).length <= 5242880) {
                                            try (ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream((byte[])response2.body())) {
                                                NativeImage nativeImage = NativeImage.read(byteArrayInputStream);
                                                if (nativeImage != null
                                                    && nativeImage.getWidth() > 0
                                                    && nativeImage.getHeight() > 0
                                                    && nativeImage.getWidth() <= 2048
                                                    && nativeImage.getHeight() <= 2048) {
                                                    registerAlbumArt(s, nativeImage);
                                                    flag1 = true;
                                                } else if (nativeImage != null) {
                                                    nativeImage.close();
                                                }
                                            }
                                        }
                                    } catch (Throwable throwable) {
                                    }
                                }

                                if (!flag1) {
                                    NativeImage nativeImage = generatePlaceholderArt(s8, s9);
                                    registerAlbumArt(s, nativeImage);
                                }
                            } catch (Throwable throwable) {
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

    public static long vocalEndMs(MediaTracker.Line line) {
        if (line.hasWordTimings() && line.wordEndMs().length > 0) {
            return Math.max(line.startMs() + 1L, line.wordEndMs()[line.wordEndMs().length - 1]);
        } else {
            long i = Math.max(1L, line.endMs() - line.startMs());
            int j = 0;
            if (line.words() != null) {
                for (String word : line.words()) {
                    j += syllables(word);
                }
            }

            long k = (long)((double)(160L + (long)Math.max(1, j) * 215L) * 1.25);
            long l = i - Math.min(300L, i / 12L);
            return line.startMs() + Math.max(Math.min(i, 400L), Math.min(l, k));
        }
    }

    public static MediaTracker.Line activeLine(List<MediaTracker.Line> list, long var1) {
        if (list != null && !list.isEmpty()) {
            int i = lineIndexAt(list, var1);
            if (i < 0) {
                return null;
            } else {
                MediaTracker.Line line = list.get(i);
                if (!line.isInstrumental() && line.text() != null && !line.text().isBlank()) {
                    return var1 < displayEndMs(line) ? line : null;
                } else {
                    return null;
                }
            }
        } else {
            return null;
        }
    }

    private static String decodeUnicodeEscapes(String lyric) {
        if (lyric != null && lyric.contains("\\u")) {
            Matcher matcher = Pattern.compile("\\\\u([0-9a-fA-F]{4})").matcher(lyric);
            StringBuilder builder = new StringBuilder();

            while (matcher.find()) {
                int i = Integer.parseInt(matcher.group(1), 16);
                matcher.appendReplacement(builder, Matcher.quoteReplacement(String.valueOf((char)i)));
            }

            matcher.appendTail(builder);
            return builder.toString();
        } else {
            return lyric;
        }
    }

    private static boolean hasCyrillic(String message) {
        if (message == null) {
            return false;
        } else {
            for (int i = 0; i < message.length(); i++) {
                char c0 = message.charAt(i);
                if (c0 >= 1024 && c0 <= 1279 || c0 >= 1280 && c0 <= 1327) {
                    return true;
                }
            }

            return false;
        }
    }

    private static boolean matchesScript(String message, String lyric, String lyric2) {
        if (lyric2 != null && !lyric2.isEmpty()) {
            boolean flag = hasCyrillic(message) || hasCyrillic(lyric);
            if (!flag) {
                int i = 0;
                int j = 0;

                for (int k = 0; k < lyric2.length(); k++) {
                    char c0 = lyric2.charAt(k);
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

    public static List<MediaTracker.Line> parseLrc(String text, String message, String lyric, int var3, boolean var4, boolean var5) {
        JsonElement jsonElement;
        try {
            jsonElement = JsonParser.parseString(text);
        } catch (JsonParseException jsonParseException) {
            ZelestaHud.LOGGER.warn("[zelesta] lyrics response is not valid JSON: {}", jsonParseException.toString());
            return null;
        }

        JsonArray jsonArray = new JsonArray();
        if (jsonElement.isJsonObject()) {
            jsonArray.add(jsonElement);
        } else if (jsonElement.isJsonArray()) {
            jsonArray = jsonElement.getAsJsonArray();
        }

        JsonObject bestMatch = pickBestMatch(jsonArray, message, lyric, var3, var4, var5);
        if (bestMatch == null) {
            return null;
        } else {
            String lyric2 = stringOrNull(bestMatch, "syncedLyrics");
            List rawLrcString = parseRawLrcString(lyric2);
            if (!rawLrcString.isEmpty() && bestMatch.has("hasWordSync") && bestMatch.get("hasWordSync").getAsBoolean()) {
                rawLrcString = mergeWordTimings(rawLrcString, LyricsParser.parse(stringOrNull(bestMatch, "lyricsfile")));
            }

            return rawLrcString.isEmpty() ? null : rawLrcString;
        }
    }

    private static Set<String> wordSet(String lyric) {
        HashSet set = new HashSet();

        for (String s : lyric.replaceAll("\\[[^\\]]*]", " ").toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+")) {
            if (!s.isEmpty()) {
                set.add(s);
            }
        }

        return set;
    }

    private static boolean isSimilarWordSet(Set<String> set, Set<String> set2) {
        int i = 0;

        for (String s : set) {
            if (set2.contains(s)) {
                i++;
            }
        }

        return i * 2 > set.size() + set2.size() - i;
    }

    private static boolean matchesArtist(JsonObject json, String text) {
        String s = text != null ? text.trim().toLowerCase(Locale.ROOT) : "";
        if (s.isEmpty()) {
            return false;
        } else if (json.has("artists") && json.get("artists").isJsonArray()) {
            for (JsonElement artist : json.getAsJsonArray("artists")) {
                String s1 = artist.isJsonObject() ? stringOrNull(artist.getAsJsonObject(), "name") : null;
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

    private static boolean matchesDuration(JsonObject json, int var1) {
        return var1 > 0
            && json.has("duration")
            && !json.get("duration").isJsonNull()
            && Math.abs((double)json.get("duration").getAsLong() / 1000.0 - (double)var1) <= 2.0;
    }

    private static List<MediaTracker.Line> fetchNeteaseLyrics(HttpClient httpClient, String lyric, String message, String text, int var4) {
        try {
            String s = "https://music.163.com/api/search/get/web?csrf_token=&hlpretag=&hlposttag=&s="
                + URLEncoder.encode(lyric, StandardCharsets.UTF_8)
                + "&type=1&offset=0&total=true&limit=1";
            HttpRequest request = HttpRequest.newBuilder(URI.create(s))
                .timeout(Duration.ofSeconds(3L))
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .GET()
                .build();
            HttpResponse response = httpClient.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 200) {
                JsonElement jsonElement = JsonParser.parseString((String)response.body());
                if (jsonElement.isJsonObject()) {
                    JsonObject json = jsonElement.getAsJsonObject().getAsJsonObject("result");
                    if (json != null && json.has("songs")) {
                        JsonArray songs = json.getAsJsonArray("songs");
                        if (songs != null && !songs.isEmpty()) {
                            JsonObject json2 = songs.get(0).getAsJsonObject();
                            String name = json2.has("name") && !json2.get("name").isJsonNull() ? json2.get("name").getAsString() : "";
                            String s2 = cleanTitle(message).toLowerCase(Locale.ROOT);
                            String name2 = name.toLowerCase(Locale.ROOT);
                            if (s2.isEmpty() || name2.isEmpty() || !s2.contains(name2) && !name2.contains(s2)) {
                                return null;
                            }

                            if (!matchesArtist(json2, text) && !matchesDuration(json2, var4)) {
                                return null;
                            }

                            long id = json2.get("id").getAsLong();
                            String s4 = "https://music.163.com/api/song/lyric?os=pc&id=" + id + "&lv=-1&kv=-1&tv=-1";
                            HttpRequest request2 = HttpRequest.newBuilder(URI.create(s4))
                                .timeout(Duration.ofSeconds(3L))
                                .header(
                                    "User-Agent",
                                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                                )
                                .GET()
                                .build();
                            HttpResponse response2 = httpClient.send(request2, BodyHandlers.ofString(StandardCharsets.UTF_8));
                            if (response2.statusCode() == 200) {
                                JsonObject json3 = JsonParser.parseString((String)response2.body()).getAsJsonObject();
                                if (json3.has("lrc")) {
                                    JsonObject lrc = json3.getAsJsonObject("lrc");
                                    if (lrc.has("lyric")) {
                                        String lyric2 = lrc.get("lyric").getAsString();
                                        if (!hasCjk(lyric) && hasCjk(lyric2)) {
                                            return null;
                                        }

                                        if (matchesScript(message, lyric, lyric2)) {
                                            return null;
                                        }

                                        List rawLrcString = parseRawLrcString(lyric2);
                                        if (rawLrcString != null && !rawLrcString.isEmpty()) {
                                            return rawLrcString;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable throwable) {
        }

        return null;
    }

    private static boolean hasCjk(String lyric) {
        if (lyric == null) {
            return false;
        } else {
            for (int i = 0; i < lyric.length(); i++) {
                char c0 = lyric.charAt(i);
                if (c0 >= 19968 && c0 <= '龥') {
                    return true;
                }
            }

            return false;
        }
    }

    private static void fetchLyrics(MediaTracker.Track none) {
        String s = none.artist() + ":::" + none.message();
        Integer integer = MAP.get(s.toLowerCase(Locale.ROOT));
        int i = integer != null && integer > 5 ? integer : 0;
        CompletableFuture.runAsync(() -> {
            try {
                String message = none.message();
                String message2 = cleanTitle(message);
                String s3 = none.artist() != null ? none.artist().trim() : "";
                HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3L)).build();
                List rawLrcString2 = null;
                if (message2.contains(" - ") || message2.contains(" – ")) {
                    String s4 = message2.contains(" - ") ? " - " : " – ";
                    int index = message2.indexOf(s4);
                    String s5 = message2.substring(0, index).trim();
                    String message3 = message2.substring(index + s4.length()).trim();
                    rawLrcString2 = requestLyrics(httpClient, lrclibGetUrl(s5, message3, i), message3, s5, i, false);
                    if (rawLrcString2 == null || rawLrcString2.isEmpty()) {
                        rawLrcString2 = requestLyrics(httpClient, lrclibSearchUrl(s5 + " " + message3), message3, s5, i, false);
                    }

                    if (rawLrcString2 == null || rawLrcString2.isEmpty()) {
                        rawLrcString2 = fetchNeteaseLyrics(httpClient, s5 + " " + message3, message3, s5, i);
                    }
                }

                if ((rawLrcString2 == null || rawLrcString2.isEmpty()) && !s3.isEmpty()) {
                    rawLrcString2 = requestLyrics(httpClient, lrclibGetUrl(s3, message2, i), message2, s3, i, false);
                }

                if (rawLrcString2 == null || rawLrcString2.isEmpty()) {
                    rawLrcString2 = requestLyrics(httpClient, lrclibSearchUrl((!s3.isEmpty() ? s3 + " " : "") + message2), message2, s3, i, false);
                }

                if ((rawLrcString2 == null || rawLrcString2.isEmpty()) && !s3.isEmpty()) {
                    rawLrcString2 = fetchNeteaseLyrics(httpClient, s3 + " " + message2, message2, s3, i);
                }

                if (rawLrcString2 == null || rawLrcString2.isEmpty()) {
                    rawLrcString2 = requestLyrics(httpClient, lrclibSearchUrl(message2), message2, s3, i, false);
                }

                if (rawLrcString2 == null || rawLrcString2.isEmpty()) {
                    rawLrcString2 = fetchNeteaseLyrics(httpClient, message2, message2, s3, i);
                }

                if (rawLrcString2 == null || rawLrcString2.isEmpty()) {
                    rawLrcString2 = requestLyrics(httpClient, lrclibSearchUrl(message), message, s3, i, false);
                }

                if (rawLrcString2 == null || rawLrcString2.isEmpty()) {
                    rawLrcString2 = fetchNeteaseLyrics(httpClient, message, message, s3, i);
                }

                if (rawLrcString2 == null || rawLrcString2.isEmpty()) {
                    rawLrcString2 = requestLyricsFrom(httpClient, lrclibSearchUrl((!s3.isEmpty() ? s3 + " " : "") + message2), message2, s3, i, false, true);
                }

                if (rawLrcString2 != null && !rawLrcString2.isEmpty()) {
                    if (s.equals(text5)) {
                        rawLrcString = rawLrcString2;
                    }

                    if (i > 0 && !hasWordTimings(rawLrcString2)) {
                        tryLyricsWithSplitTitle(httpClient, s, message2, s3, i, rawLrcString2);
                    }
                } else {
                    ZelestaHud.LOGGER.info("[zelesta] no lyrics found for \"{}\" by \"{}\"", message2, s3);
                }
            } catch (Throwable throwable) {
                ZelestaHud.LOGGER.warn("[zelesta] lyrics fetch failed: {}", throwable.toString());
            }
        });
    }

    private static void tryLyricsWithSplitTitle(HttpClient httpClient, String text, String message, String text2, int var4, List<MediaTracker.Line> rawLrcString2) {
        String s = message.contains(" - ") ? " - " : " – ";
        int index = message.indexOf(s);
        String s1 = index >= 0 ? message.substring(0, index).trim() : text2;
        String message2 = index >= 0 ? message.substring(index + s.length()).trim() : message;
        String message3 = s1.isEmpty() ? message2 : s1 + " " + message2;
        List rawLrcString3 = requestLyrics(httpClient, lrclibSearchUrl(message3), message2, s1, var4, true);
        if (rawLrcString3 != null && hasWordTimings(rawLrcString3) && text.equals(text5) && rawLrcString == rawLrcString2) {
            List rawLrcString4 = mergeWordTimings(rawLrcString2, rawLrcString3);
            if (hasWordTimings(rawLrcString4)) {
                rawLrcString = rawLrcString4;
            }
        }
    }

    private static boolean hasWordTimings(List<MediaTracker.Line> rawLrcString) {
        return rawLrcString.stream().anyMatch(MediaTracker.Line::hasWordTimings);
    }

    private static String lrclibSearchUrl(String message) {
        return "https://lrclib.net/api/search?q=" + URLEncoder.encode(message, StandardCharsets.UTF_8);
    }

    private static List<MediaTracker.Line> requestLyrics(HttpClient httpClient, String text, String message, String text2, int var4, boolean var5) {
        return requestLyricsFrom(httpClient, text, message, text2, var4, var5, false);
    }

    private static JsonObject pickBestMatch(JsonArray jsonArray, String message, String lyric, int var3, boolean var4, boolean var5) {
        String s = cleanTitle(message).toLowerCase(Locale.ROOT);
        String lyric2 = lyric != null ? lyric.toLowerCase(Locale.ROOT) : "";
        JsonObject bestMatch = null;
        double d0 = -1.0;
        boolean flag = false;
        ArrayList list = new ArrayList();
        ArrayList list2 = new ArrayList();
        int i = 0;

        for (JsonElement jsonElement : jsonArray) {
            if (jsonElement.isJsonObject()) {
                JsonObject bestMatch2 = jsonElement.getAsJsonObject();
                String lyric3 = stringOrNull(bestMatch2, "syncedLyrics");
                if (lyric3 != null) {
                    String s3 = Optional.ofNullable(stringOrNull(bestMatch2, "trackName")).orElse("").toLowerCase(Locale.ROOT);
                    String s4 = Optional.ofNullable(stringOrNull(bestMatch2, "artistName")).orElse("").toLowerCase(Locale.ROOT);
                    boolean flag1 = !s3.isEmpty() && (s3.contains(s) || s.contains(s3));
                    boolean flag2 = !lyric2.isEmpty() && !s4.isEmpty() && (s4.contains(lyric2) || lyric2.contains(s4));
                    double d1 = var3 > 0 && bestMatch2.has("duration") && !bestMatch2.get("duration").isJsonNull()
                        ? Math.abs(bestMatch2.get("duration").getAsDouble() - (double)var3)
                        : Double.MAX_VALUE;
                    boolean flag4 = d1 <= 2.0;
                    if (bestMatch2.has("hasWordSync") && bestMatch2.get("hasWordSync").getAsBoolean()) {
                        boolean var39 = true;
                    } else {
                        boolean d4 = false;
                    }

                    if (flag1 && (flag2 || flag4)) {
                        list.add(bestMatch2);
                        list2.add(wordSet(lyric3));
                        if (matchesScript(message, lyric, lyric3)) {
                            i++;
                        }
                    }
                }
            }
        }

        boolean flag5 = list.size() >= 3 && i * 2 > list.size();

        for (int k = 0; k < list.size(); k++) {
            JsonObject bestMatch2 = (JsonObject)list.get(k);
            boolean flag6 = matchesScript(message, lyric, stringOrNull(bestMatch2, "syncedLyrics"));
            if (var5 || flag6 == flag5) {
                String s5 = Optional.ofNullable(stringOrNull(bestMatch2, "artistName")).orElse("").toLowerCase(Locale.ROOT);
                boolean flag7 = !lyric2.isEmpty() && !s5.isEmpty() && (s5.contains(lyric2) || lyric2.contains(s5));
                double d3 = var3 > 0 && bestMatch2.has("duration") && !bestMatch2.get("duration").isJsonNull()
                    ? Math.abs(bestMatch2.get("duration").getAsDouble() - (double)var3)
                    : Double.MAX_VALUE;
                boolean flag8 = d3 <= 2.0;
                boolean flag3 = bestMatch2.has("hasWordSync") && bestMatch2.get("hasWordSync").getAsBoolean();
                if (!var4 || flag3 && flag8) {
                    int l = 0;

                    for (int j = 0; j < list.size(); j++) {
                        if (j != k && isSimilarWordSet((Set<String>)list2.get(k), (Set<String>)list2.get(j))) {
                            l++;
                        }
                    }

                    double d4 = list.size() > 1 ? (double)l / (double)(list.size() - 1) : 0.0;
                    double d2 = (double)(flag7 ? 2 : 0) + (s5.equals(lyric2) ? 0.5 : 0.0) + (double)(flag8 ? 4 : 0) + 3.0 * d4 + 1.0 / (1.0 + d3);
                    if (d2 > d0 || d2 == d0 && flag3 && !flag) {
                        d0 = d2;
                        bestMatch = bestMatch2;
                        flag = flag3;
                    }
                }
            }
        }

        return s.isEmpty() ? null : bestMatch;
    }

    private static List<MediaTracker.Line> mergeWordTimings(List<MediaTracker.Line> rawLrcString, List<MediaTracker.Line> rawLrcString2) {
        HashMap map = new HashMap();

        for (MediaTracker.Line line : rawLrcString2) {
            if (line.hasWordTimings()) {
                map.put(line.startMs(), line);
            }
        }

        ArrayList list = new ArrayList(rawLrcString.size());

        for (MediaTracker.Line line : rawLrcString) {
            MediaTracker.Line line2 = (MediaTracker.Line)map.get(line.startMs());
            if (line2 != null && !line.isInstrumental() && Arrays.equals(line.words(), line2.words())) {
                list.add(
                    new MediaTracker.Line(
                        line.startMs(),
                        line.endMs(),
                        line.text(),
                        line.words(),
                        false,
                        line2.wordStartMs(),
                        line2.wordEndMs()
                    )
                );
            } else {
                list.add(line);
            }
        }

        return list;
    }

    private static String stringOrNull(JsonObject bestMatch, String text) {
        return bestMatch.has(text) && !bestMatch.get(text).isJsonNull() ? bestMatch.get(text).getAsString() : null;
    }

    private static void sendKeyInput(int var0, int var1) {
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

    private static String lrclibGetUrl(String text, String message, int var2) {
        String s = "https://lrclib.net/api/get?artist_name="
            + URLEncoder.encode(text, StandardCharsets.UTF_8)
            + "&track_name="
            + URLEncoder.encode(message, StandardCharsets.UTF_8);
        return var2 > 0 ? s + "&duration=" + var2 : s;
    }

    private static List<MediaTracker.Line> requestLyricsFrom(HttpClient httpClient, String text, String message, String lyric, int var4, boolean var5, boolean var6) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(text))
                .timeout(Duration.ofSeconds(5L))
                .header("User-Agent", "zelesta/1.0.0 (https://github.com/zelesta)")
                .GET()
                .build();
            HttpResponse response = httpClient.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 429 || response.statusCode() == 503) {
                long i = response.headers().firstValueAsLong("Retry-After").orElse(1L);
                Thread.sleep(Math.clamp(i, 1L, 3L) * 1000L);
                response = httpClient.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
            }

            if (response.statusCode() == 200) {
                List lrc = parseLrc((String)response.body(), message, lyric, var4, var5, var6);
                if (lrc != null && !lrc.isEmpty()) {
                    return lrc;
                }
            } else if (response.statusCode() != 404) {
                ZelestaHud.LOGGER.info("[zelesta] lyrics request {} returned HTTP {}", text, response.statusCode());
            }
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            ZelestaHud.LOGGER.warn("[zelesta] lyrics request {} failed: {}", text, exception.toString());
        }

        return null;
    }

    public static String sanitizeLyricText(String text) {
        if (text == null) {
            return "";
        } else {
            String text2 = text.trim();
            if (isInstrumentalText(text2)) {
                return "";
            } else {
                text2 = text2.replaceAll(
                    "(?i)[\\[\\(](sounds?|music|instrumental(\\s*break)?|guitar(\\s*solo)?|drum(\\s*solo)?|piano(\\s*solo)?|intro|outro|applause|cheering|laughter|whistling|solo|interlude)[\\]\\)]",
                    ""
                );
                return text2.replaceAll("\\s+", " ").trim();
            }
        }
    }

    public static long getSessionPositionMs(MediaTracker.Track track) {
        MediaTracker.Data_cp data = dataCp;
        return data != null && track != null && data.matches(track) ? data.at(nowMs()) : -1L;
    }

    public static long getSessionPositionMs() {
        return getSessionPositionMs(none);
    }

    public static List<MediaTracker.Line> lyrics(MediaTracker.Track track) {
        if (track != null && track.present()) {
            String s = track.artist() + ":::" + track.message();
            long lastTime = System.currentTimeMillis();
            if (!s.equals(text5)) {
                text5 = s;
                rawLrcString = null;
                lastTime2 = lastTime;
                fetchLyrics(track);
            } else if (rawLrcString == null && lastTime - lastTime2 > 30000L) {
                lastTime2 = lastTime;
                fetchLyrics(track);
            }

            return rawLrcString;
        } else {
            return null;
        }
    }

    private static List<MediaTracker.Line> parseLyrics(String text, String message, String lyric, int var3, boolean var4) {
        return parseLrc(text, message, lyric, var3, var4, false);
    }

    public static MediaTracker.Track selection(MediaTracker.Mode_u mode) {
        if (track2 != null) {
            return track2;
        } else {
            modeU = mode;
            lastTime = System.currentTimeMillis();
            if (supported() && scheduledExecutorService == null) {
                ensurePollingStarted();
            }

            return none;
        }
    }

    @Environment(EnvType.CLIENT)
    private static record Data_cp(MediaTracker.Track track, long reportedMs, long positionMs, long sampledAt, boolean playing) {
        public boolean matches(MediaTracker.Track track) {
            return this.track.artist().equals(track.artist()) && this.track.message().equals(track.message()) && this.track.app().equals(track.app());
        }

        public long at(long nowMs) {
            return this.playing ? this.positionMs + (nowMs - this.sampledAt) : this.positionMs;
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
