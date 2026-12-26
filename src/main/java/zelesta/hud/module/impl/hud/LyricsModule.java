package zelesta.hud.module.impl.hud;

import java.awt.Color;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.hud.Dockable;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.media.MediaTracker;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudColorSetting;
import zelesta.hud.module.setting.HudModeSetting;
import zelesta.hud.module.setting.HudNumberSetting;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.font.MsdfFont;

@Environment(EnvType.CLIENT)
public final class LyricsModule extends HudElement implements Dockable {
    private static final float FLOAT_VALUE = 230.0F;
    private static final float FLOAT_VALUE_2 = 340.0F;
    private static final float FLOAT_VALUE_3 = 24.0F;
    private static final float FLOAT_VALUE_4 = 14.5F;
    private static final float FLOAT_VALUE_5 = 13.7025F;
    private static final float FLOAT_VALUE_6 = 13.0F;
    private static final float FLOAT_VALUE_7 = 5.0F;
    private static final float FLOAT_VALUE_8 = 35.0F;
    private static final float FLOAT_VALUE_9 = 8.0F;
    private static final float FLOAT_VALUE_10 = 0.34F;
    private static final float FLOAT_VALUE_11 = 0.5F;
    private static final float FLOAT_VALUE_12 = 0.6F;
    private static final float FLOAT_VALUE_13 = 0.62F;
    private static final float FLOAT_VALUE_14 = 3.0F;
    private static final float FLOAT_VALUE_15 = 5.0F;
    private static final float FLOAT_VALUE_16 = 3.0F;
    private static final float FLOAT_VALUE_17 = 14.0F;
    private static final float FLOAT_VALUE_18 = 0.6F;
    private static final float FLOAT_VALUE_19 = 22.0F;
    private static final float FLOAT_VALUE_20 = 30.0F;
    private static final long LONG_VALUE = 220L;
    private static final long LONG_VALUE_2 = 6000L;
    private static final long LONG_VALUE_3 = 1500L;
    private static final long LONG_VALUE_4 = 700L;
    private static final String MUSIC = "music";
    private static final String SAMPLE_LYRICS_LINE = "Sample Lyrics Line";
    private final HudModeSetting<LyricsModule.Mode_en> animation = this.add(new HudModeSetting<>("animation", LyricsModule.Mode_en.REVEAL).alias("LIFT", "POP"));
    private final HudModeSetting<LyricsModule.Mode_ev> revealFill = this.add(new HudModeSetting<>("reveal_fill", LyricsModule.Mode_ev.THEME));
    private final HudModeSetting<LyricsModule.Mode_eo> colorMode = this.add(new HudModeSetting<>("color_mode", LyricsModule.Mode_eo.THEME));
    private final HudColorSetting customColor = this.add(new HudColorSetting("custom_color", -1, false));
    private final HudNumberSetting rainbowSpeed = this.add(new HudNumberSetting("rainbow_speed", 1.0, 0.1, 4.0, 0.1, ""));
    private final HudNumberSetting syncOffset = this.add(new HudNumberSetting("sync_offset", 0.0, -1500.0, 1500.0, 10.0, "zelesta.unit.ms"));
    private final HudBooleanSetting indicator = this.add(new HudBooleanSetting("indicator", true));
    private final HudBooleanSetting cues = this.add(new HudBooleanSetting("cues", true));
    public final HudBooleanSetting underWatermark = this.add(new HudBooleanSetting("under_watermark", false));
    private final PieceLayout pieceLayout;
    private final LyricsModule.Inner_kd innerKd = new LyricsModule.Inner_kd();
    private final Map<MediaTracker.Line, LyricsModule.Inner_eu> map = new IdentityHashMap<>();
    private List<MediaTracker.Line> list;
    private List<LyricsModule.Data_co> list2 = List.of();
    private LyricsModule.Data_co dataCo;
    private int intValue;
    private LyricsModule.Data_co dataCo2;
    private int intValue2;
    private long longValue;
    private long longValue2 = 220L;
    private float floatValue = 35.0F;
    private float floatValue2 = 187.0F;

