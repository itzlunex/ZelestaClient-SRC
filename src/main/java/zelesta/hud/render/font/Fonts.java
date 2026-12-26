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
    private static Fonts.Mode_ab modeAb = Fonts.Mode_ab.INTER;
    private static Fonts.Mode_ab modeAb2 = Fonts.Mode_ab.INTER;
    private static Path path;
    private static long longValue;
    private static CompletableFuture<MsdfFont.Inner_bd> completableFuture2;
    private static MsdfFont msdfFont2;
    private static boolean flag;

    private Fonts() {
    }

    public static MsdfFont get(FontWeight var0) {
        Fonts.Mode_ab fonts$mode_ab = var0.display() ? modeAb2 : modeAb;
        if (fonts$mode_ab == Fonts.Mode_ab.CUSTOM) {
            MsdfFont msdffont = priv_faw();
            if (msdffont != null) {
                return msdffont;
            }

            fonts$mode_ab = Fonts.Mode_ab.INTER;
        }

        return priv_oaw(fonts$mode_ab.file(var0));
    }

    public static void configure(Fonts.Mode_ab var0, Fonts.Mode_ab var1, Path var2) {
        modeAb = var0;
        modeAb2 = var1;
        boolean flagx = var0 == Fonts.Mode_ab.CUSTOM || var1 == Fonts.Mode_ab.CUSTOM;
        if (flagx && var2 != null) {
            long i;
            try {
                i = Files.getLastModifiedTime(var2).toMillis();
            } catch (IOException var7) {
                i = 0L;
            }

            if (!var2.equals(path) || i != longValue) {
                path = var2;
                longValue = i;
                flag = false;
                String s = "custom_" + Integer.toHexString(var2.toAbsolutePath().toString().hashCode());
                completableFuture2 = CompletableFuture.supplyAsync(() -> priv_law(var2, s), Fonts::priv_maw);
            }
        }
    }

    private static MsdfFont priv_paw(CompletableFuture<MsdfFont.Inner_bd> var0, String var1) {
        try {
            return new MsdfFont(var0.join());
        } catch (RuntimeException var3) {
            ZelestaHud.LOGGER.error("[zelesta] font {} failed", var1, var3);
            return null;
        }
    }

    private static void priv_gaw(String var0) {
        if (SET.add(var0)) {
            MAP.put(var0, CompletableFuture.supplyAsync(() -> priv_waw(var0, MsdfFont.defaultCharset(), 48), Fonts::priv_maw));
        }
    }

    private static MsdfFont.Inner_bd priv_law(Path var0, String var1) {
        long i = System.nanoTime();

        try {
            MsdfFont.Inner_bd msdffont$inner_bd = new MsdfFont.Inner_bd(var1, Files.readAllBytes(var0), MsdfFont.defaultCharset(), 48);
            ZelestaHud.LOGGER.info("[zelesta] custom font '{}' prepared in {} ms", var0.getFileName(), (System.nanoTime() - i) / 1000000L);
            return msdffont$inner_bd;
        } catch (IOException var5) {
            throw new UncheckedIOException(var5);
        }
    }

    private static MsdfFont priv_faw() {
        if (flag) {
            return null;
        } else {
            if (completableFuture2 != null && completableFuture2.isDone()) {
                CompletableFuture completablefuture = completableFuture2;
                completableFuture2 = null;
                MsdfFont msdffont = priv_paw(completablefuture, String.valueOf(path));
                if (msdffont == null) {
                    flag = true;
                } else {
                    msdfFont2 = msdffont;
                }
            }

            return msdfFont2;
        }
    }

    private static MsdfFont.Inner_bd priv_waw(String var0, int[] var1, int var2) {
        long i = System.nanoTime();
        String s = "/assets/zelesta/fonts/" + var0;

        try {
            MsdfFont.Inner_bd msdffont$inner_bd1;
            try (InputStream inputstream = Fonts.class.getResourceAsStream(s)) {
                if (inputstream == null) {
                    throw new FileNotFoundException(s);
                }

                MsdfFont.Inner_bd msdffont$inner_bd = new MsdfFont.Inner_bd(var0, inputstream.readAllBytes(), var1, var2);
                ZelestaHud.LOGGER.info("[zelesta] font '{}' prepared in {} ms", var0, (System.nanoTime() - i) / 1000000L);
                msdffont$inner_bd1 = msdffont$inner_bd;
            }

            return msdffont$inner_bd1;
        } catch (IOException var12) {
            throw new UncheckedIOException(var12);
        }
    }

    private static void priv_maw(Runnable var0) {
        Thread thread = new Thread(var0, "zelesta Font Loader");
        thread.setDaemon(true);
        thread.start();
    }

    private static MsdfFont priv_oaw(String var0) {
        MsdfFont msdffont = MAP_2.get(var0);
        if (msdffont != null) {
            return msdffont;
        } else {
            priv_gaw(var0);
            CompletableFuture completablefuture = MAP.get(var0);
            if (completablefuture != null && completablefuture.isDone()) {
                MAP.remove(var0);
                msdffont = priv_paw(completablefuture, var0);
                if (msdffont != null) {
                    MAP_2.put(var0, msdffont);
                }

                return msdffont;
            } else {
                return null;
            }
        }
    }

    public static void preload() {
        for (FontWeight fontweight : FontWeight.values()) {
            priv_gaw(Fonts.Mode_ab.INTER.file(fontweight));
        }

        if (completableFuture == null) {
            completableFuture = CompletableFuture.supplyAsync(() -> priv_waw("lucide.ttf", LucideIcons.all(), 64), Fonts::priv_maw);
        }
    }

    public static MsdfFont textures() {
        if (msdfFont == null && completableFuture != null && completableFuture.isDone()) {
            msdfFont = priv_paw(completableFuture, "lucide.ttf");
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

        public String file(FontWeight var1) {
            return switch (this) {
                case INTER -> {
                    switch (var1) {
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
                    switch (var1) {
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
                    switch (var1) {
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
