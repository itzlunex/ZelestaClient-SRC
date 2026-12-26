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
    private static final float FLOAT_VALUE_51 = 230.0F;
    private static final float FLOAT_VALUE_52 = 340.0F;
    private static final float FLOAT_VALUE_53 = 24.0F;
    private static final float FLOAT_VALUE_54 = 14.5F;
    private static final float FLOAT_VALUE_55 = 13.7025F;
    private static final float FLOAT_VALUE_56 = 13.0F;
    private static final float FLOAT_VALUE_57 = 5.0F;
    private static final float FLOAT_VALUE_58 = 35.0F;
    private static final float FLOAT_VALUE_59 = 8.0F;
    private static final float FLOAT_VALUE_60 = 0.34F;
    private static final float FLOAT_VALUE_61 = 0.5F;
    private static final float FLOAT_VALUE_62 = 0.6F;
    private static final float FLOAT_VALUE_63 = 0.62F;
    private static final float FLOAT_VALUE_64 = 3.0F;
    private static final float FLOAT_VALUE_65 = 5.0F;
    private static final float FLOAT_VALUE_66 = 3.0F;
    private static final float FLOAT_VALUE_67 = 14.0F;
    private static final float FLOAT_VALUE_68 = 0.6F;
    private static final float FLOAT_VALUE_69 = 22.0F;
    private static final float FLOAT_VALUE_70 = 30.0F;
    private static final long LONG_VALUE_2 = 220L;
    private static final long LONG_VALUE_3 = 6000L;
    private static final long LONG_VALUE_4 = 1500L;
    private static final long LONG_VALUE_5 = 700L;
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
    private final PieceLayout pieceLayout7;
    private final LyricsModule.Inner_kd innerKd = new LyricsModule.Inner_kd();
    private final Map<MediaTracker.Line, LyricsModule.Inner_eu> map5 = new IdentityHashMap<>();
    private List<MediaTracker.Line> list4;
    private List<LyricsModule.Data_co> list5 = List.of();
    private LyricsModule.Data_co dataCo;
    private int intValue3;
    private LyricsModule.Data_co dataCo2;
    private int intValue4;
    private long longValue;
    private long longValue2 = 220L;
    private float floatValue10 = 35.0F;
    private float innerWidth2 = 187.0F;

    public LyricsModule() {
        super("lyrics", false, HudAnchor.TOP, 0.0F, 106.0F);
        this.pieceLayout7 = this.pieces().icon(PieceLayout.IconSide.LEFT).build();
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
    public void render(HudContext hud, float innerWidth, float contentHeight) {
        MediaTracker.Track track = MediaTracker.selection(MediaTracker.Mode_u.ANY);
        List list = this.segmentsFor(track);
        boolean flag = hud != null && hud.preview;
        if (!list.isEmpty() || flag) {
            int accentColor = this.accentColor();
            long now = System.currentTimeMillis();
            float halfContentHeight = contentHeight / 2.0F;
            drawBackground(hud, innerWidth, contentHeight);
            this.updateTextArea(hud, innerWidth);
            if (list.isEmpty()) {
                this.drawIndicator(hud, innerWidth, halfContentHeight, accentColor, true, now, 0.6F);
                PieceStyle.txt(hud.penalizedPathLength, hud, "Sample Lyrics Line", this.floatValue10, halfContentHeight, 14.5F, PieceStyle.txtColor(), false, 0);
            } else {
                long k = this.lyricPositionMs(track);
                boolean isPlaying = track.isPlaying();
                LyricsModule.Data_co data = (LyricsModule.Data_co)list.get(segmentIndexAt(list, k));
                LyricsModule.Inner_eu inner = data.kind() == LyricsModule.Kind.LINE
                    ? this.layoutFor(data.line(), hud)
                    : null;
                int l = inner != null ? inner.pageAt(k) : 0;
                if (data != this.dataCo || l != this.intValue3) {
                    this.dataCo2 = this.dataCo;
                    this.intValue4 = this.intValue3;
                    this.dataCo = data;
                    this.intValue3 = l;
                    long i1 = l == 0 ? data.start() : (long)Math.ceil(inner.wordStart(l));
                    long j1 = inner == null ? data.end() : inner.pageEnd(l, data.end());
                    this.longValue2 = Math.clamp((j1 - i1) / 2L, 1L, 220L);
                    this.longValue = now - Math.clamp(k - i1, 0L, this.longValue2);
                }

                this.drawIndicator(hud, innerWidth, halfContentHeight, accentColor, isPlaying, now, pulseAt(inner, k));
                float clamped = Math.clamp((float)(now - this.longValue) / (float)this.longValue2, 0.0F, 1.0F);
                float f1 = easeOutCubic(clamped);
                hud.clip(this.floatValue10, 0.0F, this.innerWidth2, contentHeight);
                if (clamped < 1.0F && this.dataCo2 != null) {
                    this.drawSegment(hud, track, this.dataCo2, this.intValue4, k, halfContentHeight - 5.0F * f1, 1.0F - f1, accentColor, isPlaying, now);
                }

                this.drawSegment(hud, track, data, l, k, halfContentHeight + 6.0F * (1.0F - f1), f1, accentColor, isPlaying, now);
                hud.unclip();
            }
        }
    }

    private static MsdfFont lyricFont(HudContext hud) {
        return hud.bold != null ? hud.bold : (hud.semibold != null ? hud.semibold : hud.medium);
    }

    @Override
    public Measure measure(HudContext hud) {
        MediaTracker.Track track = MediaTracker.selection(MediaTracker.Mode_u.ANY);
        List list = this.segmentsFor(track);
        if (list.isEmpty()) {
            return hud != null && hud.preview ? new Measure(230.0F, 24.0F) : new Measure(0.0F, 0.0F);
        } else {
            long i = this.lyricPositionMs(track);
            int j = segmentIndexAt(list, i);
            LyricsModule.Data_co data = (LyricsModule.Data_co)list.get(j);
            float f = this.segmentWidth(hud, track, data, i);
            if (data.kind() == LyricsModule.Kind.BREAK && data.end() - i <= 700L && j + 1 < list.size()) {
                f = Math.max(f, this.segmentWidth(hud, track, (LyricsModule.Data_co)list.get(j + 1), data.end()));
            } else if (data.kind() == LyricsModule.Kind.LINE) {
                long k = Math.min(data.end(), i + 220L);
                LyricsModule.Data_co data2 = k == data.end() ? (LyricsModule.Data_co)list.get(j + 1) : data;
                if (data2.kind() == LyricsModule.Kind.LINE) {
                    f = Math.max(f, this.segmentWidth(hud, track, data2, k));
                }
            }

            float f1 = this.totalSideWidth();
            return new Measure(Math.clamp(f + f1, f1 + 14.0F + 4.0F, 340.0F), 24.0F);
        }
    }

    private static float cueWidth(HudContext hud, String text) {
        return (text.isEmpty() ? 0.0F : PieceStyle.measureText(hud, text, 13.0F, false) + 3.0F) + 14.0F;
    }

    @Override
    public int dockIcon() {
        return 57634;
    }

    @Override
    public String dockText(HudContext hud) {
        MediaTracker.Track track = MediaTracker.selection(MediaTracker.Mode_u.ANY);
        List list = this.segmentsFor(track);
        if (!list.isEmpty()) {
            LyricsModule.Data_co data = (LyricsModule.Data_co)list.get(segmentIndexAt(list, this.lyricPositionMs(track)));

            return switch (data.kind()) {
                case LINE -> data.line().text().length() > 40
                ? data.line().text().substring(0, 37) + "..."
                : data.line().text();
                case BREAK -> this.cueText(data).isEmpty() ? "♪" : this.cueText(data) + "...";
                case OUTRO -> "♪";
            };
        } else {
            return hud != null && hud.preview ? "Sample Lyrics Line" : "♪";
        }
    }

    private static float smoothStep(float var0) {
        float clamped = Math.clamp(var0, 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private List<LyricsModule.Data_co> segmentsFor(MediaTracker.Track none) {
        List list = MediaTracker.lyrics(none);
        if (list != this.list4) {
            this.list4 = list;
            this.list5 = list == null ? List.of() : buildSegments(list);
            this.map5.clear();
            this.dataCo = null;
            this.dataCo2 = null;
        }

        return this.list5;
    }

    private static float easeOutCubic(float var0) {
        float inverseClamped = 1.0F - Math.clamp(var0, 0.0F, 1.0F);
        return 1.0F - inverseClamped * inverseClamped * inverseClamped;
    }

    private static List<LyricsModule.Data_co> buildSegments(List<MediaTracker.Line> list) {
        ArrayList<MediaTracker.Line> list2 = new ArrayList<>();
        ArrayList list3 = new ArrayList();

        for (MediaTracker.Line line : list) {
            if (isSungLine(line)) {
                list2.add(line);
            } else if (line != null && line.text() != null && !line.text().isBlank()) {
                list3.add(line);
            }
        }

        ArrayList list4 = new ArrayList();
        if (list2.isEmpty()) {
            return list4;
        } else {
            MediaTracker.Line line = null;
            long start = 0L;

            for (MediaTracker.Line line2 : list2) {
                long j = line == null ? 0L : line.startMs();
                MediaTracker.Line line3 = nextLineBetween(list3, j, line2.startMs(), line == null);
                long start2 = line == null
                    ? 0L
                    : (line3 != null ? line3.startMs() : MediaTracker.displayEndMs(line));
                start2 = Math.clamp(start2, j, line2.startMs());
                long l = line == null ? 1L : (line3 != null ? 1500L : 6000L);
                boolean flag = line2.startMs() - start2 >= l;
                if (line != null) {
                    addIfNotEmpty(list4, new LyricsModule.Data_co(LyricsModule.Kind.LINE, start, flag ? start2 : line2.startMs(), line, null));
                }

                if (flag) {
                    addIfNotEmpty(
                        list4,
                        new LyricsModule.Data_co(
                            LyricsModule.Kind.BREAK, start2, line2.startMs(), null, line3 != null ? line3.text() : "music"
                        )
                    );
                }

                start = line2.startMs();
                line = line2;
            }

            long start2 = Math.max(start + 1L, MediaTracker.displayEndMs(line));
            list4.add(new LyricsModule.Data_co(LyricsModule.Kind.LINE, start, start2, line, null));
            list4.add(new LyricsModule.Data_co(LyricsModule.Kind.OUTRO, start2, Long.MAX_VALUE, null, null));
            return list4;
        }
    }

    private int accentColor() {
        return switch ((LyricsModule.Mode_eo)this.colorMode.get()) {
            case THEME -> PieceStyle.A();
            case CUSTOM -> this.customColor.getColor();
            case RAINBOW -> {
                float f = (float)(System.currentTimeMillis() % 20000L) / 20000.0F * 4.0F * this.rainbowSpeed.floatValue() % 1.0F;
                yield Color.HSBtoRGB(f, 0.75F, 1.0F);
            }
        };
    }

    private float totalSideWidth() {
        return this.indicatorWidth(true) + this.indicatorWidth(false);
    }

    private static void drawBackground(HudContext hud, float width, float height) {
        boolean isGlass = PieceStyle.isGlass();
        if (isGlass) {
            PieceStyle.drawHudGlass(hud, 0.0F, 0.0F, width, height, 8.0F);
        }

        PieceStyle.rr(hud.penalizedPathLength, 0.0F, 0.0F, width, height, 8.0F, PieceStyle.tileFill());
    }

    private void drawBreakSegment(HudContext hud, LyricsModule.Data_co data, long var3, float centerY, float var6, int to, boolean isPlaying, long now) {
        float f = hud.getAlpha * var6;
        int txtColor = PieceStyle.txtColor();
        float clamped = Math.clamp((float)(var3 - data.start()) / (float)Math.max(1L, data.end() - data.start()), 0.0F, 1.0F);
        String text = this.cueText(data);
        float x = this.floatValue10;
        if (!text.isEmpty()) {
            float f3 = isPlaying ? 0.85F + 0.15F * (float)Math.sin((double)now / 1000.0 * Math.PI * 2.0 / 2.4) : 0.85F;
            PieceStyle.txt(hud.penalizedPathLength, hud, text, x, centerY, 13.0F, HudColors.fade(txtColor, f * 0.62F * f3), false, 0);
            x += PieceStyle.measureText(hud, text, 13.0F, false) + 3.0F;
        }

        for (int j = 0; j < 3; j++) {
            float progress = smoothStep(clamped * 3.0F - (float)j);
            float width = 3.0F + 0.6F * progress;
            float x2 = x + (float)j * 5.0F + (3.0F - width) * 0.5F;
            PieceStyle.rr(hud.penalizedPathLength, x2, centerY - width * 0.5F, width, width, width * 0.5F, HudColors.lerp(txtColor, to, progress), f * (0.3F + 0.7F * progress));
        }
    }

    private void drawSegment(
        HudContext hud, MediaTracker.Track none, LyricsModule.Data_co data, int var4, long var5, float centerY, float var8, int accentColor, boolean isPlaying, long now
    ) {
        if (!(var8 <= 0.01F)) {
            switch (data.kind()) {
                case LINE:
                    this.drawLyricLine(hud, this.layoutFor(data.line(), hud), var4, var5, centerY, var8, accentColor);
                    break;
                case BREAK:
                    this.drawBreakSegment(hud, data, var5, centerY, var8, accentColor, isPlaying, now);
                    break;
                case OUTRO:
                    this.drawOutro(hud, trackLabel(none), centerY, var8, now);
            }
        }
    }

    private static float pulseAt(LyricsModule.Inner_eu inner, long var1) {
        if (inner == null) {
            return 0.3F;
        } else {
            float f = inner.progressAt(var1);
            if (f >= 1.0F) {
                return 0.45F;
            } else {
                double d0 = Math.max(0.0, (double)var1 - inner.wordStart(inner.wordAt(f)));
                return 0.45F + 0.55F * (float)Math.exp(-d0 / 240.0);
            }
        }
    }

    private float indicatorWidth(boolean iconRight) {
        return iconRight && this.indicator.isOn() ? 35.0F : 8.0F;
    }

    private String cueText(LyricsModule.Data_co data) {
        return this.cues.isOn() && data.cue() != null ? data.cue() : "";
    }

    private void updateTextArea(HudContext hud, float innerWidth) {
        boolean iconRight = this.pieceLayout7.iconRight();
        this.floatValue10 = hud.animate("lyrics:lead", this.indicatorWidth(!iconRight), 0.34, 0.9);
        this.innerWidth2 = Math.max(10.0F, innerWidth - this.floatValue10 - hud.animate("lyrics:trail", this.indicatorWidth(iconRight), 0.34, 0.9));
    }

    private long lyricPositionMs(MediaTracker.Track none) {
        return Math.max(0L, MediaTracker.getSessionPositionMs(none)) + (long)this.syncOffset.floatValue();
    }

    private LyricsModule.Inner_eu layoutFor(MediaTracker.Line line, HudContext hud) {
        LyricsModule.Inner_eu ifAbsent = this.map5.computeIfAbsent(line, line2 -> new LyricsModule.Inner_eu(line2, hud));
        ifAbsent.paginate(340.0F - this.totalSideWidth());
        return ifAbsent;
    }

    private static String trackLabel(MediaTracker.Track track) {
        String s = track.message() != null ? track.message() : "";
        String s1 = track.artist() != null ? track.artist().trim() : "";
        return s1.isEmpty() ? s : s + "  ·  " + s1;
    }

    private float segmentWidth(HudContext hud, MediaTracker.Track none, LyricsModule.Data_co data, long var4) {
        return switch (data.kind()) {
            case LINE -> {
                LyricsModule.Inner_eu inner = this.layoutFor(data.line(), hud);
                yield inner.pageWidth(inner.pageAt(var4));
            }
            case BREAK -> cueWidth(hud, this.cueText(data));
            case OUTRO -> PieceStyle.measureText(hud, trackLabel(none), 13.0F, false) + 4.0F;
        };
    }

    private static void addIfNotEmpty(List<LyricsModule.Data_co> list, LyricsModule.Data_co data) {
        if (data.end() > data.start()) {
            list.add(data);
        }
    }

    private static MediaTracker.Line nextLineBetween(List<MediaTracker.Line> list, long var1, long var3, boolean var5) {
        for (MediaTracker.Line line : list) {
            if ((line.startMs() > var1 || var5) && line.startMs() < var3) {
                return line;
            }
        }

        return null;
    }

    private static int segmentIndexAt(List<LyricsModule.Data_co> list, long var1) {
        for (int i = 0; i < list.size(); i++) {
            if (var1 < list.get(i).end()) {
                return i;
            }
        }

        return list.size() - 1;
    }

    private void drawOutro(HudContext hud, String text, float centerY, float var4, long now) {
        if (!text.isEmpty()) {
            int color = HudColors.fade(PieceStyle.txtColor(), hud.getAlpha * var4 * 0.6F);
            float f = PieceStyle.measureText(hud, text, 13.0F, false);
            if (f <= this.innerWidth2) {
                PieceStyle.txt(hud.penalizedPathLength, hud, text, this.floatValue10, centerY, 13.0F, color, false, 0);
            } else {
                float f1 = f + 30.0F;
                float f2 = (float)now / 1000.0F * 22.0F % f1;
                PieceStyle.txt(hud.penalizedPathLength, hud, text, this.floatValue10 - f2, centerY, 13.0F, color, false, 0);
                PieceStyle.txt(hud.penalizedPathLength, hud, text, this.floatValue10 - f2 + f1, centerY, 13.0F, color, false, 0);
            }
        }
    }

    private void drawLyricLine(HudContext hud, LyricsModule.Inner_eu inner, int var3, long var4, float centerY, float var7, int accentColor) {
        if (var3 < inner.count) {
            LyricsModule.Mode_en animation = this.animation.get();
            int accentColor2 = animation == LyricsModule.Mode_en.REVEAL && this.revealFill.get() == LyricsModule.Mode_ev.WHITE ? -1 : accentColor;
            float f = var4 < inner.line2.startMs() ? -1.0F : inner.progressAt(var4);
            MsdfFont msdfFont = lyricFont(hud);
            float f1 = msdfFont != null ? msdfFont.centeredBaseline(centerY, 13.7025F) : centerY;
            int txtColor = PieceStyle.txtColor();

            for (int k = var3; k < inner.count && inner.pages[k] == var3; k++) {
                String word = inner.words[k];
                float x = this.floatValue10 + inner.xs[k] - inner.xs[var3];
                float alpha = hud.getAlpha * var7 * (inner.backing[k] ? 0.6F : 1.0F);
                int from = HudColors.fade(txtColor, alpha);
                int to = HudColors.fade(accentColor2, alpha);
                int from2 = HudColors.fade(from, animation == LyricsModule.Mode_en.REVEAL ? 0.34F : 0.5F);
                boolean flag = f >= inner.ends[k];
                boolean flag1 = !flag && f >= inner.starts[k];
                int textColor = flag ? (animation == LyricsModule.Mode_en.REVEAL ? to : from) : from2;
                if (flag1) {
                    float f4 = f - inner.starts[k];
                    float clamped = Math.clamp(f4 / Math.max(1.0E-4F, inner.ends[k] - inner.starts[k]), 0.0F, 1.0F);
                    if (msdfFont != null) {
                        this.innerKd.configure(animation, clamped, f4 * (float)inner.vocalMs, from, from2, to);
                        msdfFont.drawAnimated(hud.penalizedPathLength, word, x, f1 - msdfFont.getAscent(13.7025F), 13.7025F, 0.0F, from, this.innerKd);
                        continue;
                    }

                    textColor = animation == LyricsModule.Mode_en.REVEAL ? HudColors.lerp(from2, to, clamped) : from;
                }

                if (msdfFont != null) {
                    msdfFont.drawAtBaseline(hud.penalizedPathLength, word, x, f1, 13.7025F, textColor);
                } else {
                    PieceStyle.txt(hud.penalizedPathLength, hud, word, x, centerY, 14.5F, textColor, true, 0);
                }
            }
        }
    }

    private static boolean isSungLine(MediaTracker.Line line) {
        return line != null && !line.isInstrumental() && line.text() != null && !line.text().isBlank() && line.words() != null && line.words().length > 0;
    }

    private void drawIndicator(HudContext hud, float innerWidth, float halfContentHeight, int color, boolean isPlaying, long now, float var8) {
        if (this.indicator.isOn()) {
            boolean iconRight = this.pieceLayout7.iconRight();
            float x = hud.animate("lyrics:ex", iconRight ? innerWidth - 24.0F : 12.0F, 0.34, 0.9);
            float x2 = hud.animate("lyrics:divider", iconRight ? innerWidth - 29.0F : 27.0F, 0.34, 0.9);
            float f2 = isPlaying ? var8 : 0.0F;
            float height = 2.5F + f2 * (float)Math.abs(Math.sin((double)now / 180.0)) * 7.0F;
            float height2 = 3.0F + f2 * (float)Math.abs(Math.cos((double)now / 150.0)) * 9.0F;
            float height3 = 2.5F + f2 * (float)Math.abs(Math.sin((double)now / 210.0)) * 8.0F;
            PieceStyle.rr(hud.penalizedPathLength, x, halfContentHeight + 4.0F - height, 2.0F, height, 1.0F, color);
            PieceStyle.rr(hud.penalizedPathLength, x + 4.0F, halfContentHeight + 4.0F - height2, 2.0F, height2, 1.0F, color);
            PieceStyle.rr(hud.penalizedPathLength, x + 8.0F, halfContentHeight + 4.0F - height3, 2.0F, height3, 1.0F, color);
            PieceStyle.rr(hud.penalizedPathLength, x2, halfContentHeight - 6.0F, 1.0F, 12.0F, 0.5F, 704643071);
            this.pieceLayout7.piece(hud, "icon", x - 3.0F, halfContentHeight - 8.0F, 19.0F, 16.0F);
        }
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    @Override
    public boolean hasEnoughInfo(HudContext context) {
        return context != null && context.preview || !this.segmentsFor(MediaTracker.selection(MediaTracker.Mode_u.ANY)).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    private static record Data_co(LyricsModule.Kind kind, long start, long end, MediaTracker.Line line, String cue) {
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_eu {
        public final MediaTracker.Line line2;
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

        public Inner_eu(MediaTracker.Line line, HudContext hud) {
            this.line2 = line;
            this.words = line.words();
            this.count = this.words.length;
            this.widths = new float[this.count];
            this.xs = new float[this.count];
            this.starts = new float[this.count];
            this.ends = new float[this.count];
            this.backing = new boolean[this.count];
            this.pages = new int[this.count];
            this.vocalMs = Math.max(1L, MediaTracker.vocalEndMs(line) - line.startMs());
            MsdfFont msdfFont = LyricsModule.lyricFont(hud);
            float f = msdfFont != null ? Math.max(5.0F, msdfFont.getWidth(" ", 13.7025F) * 1.15F) : 5.0F;
            float f1 = 0.0F;
            int i = 0;

            for (int j = 0; j < this.count; j++) {
                String word = this.words[j];
                this.widths[j] = msdfFont != null ? msdfFont.getWidth(word, 13.7025F) : PieceStyle.measureText(hud, word, 14.5F, true);
                this.xs[j] = f1;
                f1 += this.widths[j] + f;
                int k = countChar(word, '(');
                this.backing[j] = i > 0 || k > 0;
                i = Math.max(0, i + k - countChar(word, ')'));
            }

            this.total = Math.max(0.0F, f1 - f);
            if (line.hasWordTimings()) {
                for (int l = 0; l < this.count; l++) {
                    this.starts[l] = Math.clamp((float)(line.wordStartMs()[l] - line.startMs()) / (float)this.vocalMs, 0.0F, 1.0F);
                    this.ends[l] = Math.clamp((float)(line.wordEndMs()[l] - line.startMs()) / (float)this.vocalMs, this.starts[l], 1.0F);
                }
            } else {
                float f2 = 0.0F;

                for (int i1 = 0; i1 < this.count; i1++) {
                    f2 += this.pauseAfterWord(i1) + (float)Math.max(1, MediaTracker.syllables(this.words[i1]));
                }

                float f3 = 0.0F;

                for (int j1 = 0; j1 < this.count; j1++) {
                    float f4 = f3 + this.pauseAfterWord(j1);
                    this.starts[j1] = f4 / f2;
                    f3 = f4 + (float)Math.max(1, MediaTracker.syllables(this.words[j1]));
                    this.ends[j1] = f3 / f2;
                }
            }
        }

        public float progressAt(long var1) {
            return Math.clamp((float)(var1 - this.line2.startMs()) / (float)this.vocalMs, 0.0F, 1.0F);
        }

        public int pageAt(long var1) {
            return this.count == 0 ? 0 : this.pages[this.wordAt(this.progressAt(var1))];
        }

        private static int countChar(String word, char var1) {
            int i = 0;

            for (int j = 0; j < word.length(); j++) {
                if (word.charAt(j) == var1) {
                    i++;
                }
            }

            return i;
        }

        private float pauseAfterWord(int var1) {
            if (var1 == 0) {
                return 0.0F;
            } else {
                String word = this.words[var1 - 1];
                if (!word.endsWith(",") && !word.endsWith(";") && !word.endsWith(":") && !word.endsWith("—")) {
                    return !word.endsWith(".") && !word.endsWith("!") && !word.endsWith("?") ? 0.0F : 1.2F;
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
            return (double)this.line2.startMs() + (double)this.starts[var1] * (double)this.vocalMs;
        }

        public void paginate(float pagedFor) {
            if (pagedFor != this.pagedFor) {
                this.pagedFor = pagedFor;
                float f = this.total / Math.max(1.0F, (float)Math.ceil((double)(this.total / pagedFor)));
                int i = 0;

                for (int j = 0; j < this.count; j++) {
                    float f1 = this.xs[j] - this.xs[i];
                    boolean flag = f1 + this.widths[j] > pagedFor || this.total > pagedFor && f1 + this.widths[j] * 0.5F > f;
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
        private LyricsModule.Mode_en animation2;
        private float floatValue;
        private float floatValue2;
        private int from;
        private int from2;
        private int to;

        @Override
        public void apply(int var1, int var2, MsdfFont.Inner_db inner) {
            inner.x = 0.0F;
            inner.y = 0.0F;
            inner.scaleFactor = 1.0F;
            inner.angle = 0.0F;
            switch (this.animation2) {
                case REVEAL:
                    float clamped = Math.clamp((this.floatValue * ((float)var2 + 1.6F) - (float)var1) / 1.6F, 0.0F, 1.0F);
                    inner.getColor = HudColors.lerp(this.from2, this.to, LyricsModule.smoothStep(clamped));
                    break;
                case POP:
                    float f = LyricsModule.smoothStep(this.floatValue2 / 70.0F);
                    float f1 = f * (float)Math.exp((double)(-Math.max(0.0F, this.floatValue2 - 70.0F) / 280.0F));
                    inner.scaleFactor = 1.0F + 0.07F * f1;
                    inner.y = -0.8F * f1;
                    inner.getColor = HudColors.lerp(this.from, this.to, 0.35F + 0.65F * f1);
            }
        }

        public void configure(LyricsModule.Mode_en animation, float var2, float var3, int from, int from2, int to) {
            this.animation2 = animation;
            this.floatValue = var2;
            this.floatValue2 = var3;
            this.from = from;
            this.from2 = from2;
            this.to = to;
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