    public LyricsModule() {
        super("lyrics", false, HudAnchor.TOP, 0.0F, 106.0F);
        this.pieceLayout = this.pieces().icon(PieceLayout.IconSide.LEFT).build();
        this.revealFill.visibleWhen(() -> this.animation.get() == LyricsModule.Mode_en.REVEAL);
        this.customColor.visibleWhen(() -> this.colorMode.get() == LyricsModule.Mode_eo.CUSTOM);
        this.rainbowSpeed.visibleWhen(() -> this.colorMode.get() == LyricsModule.Mode_eo.RAINBOW);
    }

    @Override
    public String name() {
        return "Lyrics";
    }

    @Override
    public int icon() {
        return 57634;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        MediaTracker.Track mediatracker$track = MediaTracker.selection(MediaTracker.Mode_u.ANY);
        List listx = this.priv_gae(mediatracker$track);
        boolean flag = var1 != null && var1.preview;
        if (!listx.isEmpty() || flag) {
            int i = this.priv_aaae();
            long j = System.currentTimeMillis();
            float f = var3 / 2.0F;
            priv_xaf(var1, var2, var3);
            this.priv_baf(var1, var2);
            if (listx.isEmpty()) {
                this.priv_saf(var1, var2, f, i, true, j, 0.6F);
                PieceStyle.txt(var1.penalizedPathLength, var1, "Sample Lyrics Line", this.floatValue, f, 14.5F, PieceStyle.txtColor(), false, 0);
            } else {
                long k = this.priv_yae(mediatracker$track);
                boolean flag1 = mediatracker$track.isPlaying();
                LyricsModule.Data_co lyricsmodule$data_co = (LyricsModule.Data_co)listx.get(priv_lae(listx, k));
                LyricsModule.Inner_eu lyricsmodule$inner_eu = lyricsmodule$data_co.kind() == LyricsModule.Kind.LINE
                    ? this.priv_kaf(lyricsmodule$data_co.line(), var1)
                    : null;
                int l = lyricsmodule$inner_eu != null ? lyricsmodule$inner_eu.pageAt(k) : 0;
                if (lyricsmodule$data_co != this.dataCo || l != this.intValue) {
                    this.dataCo2 = this.dataCo;
                    this.intValue2 = this.intValue;
                    this.dataCo = lyricsmodule$data_co;
                    this.intValue = l;
                    long i1 = l == 0 ? lyricsmodule$data_co.start() : (long)Math.ceil(lyricsmodule$inner_eu.wordStart(l));
                    long j1 = lyricsmodule$inner_eu == null ? lyricsmodule$data_co.end() : lyricsmodule$inner_eu.pageEnd(l, lyricsmodule$data_co.end());
                    this.longValue2 = Math.clamp((j1 - i1) / 2L, 1L, 220L);
                    this.longValue = j - Math.clamp(k - i1, 0L, this.longValue2);
                }

                this.priv_saf(var1, var2, f, i, flag1, j, priv_haf(lyricsmodule$inner_eu, k));
                float f2 = Math.clamp((float)(j - this.longValue) / (float)this.longValue2, 0.0F, 1.0F);
                float f1 = priv_uaf(f2);
                var1.clip(this.floatValue, 0.0F, this.floatValue2, var3);
                if (f2 < 1.0F && this.dataCo2 != null) {
                    this.priv_daf(var1, mediatracker$track, this.dataCo2, this.intValue2, k, f - 5.0F * f1, 1.0F - f1, i, flag1, j);
                }

                this.priv_daf(var1, mediatracker$track, lyricsmodule$data_co, l, k, f + 6.0F * (1.0F - f1), f1, i, flag1, j);
                var1.unclip();
            }
        }
    }

    private static MsdfFont priv_eaf(HudContext var0) {
        return var0.bold != null ? var0.bold : (var0.semibold != null ? var0.semibold : var0.medium);
    }

