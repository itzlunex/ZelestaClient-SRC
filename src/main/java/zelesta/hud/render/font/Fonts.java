package zelesta.hud.render.font;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.ZelestaHud;

@Environment(EnvType.CLIENT)
public final class Fonts {
    private static final Map<String, CompletableFuture<MsdfFont.Inner_bd>> MAP = new HashMap<>();
    private static final Map<String, MsdfFont> MAP_2 = new HashMap<>();
    private static final Set<String> SET = new HashSet<>();
    private static CompletableFuture<MsdfFont.Inner_bd> completableFuture;
    private static MsdfFont msdfFont;
    private static Fonts.Mode_ab inter = Fonts.Mode_ab.INTER;
    private static Fonts.Mode_ab inter2 = Fonts.Mode_ab.INTER;
    private static Path path;
    private static long longValue;
    private static CompletableFuture<MsdfFont.Inner_bd> completableFuture2;
    private static MsdfFont msdfFont2;
    private static boolean flag;

    private Fonts() {
    }

    public static MsdfFont get(FontWeight medium) {
        Fonts.Mode_ab inter3 = medium.display() ? inter2 : inter;
        if (inter3 == Fonts.Mode_ab.CUSTOM) {
            MsdfFont customFont = customFont();
            if (customFont != null) {
                return customFont;
            }

            inter3 = Fonts.Mode_ab.INTER;
        }

        return bundledFont(inter3.file(medium));
    }

    public static void configure(Fonts.Mode_ab inter3, Fonts.Mode_ab inter4, Path path2) {
        inter = inter3;
        inter2 = inter4;
        boolean flagx = inter3 == Fonts.Mode_ab.CUSTOM || inter4 == Fonts.Mode_ab.CUSTOM;
        if (flagx && path2 != null) {
            long i;
            try {
                i = Files.getLastModifiedTime(path2).toMillis();
            } catch (IOException ioException) {
                i = 0L;
            }

            if (!path2.equals(path) || i != longValue) {
                path = path2;
                longValue = i;
                flag = false;
                String name = "custom_" + Integer.toHexString(path2.toAbsolutePath().toString().hashCode());
                completableFuture2 = CompletableFuture.supplyAsync(() -> loadFontFile(path2, name), Fonts::startLoaderThread);
            }
        }
    }

    private static MsdfFont awaitFont(CompletableFuture<MsdfFont.Inner_bd> future, String name) {
        try {
            return new MsdfFont(future.join());
        } catch (RuntimeException runtimeException) {
            ZelestaHud.LOGGER.error("[zelesta] font {} failed", name, runtimeException);
            return null;
        }
    }

    private static void startLoadingFont(String name) {
        if (SET.add(name)) {
            MAP.put(name, CompletableFuture.supplyAsync(() -> loadBundledFont(name, MsdfFont.defaultCharset(), 48), Fonts::startLoaderThread));
        }
    }

    private static MsdfFont.Inner_bd loadFontFile(Path path, String name) {
        long now = System.nanoTime();

        try {
            MsdfFont.Inner_bd inner = new MsdfFont.Inner_bd(name, Files.readAllBytes(path), MsdfFont.defaultCharset(), 48);
            ZelestaHud.LOGGER.info("[zelesta] custom font '{}' prepared in {} ms", path.getFileName(), (System.nanoTime() - now) / 1000000L);
            return inner;
        } catch (IOException ioException) {
            throw new UncheckedIOException(ioException);
        }
    }

    private static MsdfFont customFont() {
        if (flag) {
            return null;
        } else {
            if (completableFuture2 != null && completableFuture2.isDone()) {
                CompletableFuture future = completableFuture2;
                completableFuture2 = null;
                MsdfFont msdfFont = awaitFont(future, String.valueOf(path));
                if (msdfFont == null) {
                    flag = true;
                } else {
                    msdfFont2 = msdfFont;
                }
            }

            return msdfFont2;
        }
    }