    @Override
    public Measure measure(HudContext var1) {
        MediaTracker.Track mediatracker$track = MediaTracker.selection(MediaTracker.Mode_u.ANY);
        List listx = this.priv_gae(mediatracker$track);
        if (listx.isEmpty()) {
            return var1 != null && var1.preview ? new Measure(230.0F, 24.0F) : new Measure(0.0F, 0.0F);
        } else {
            long i = this.priv_yae(mediatracker$track);
            int j = priv_lae(listx, i);
            LyricsModule.Data_co lyricsmodule$data_co = (LyricsModule.Data_co)listx.get(j);
            float f = this.priv_taf(var1, mediatracker$track, lyricsmodule$data_co, i);
            if (lyricsmodule$data_co.kind() == LyricsModule.Kind.BREAK && lyricsmodule$data_co.end() - i <= 700L && j + 1 < listx.size()) {
                f = Math.max(f, this.priv_taf(var1, mediatracker$track, (LyricsModule.Data_co)listx.get(j + 1), lyricsmodule$data_co.end()));
            } else if (lyricsmodule$data_co.kind() == LyricsModule.Kind.LINE) {
                long k = Math.min(lyricsmodule$data_co.end(), i + 220L);
                LyricsModule.Data_co lyricsmodule$data_co1 = k == lyricsmodule$data_co.end() ? (LyricsModule.Data_co)listx.get(j + 1) : lyricsmodule$data_co;
                if (lyricsmodule$data_co1.kind() == LyricsModule.Kind.LINE) {
                    f = Math.max(f, this.priv_taf(var1, mediatracker$track, lyricsmodule$data_co1, k));
                }
            }

            float f1 = this.priv_aaf();
            return new Measure(Math.clamp(f + f1, f1 + 14.0F + 4.0F, 340.0F), 24.0F);
        }
    }

    private static float priv_caf(HudContext var0, String var1) {
        return (var1.isEmpty() ? 0.0F : PieceStyle.measureText(var0, var1, 13.0F, false) + 3.0F) + 14.0F;
    }

    @Override
    public int dockIcon() {
        return 57634;
    }

    @Override
    public String dockText(HudContext var1) {
        MediaTracker.Track mediatracker$track = MediaTracker.selection(MediaTracker.Mode_u.ANY);
        List listx = this.priv_gae(mediatracker$track);
        if (!listx.isEmpty()) {
            LyricsModule.Data_co lyricsmodule$data_co = (LyricsModule.Data_co)listx.get(priv_lae(listx, this.priv_yae(mediatracker$track)));

            return switch (lyricsmodule$data_co.kind()) {
                case LINE -> lyricsmodule$data_co.line().text().length() > 40
                ? lyricsmodule$data_co.line().text().substring(0, 37) + "..."
                : lyricsmodule$data_co.line().text();
                case BREAK -> this.priv_nae(lyricsmodule$data_co).isEmpty() ? "♪" : this.priv_nae(lyricsmodule$data_co) + "...";
                case OUTRO -> "♪";
            };
        } else {
            return var1 != null && var1.preview ? "Sample Lyrics Line" : "♪";
        }
    }