    private static MsdfFont.Inner_bd loadBundledFont(String name, int[] defaultCharset, int glyphSize) {
        long now = System.nanoTime();
        String s = "/assets/zelesta/fonts/" + name;

        try {
            MsdfFont.Inner_bd inner;
            try (InputStream resourceAsStream = Fonts.class.getResourceAsStream(s)) {
                if (resourceAsStream == null) {
                    throw new FileNotFoundException(s);
                }

                MsdfFont.Inner_bd inner2 = new MsdfFont.Inner_bd(name, resourceAsStream.readAllBytes(), defaultCharset, glyphSize);
                ZelestaHud.LOGGER.info("[zelesta] font '{}' prepared in {} ms", name, (System.nanoTime() - now) / 1000000L);
                inner = inner2;
            }

            return inner;
        } catch (IOException ioException) {
            throw new UncheckedIOException(ioException);
        }
    }

    private static void startLoaderThread(Runnable action) {
        Thread thread = new Thread(action, "zelesta Font Loader");
        thread.setDaemon(true);
        thread.start();
    }

    private static MsdfFont bundledFont(String name) {
        MsdfFont msdfFont = MAP_2.get(name);
        if (msdfFont != null) {
            return msdfFont;
        } else {
            startLoadingFont(name);
            CompletableFuture future = MAP.get(name);
            if (future != null && future.isDone()) {
                MAP.remove(name);
                msdfFont = awaitFont(future, name);
                if (msdfFont != null) {
                    MAP_2.put(name, msdfFont);
                }

                return msdfFont;
            } else {
                return null;
            }
        }
    }

    public static void preload() {
        for (FontWeight medium : FontWeight.values()) {
            startLoadingFont(Fonts.Mode_ab.INTER.file(medium));
        }

        if (completableFuture == null) {
            completableFuture = CompletableFuture.supplyAsync(() -> loadBundledFont("lucide.ttf", LucideIcons.all(), 64), Fonts::startLoaderThread);
        }
    }

    public static MsdfFont textures() {
        if (msdfFont == null && completableFuture != null && completableFuture.isDone()) {
            msdfFont = awaitFont(completableFuture, "lucide.ttf");
            completableFuture = null;
            return msdfFont;
        } else {
            return msdfFont;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_ab {
        INTER,
        ONEST,
        UNBOUNDED,
        CUSTOM;

        public String file(FontWeight medium) {
            return switch (this) {
                case INTER -> {
                    switch (medium) {
                        case REGULAR:
                            yield "inter-regular.ttf";
                        case MEDIUM:
                            yield "inter-medium.ttf";
                        case SEMIBOLD:
                        case DISPLAY:
                            yield "inter-semibold.ttf";
                        case BOLD:
                        case DISPLAY_BOLD:
                        case DISPLAY_BLACK:
                            yield "inter-bold.ttf";
                        default:
                            throw new MatchException(null, null);
                    }
                }
                case ONEST -> {
                    switch (medium) {
                        case REGULAR:
                            yield "onest-regular.ttf";
                        case MEDIUM:
                            yield "onest-medium.ttf";
                        case SEMIBOLD:
                        case DISPLAY:
                            yield "onest-semibold.ttf";
                        case BOLD:
                        case DISPLAY_BOLD:
                        case DISPLAY_BLACK:
                            yield "onest-bold.ttf";
                        default:
                            throw new MatchException(null, null);
                    }
                }
                case UNBOUNDED -> {
                    switch (medium) {
                        case REGULAR:
                        case MEDIUM:
                        case DISPLAY:
                            yield "unbounded-medium.ttf";
                        case SEMIBOLD:
                        case BOLD:
                        case DISPLAY_BOLD:
                            yield "unbounded-bold.ttf";
                        case DISPLAY_BLACK:
                            yield "unbounded-black.ttf";
                        default:
                            throw new MatchException(null, null);
                    }
                }
                case CUSTOM -> null;
            };
        }
    }
}