    private static float priv_iaf(float var0) {
        float f = Math.clamp(var0, 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private List<LyricsModule.Data_co> priv_gae(MediaTracker.Track var1) {
        List listx = MediaTracker.lyrics(var1);
        if (listx != this.list) {
            this.list = listx;
            this.list2 = listx == null ? List.of() : priv_fae(listx);
            this.map.clear();
            this.dataCo = null;
            this.dataCo2 = null;
        }

        return this.list2;
    }

    private static float priv_uaf(float var0) {
        float f = 1.0F - Math.clamp(var0, 0.0F, 1.0F);
        return 1.0F - f * f * f;
    }

    private static List<LyricsModule.Data_co> priv_fae(List<MediaTracker.Line> var0) {
        ArrayList<MediaTracker.Line> arraylist = new ArrayList<>();
        ArrayList arraylist1 = new ArrayList();

        for (MediaTracker.Line mediatracker$line : var0) {
            if (priv_mae(mediatracker$line)) {
                arraylist.add(mediatracker$line);
            } else if (mediatracker$line != null && mediatracker$line.text() != null && !mediatracker$line.text().isBlank()) {
                arraylist1.add(mediatracker$line);
            }
        }

        ArrayList arraylist2 = new ArrayList();
        if (arraylist.isEmpty()) {
            return arraylist2;
        } else {
            MediaTracker.Line mediatracker$line3 = null;
            long i = 0L;

            for (MediaTracker.Line mediatracker$line1 : arraylist) {
                long j = mediatracker$line3 == null ? 0L : mediatracker$line3.startMs();
                MediaTracker.Line mediatracker$line2 = priv_wae(arraylist1, j, mediatracker$line1.startMs(), mediatracker$line3 == null);
                long k = mediatracker$line3 == null
                    ? 0L
                    : (mediatracker$line2 != null ? mediatracker$line2.startMs() : MediaTracker.displayEndMs(mediatracker$line3));
                k = Math.clamp(k, j, mediatracker$line1.startMs());
                long l = mediatracker$line3 == null ? 1L : (mediatracker$line2 != null ? 1500L : 6000L);
                boolean flag = mediatracker$line1.startMs() - k >= l;
                if (mediatracker$line3 != null) {
                    priv_pae(arraylist2, new LyricsModule.Data_co(LyricsModule.Kind.LINE, i, flag ? k : mediatracker$line1.startMs(), mediatracker$line3, null));
                }

                if (flag) {
                    priv_pae(
                        arraylist2,
                        new LyricsModule.Data_co(
                            LyricsModule.Kind.BREAK, k, mediatracker$line1.startMs(), null, mediatracker$line2 != null ? mediatracker$line2.text() : "music"
                        )
                    );
                }

                i = mediatracker$line1.startMs();
                mediatracker$line3 = mediatracker$line1;
            }

            long i1 = Math.max(i + 1L, MediaTracker.displayEndMs(mediatracker$line3));
            arraylist2.add(new LyricsModule.Data_co(LyricsModule.Kind.LINE, i, i1, mediatracker$line3, null));
            arraylist2.add(new LyricsModule.Data_co(LyricsModule.Kind.OUTRO, i1, Long.MAX_VALUE, null, null));
            return arraylist2;
        }
    }

    private int priv_aaae() {
        return switch ((LyricsModule.Mode_eo)this.colorMode.get()) {
            case THEME -> PieceStyle.A();
            case CUSTOM -> this.customColor.getColor();
            case RAINBOW -> {
                float f = (float)(System.currentTimeMillis() % 20000L) / 20000.0F * 4.0F * this.rainbowSpeed.floatValue() % 1.0F;
                yield Color.HSBtoRGB(f, 0.75F, 1.0F);
            }
        };
    }

    private float priv_aaf() {
        return this.priv_bbae(true) + this.priv_bbae(false);
    }

    private static void priv_xaf(HudContext var0, float var1, float var2) {
        boolean flag = PieceStyle.isGlass();
        if (flag) {
            PieceStyle.drawHudGlass(var0, 0.0F, 0.0F, var1, var2, 8.0F);
        }

        PieceStyle.rr(var0.penalizedPathLength, 0.0F, 0.0F, var1, var2, 8.0F, PieceStyle.tileFill());
    }

    private void priv_raf(HudContext var1, LyricsModule.Data_co var2, long var3, float var5, float var6, int var7, boolean var8, long var9) {
        float f = var1.getAlpha * var6;
        int i = PieceStyle.txtColor();
        float f1 = Math.clamp((float)(var3 - var2.start()) / (float)Math.max(1L, var2.end() - var2.start()), 0.0F, 1.0F);
        String s = this.priv_nae(var2);
        float f2 = this.floatValue;
        if (!s.isEmpty()) {
            float f3 = var8 ? 0.85F + 0.15F * (float)Math.sin((double)var9 / 1000.0 * Math.PI * 2.0 / 2.4) : 0.85F;
            PieceStyle.txt(var1.penalizedPathLength, var1, s, f2, var5, 13.0F, HudColors.fade(i, f * 0.62F * f3), false, 0);
            f2 += PieceStyle.measureText(var1, s, 13.0F, false) + 3.0F;
        }

        for (int j = 0; j < 3; j++) {
            float f4 = priv_iaf(f1 * 3.0F - (float)j);
            float f5 = 3.0F + 0.6F * f4;
            float f6 = f2 + (float)j * 5.0F + (3.0F - f5) * 0.5F;
            PieceStyle.rr(var1.penalizedPathLength, f6, var5 - f5 * 0.5F, f5, f5, f5 * 0.5F, HudColors.lerp(i, var7, f4), f * (0.3F + 0.7F * f4));
        }
    }

    private void priv_daf(
        HudContext var1, MediaTracker.Track var2, LyricsModule.Data_co var3, int var4, long var5, float var7, float var8, int var9, boolean var10, long var11
    ) {
        if (!(var8 <= 0.01F)) {
            switch (var3.kind()) {
                case LINE:
                    this.priv_qaf(var1, this.priv_kaf(var3.line(), var1), var4, var5, var7, var8, var9);
                    break;
                case BREAK:
                    this.priv_raf(var1, var3, var5, var7, var8, var9, var10, var11);
                    break;
                case OUTRO:
                    this.priv_zaf(var1, priv_jaf(var2), var7, var8, var11);
            }
        }
    }

    private static float priv_haf(LyricsModule.Inner_eu var0, long var1) {
        if (var0 == null) {
            return 0.3F;
        } else {
            float f = var0.progressAt(var1);
            if (f >= 1.0F) {
                return 0.45F;
            } else {
                double d0 = Math.max(0.0, (double)var1 - var0.wordStart(var0.wordAt(f)));
                return 0.45F + 0.55F * (float)Math.exp(-d0 / 240.0);
            }
        }
    }

    private float priv_bbae(boolean var1) {
        return var1 && this.indicator.isOn() ? 35.0F : 8.0F;
    }

    private String priv_nae(LyricsModule.Data_co var1) {
        return this.cues.isOn() && var1.cue() != null ? var1.cue() : "";
    }

    private void priv_baf(HudContext var1, float var2) {
        boolean flag = this.pieceLayout.iconRight();
        this.floatValue = var1.animate("lyrics:lead", this.priv_bbae(!flag), 0.34, 0.9);
        this.floatValue2 = Math.max(10.0F, var2 - this.floatValue - var1.animate("lyrics:trail", this.priv_bbae(flag), 0.34, 0.9));
    }

    private long priv_yae(MediaTracker.Track var1) {
        return Math.max(0L, MediaTracker.getSessionPositionMs(var1)) + (long)this.syncOffset.floatValue();
    }

    private LyricsModule.Inner_eu priv_kaf(MediaTracker.Line var1, HudContext var2) {
        LyricsModule.Inner_eu lyricsmodule$inner_eu = this.map.computeIfAbsent(var1, var1x -> new LyricsModule.Inner_eu(var1x, var2));
        lyricsmodule$inner_eu.paginate(340.0F - this.priv_aaf());
        return lyricsmodule$inner_eu;
    }

    private static String priv_jaf(MediaTracker.Track var0) {
        String s = var0.message() != null ? var0.message() : "";
        String s1 = var0.artist() != null ? var0.artist().trim() : "";
        return s1.isEmpty() ? s : s + "  ·  " + s1;
    }

    private float priv_taf(HudContext var1, MediaTracker.Track var2, LyricsModule.Data_co var3, long var4) {
        return switch (var3.kind()) {
            case LINE -> {
                LyricsModule.Inner_eu lyricsmodule$inner_eu = this.priv_kaf(var3.line(), var1);
                yield lyricsmodule$inner_eu.pageWidth(lyricsmodule$inner_eu.pageAt(var4));
            }
            case BREAK -> priv_caf(var1, this.priv_nae(var3));
            case OUTRO -> PieceStyle.measureText(var1, priv_jaf(var2), 13.0F, false) + 4.0F;
        };
    }

    private static void priv_pae(List<LyricsModule.Data_co> var0, LyricsModule.Data_co var1) {
        if (var1.end() > var1.start()) {
            var0.add(var1);
        }
    }

    private static MediaTracker.Line priv_wae(List<MediaTracker.Line> var0, long var1, long var3, boolean var5) {
        for (MediaTracker.Line mediatracker$line : var0) {
            if ((mediatracker$line.startMs() > var1 || var5) && mediatracker$line.startMs() < var3) {
                return mediatracker$line;
            }
        }

        return null;
    }

    private static int priv_lae(List<LyricsModule.Data_co> var0, long var1) {
        for (int i = 0; i < var0.size(); i++) {
            if (var1 < var0.get(i).end()) {
                return i;
            }
        }

        return var0.size() - 1;
    }

    private void priv_zaf(HudContext var1, String var2, float var3, float var4, long var5) {
        if (!var2.isEmpty()) {
            int i = HudColors.fade(PieceStyle.txtColor(), var1.getAlpha * var4 * 0.6F);
            float f = PieceStyle.measureText(var1, var2, 13.0F, false);
            if (f <= this.floatValue2) {
                PieceStyle.txt(var1.penalizedPathLength, var1, var2, this.floatValue, var3, 13.0F, i, false, 0);
            } else {
                float f1 = f + 30.0F;
                float f2 = (float)var5 / 1000.0F * 22.0F % f1;
                PieceStyle.txt(var1.penalizedPathLength, var1, var2, this.floatValue - f2, var3, 13.0F, i, false, 0);
                PieceStyle.txt(var1.penalizedPathLength, var1, var2, this.floatValue - f2 + f1, var3, 13.0F, i, false, 0);
            }
        }
    }

    private void priv_qaf(HudContext var1, LyricsModule.Inner_eu var2, int var3, long var4, float var6, float var7, int var8) {
        if (var3 < var2.count) {
            LyricsModule.Mode_en lyricsmodule$mode_en = this.animation.get();
            int i = lyricsmodule$mode_en == LyricsModule.Mode_en.REVEAL && this.revealFill.get() == LyricsModule.Mode_ev.WHITE ? -1 : var8;
            float f = var4 < var2.line.startMs() ? -1.0F : var2.progressAt(var4);
            MsdfFont msdffont = priv_eaf(var1);
            float f1 = msdffont != null ? msdffont.centeredBaseline(var6, 13.7025F) : var6;
            int j = PieceStyle.txtColor();

            for (int k = var3; k < var2.count && var2.pages[k] == var3; k++) {
                String s = var2.words[k];
                float f2 = this.floatValue + var2.xs[k] - var2.xs[var3];
                float f3 = var1.getAlpha * var7 * (var2.backing[k] ? 0.6F : 1.0F);
                int l = HudColors.fade(j, f3);
                int i1 = HudColors.fade(i, f3);
                int j1 = HudColors.fade(l, lyricsmodule$mode_en == LyricsModule.Mode_en.REVEAL ? 0.34F : 0.5F);
                boolean flag = f >= var2.ends[k];
                boolean flag1 = !flag && f >= var2.starts[k];
                int k1 = flag ? (lyricsmodule$mode_en == LyricsModule.Mode_en.REVEAL ? i1 : l) : j1;
                if (flag1) {
                    float f4 = f - var2.starts[k];
                    float f5 = Math.clamp(f4 / Math.max(1.0E-4F, var2.ends[k] - var2.starts[k]), 0.0F, 1.0F);
                    if (msdffont != null) {
                        this.innerKd.configure(lyricsmodule$mode_en, f5, f4 * (float)var2.vocalMs, l, j1, i1);
                        msdffont.drawAnimated(var1.penalizedPathLength, s, f2, f1 - msdffont.getAscent(13.7025F), 13.7025F, 0.0F, l, this.innerKd);
                        continue;
                    }

                    k1 = lyricsmodule$mode_en == LyricsModule.Mode_en.REVEAL ? HudColors.lerp(j1, i1, f5) : l;
                }

                if (msdffont != null) {
                    msdffont.drawAtBaseline(var1.penalizedPathLength, s, f2, f1, 13.7025F, k1);
                } else {
                    PieceStyle.txt(var1.penalizedPathLength, var1, s, f2, var6, 14.5F, k1, true, 0);
                }
            }
        }
    }

    private static boolean priv_mae(MediaTracker.Line var0) {
        return var0 != null && !var0.isInstrumental() && var0.text() != null && !var0.text().isBlank() && var0.words() != null && var0.words().length > 0;
    }

    private void priv_saf(HudContext var1, float var2, float var3, int var4, boolean var5, long var6, float var8) {
        if (this.indicator.isOn()) {
            boolean flag = this.pieceLayout.iconRight();
            float f = var1.animate("lyrics:ex", flag ? var2 - 24.0F : 12.0F, 0.34, 0.9);
            float f1 = var1.animate("lyrics:divider", flag ? var2 - 29.0F : 27.0F, 0.34, 0.9);
            float f2 = var5 ? var8 : 0.0F;
            float f3 = 2.5F + f2 * (float)Math.abs(Math.sin((double)var6 / 180.0)) * 7.0F;
            float f4 = 3.0F + f2 * (float)Math.abs(Math.cos((double)var6 / 150.0)) * 9.0F;
            float f5 = 2.5F + f2 * (float)Math.abs(Math.sin((double)var6 / 210.0)) * 8.0F;
            PieceStyle.rr(var1.penalizedPathLength, f, var3 + 4.0F - f3, 2.0F, f3, 1.0F, var4);
            PieceStyle.rr(var1.penalizedPathLength, f + 4.0F, var3 + 4.0F - f4, 2.0F, f4, 1.0F, var4);
            PieceStyle.rr(var1.penalizedPathLength, f + 8.0F, var3 + 4.0F - f5, 2.0F, f5, 1.0F, var4);
            PieceStyle.rr(var1.penalizedPathLength, f1, var3 - 6.0F, 1.0F, 12.0F, 0.5F, 704643071);
            this.pieceLayout.piece(var1, "icon", f - 3.0F, var3 - 8.0F, 19.0F, 16.0F);
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext var1) {
        return var1 != null && var1.preview || !this.priv_gae(MediaTracker.selection(MediaTracker.Mode_u.ANY)).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_co(LyricsModule.Kind kind, long start, long end, MediaTracker.Line line, String cue) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_eu {
        public final MediaTracker.Line line;
        public final String[] words;
        public final int count;
        public final float[] widths;
        public final float[] xs;
        public final float[] starts;
        public final float[] ends;
        public final boolean[] backing;
        public final int[] pages;
        public final float total;
        public final long vocalMs;
        public float pagedFor = -1.0F;

        public Inner_eu(MediaTracker.Line var1, HudContext var2) {
            this.line = var1;
            this.words = var1.words();
            this.count = this.words.length;
            this.widths = new float[this.count];
            this.xs = new float[this.count];
            this.starts = new float[this.count];
            this.ends = new float[this.count];
            this.backing = new boolean[this.count];
            this.pages = new int[this.count];
            this.vocalMs = Math.max(1L, MediaTracker.vocalEndMs(var1) - var1.startMs());
            MsdfFont msdffont = LyricsModule.priv_eaf(var2);
            float f = msdffont != null ? Math.max(5.0F, msdffont.getWidth(" ", 13.7025F) * 1.15F) : 5.0F;
            float f1 = 0.0F;
            int i = 0;

            for (int j = 0; j < this.count; j++) {
                String s = this.words[j];
                this.widths[j] = msdffont != null ? msdffont.getWidth(s, 13.7025F) : PieceStyle.measureText(var2, s, 14.5F, true);
                this.xs[j] = f1;
                f1 += this.widths[j] + f;
                int k = priv_sac(s, '(');
                this.backing[j] = i > 0 || k > 0;
                i = Math.max(0, i + k - priv_sac(s, ')'));
            }

            this.total = Math.max(0.0F, f1 - f);
            if (var1.hasWordTimings()) {
                for (int l = 0; l < this.count; l++) {
                    this.starts[l] = Math.clamp((float)(var1.wordStartMs()[l] - var1.startMs()) / (float)this.vocalMs, 0.0F, 1.0F);
                    this.ends[l] = Math.clamp((float)(var1.wordEndMs()[l] - var1.startMs()) / (float)this.vocalMs, this.starts[l], 1.0F);
                }
            } else {
                float f2 = 0.0F;

                for (int i1 = 0; i1 < this.count; i1++) {
                    f2 += this.priv_xac(i1) + (float)Math.max(1, MediaTracker.syllables(this.words[i1]));
                }

                float f3 = 0.0F;

                for (int j1 = 0; j1 < this.count; j1++) {
                    float f4 = f3 + this.priv_xac(j1);
                    this.starts[j1] = f4 / f2;
                    f3 = f4 + (float)Math.max(1, MediaTracker.syllables(this.words[j1]));
                    this.ends[j1] = f3 / f2;
                }
            }
        }

        public float progressAt(long var1) {
            return Math.clamp((float)(var1 - this.line.startMs()) / (float)this.vocalMs, 0.0F, 1.0F);
        }

        public int pageAt(long var1) {
            return this.count == 0 ? 0 : this.pages[this.wordAt(this.progressAt(var1))];
        }

        private static int priv_sac(String var0, char var1) {
            int i = 0;

            for (int j = 0; j < var0.length(); j++) {
                if (var0.charAt(j) == var1) {
                    i++;
                }
            }

            return i;
        }

        private float priv_xac(int var1) {
            if (var1 == 0) {
                return 0.0F;
            } else {
                String s = this.words[var1 - 1];
                if (!s.endsWith(",") && !s.endsWith(";") && !s.endsWith(":") && !s.endsWith("—")) {
                    return !s.endsWith(".") && !s.endsWith("!") && !s.endsWith("?") ? 0.0F : 1.2F;
                } else {
                    return 0.6F;
                }
            }
        }

        public float pageWidth(int var1) {
            float f = 0.0F;

            for (int i = var1; i < this.count && this.pages[i] == var1; i++) {
                f = this.xs[i] + this.widths[i] - this.xs[var1];
            }

            return f;
        }

        public double wordStart(int var1) {
            return (double)this.line.startMs() + (double)this.starts[var1] * (double)this.vocalMs;
        }

        public void paginate(float var1) {
            if (var1 != this.pagedFor) {
                this.pagedFor = var1;
                float f = this.total / Math.max(1.0F, (float)Math.ceil((double)(this.total / var1)));
                int i = 0;

                for (int j = 0; j < this.count; j++) {
                    float f1 = this.xs[j] - this.xs[i];
                    boolean flag = f1 + this.widths[j] > var1 || this.total > var1 && f1 + this.widths[j] * 0.5F > f;
                    if (j > i && flag) {
                        i = j;
                    }

                    this.pages[j] = i;
                }
            }
        }

        public int wordAt(float var1) {
            int i = 0;
            int j = 0;

            while (j < this.count && var1 >= this.starts[j]) {
                i = j++;
            }

            return i;
        }

        public long pageEnd(int var1, long var2) {
            int i = var1 + 1;

            while (i < this.count && this.pages[i] == var1) {
                i++;
            }

            return i < this.count ? Math.min(var2, (long)Math.ceil(this.wordStart(i))) : var2;
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_kd implements MsdfFont.Callback_cq {
        private static final float FLOAT_VALUE = 1.6F;
        private static final float FLOAT_VALUE_2 = 70.0F;
        private static final float FLOAT_VALUE_3 = 280.0F;
        private LyricsModule.Mode_en modeEn;
        private float floatValue;
        private float floatValue2;
        private int intValue;
        private int intValue2;
        private int intValue3;

        @Override
        public void apply(int var1, int var2, MsdfFont.Inner_db var3) {
            var3.x = 0.0F;
            var3.y = 0.0F;
            var3.scaleFactor = 1.0F;
            var3.angle = 0.0F;
            switch (this.modeEn) {
                case REVEAL:
                    float f2 = Math.clamp((this.floatValue * ((float)var2 + 1.6F) - (float)var1) / 1.6F, 0.0F, 1.0F);
                    var3.getColor = HudColors.lerp(this.intValue2, this.intValue3, LyricsModule.priv_iaf(f2));
                    break;
                case POP:
                    float f = LyricsModule.priv_iaf(this.floatValue2 / 70.0F);
                    float f1 = f * (float)Math.exp((double)(-Math.max(0.0F, this.floatValue2 - 70.0F) / 280.0F));
                    var3.scaleFactor = 1.0F + 0.07F * f1;
                    var3.y = -0.8F * f1;
                    var3.getColor = HudColors.lerp(this.intValue, this.intValue3, 0.35F + 0.65F * f1);
            }
        }

        public void configure(LyricsModule.Mode_en var1, float var2, float var3, int var4, int var5, int var6) {
            this.modeEn = var1;
            this.floatValue = var2;
            this.floatValue2 = var3;
            this.intValue = var4;
            this.intValue2 = var5;
            this.intValue3 = var6;
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum Kind {
        LINE,
        BREAK,
        OUTRO;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_en {
        REVEAL,
        POP;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_eo {
        THEME,
        CUSTOM,
        RAINBOW;
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_ev {
        THEME,
        WHITE;
    }
}
