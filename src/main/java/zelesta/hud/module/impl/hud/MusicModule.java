package zelesta.hud.module.impl.hud;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;
import zelesta.hud.hud.PieceLayout;
import zelesta.hud.hud.PieceStyle;
import zelesta.hud.media.MediaTracker;
import zelesta.hud.module.HudModules;
import zelesta.hud.render.Corners;
import zelesta.hud.render.gpu.TextureQuads;

@Environment(EnvType.CLIENT)
public final class MusicModule extends HudElement {
    private static final float FLOAT_VALUE = 6.0F;
    private static final int INT_VALUE = 0;
    private static final int INT_VALUE_2 = 1;
    private static final int INT_VALUE_3 = 2;
    private static final float[] FLOAT_VALUES = new float[]{30.0F, 24.0F, 16.0F};
    private static final float FLOAT_VALUE_2 = FLOAT_VALUES[0] + FLOAT_VALUES[1] + FLOAT_VALUES[2];
    private static final float FLOAT_VALUE_3 = FLOAT_VALUE_2;
    private static final float FLOAT_VALUE_4 = 120.0F;
    private static final float FLOAT_VALUE_5 = 6.0F + FLOAT_VALUE_3 + 6.0F + 120.0F + 6.0F;
    private static final float FLOAT_VALUE_6 = 6.0F + FLOAT_VALUE_2 + 6.0F;
    private static final float FLOAT_VALUE_7 = 24.0F;
    private static final float FLOAT_VALUE_8 = 11.0F;
    private static final float FLOAT_VALUE_9 = 8.5F;
    private String text = "";
    private long longValue = 0L;
    private long longValue2 = System.currentTimeMillis();
    private float floatValue = 6.0F + FLOAT_VALUE_3 + 6.0F + 60.0F;
    private float floatValue2 = 6.0F + FLOAT_VALUES[0] + FLOAT_VALUES[1] / 2.0F;
    private final PieceLayout pieceLayout = this.pieces().icon(PieceLayout.IconSide.LEFT).reorder().build();
    private static long longValue3 = 0L;

    public MediaTracker.Track track() {
        return MediaTracker.selection(MediaTracker.Mode_u.ANY);
    }

    public MusicModule() {
        super("music", false, HudAnchor.TOP, 0.0F, 54.0F);
    }

    @Override
    public int icon() {
        return 57634;
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        MediaTracker.Track mediatracker$track = MediaTracker.selection(MediaTracker.Mode_u.ANY);
        boolean flag = mediatracker$track != null
            && mediatracker$track.present()
            && !mediatracker$track.message().isEmpty()
            && !mediatracker$track.message().equalsIgnoreCase("None")
            && !mediatracker$track.message().equalsIgnoreCase("Spotify");
        String s = flag ? mediatracker$track.message() : "None";
        String s1 = flag && mediatracker$track.artist() != null ? mediatracker$track.artist() : "";
        boolean flag1 = flag && mediatracker$track.isPlaying();
        long i = System.currentTimeMillis();
        long j = Math.clamp(i - this.longValue2, 0L, 500L);
        this.longValue2 = i;
        if (!flag) {
            this.longValue = 0L;
            this.text = "";
        } else {
            String s2 = (s1 + ":::" + s).toLowerCase(Locale.ROOT);
            if (!s2.equals(this.text)) {
                this.text = s2;
                this.longValue = 0L;
            } else {
                long k = MediaTracker.getSessionPositionMs();
                if (k >= 0L) {
                    this.longValue = k;
                } else if (flag1) {
                    this.longValue += j;
                }
            }
        }

        int i1 = flag ? MediaTracker.durationSec(mediatracker$track) : 0;
        long j1 = (long)i1 * 1000L;
        if (this.longValue >= j1 && j1 > 0L) {
            this.longValue %= j1;
        }

        PieceStyle.drawHudGlass(var1, 0.0F, 0.0F, var2, var3, 11.0F);
        PieceStyle.rr(var1.penalizedPathLength, 0.0F, 0.0F, var2, var3, 11.0F, PieceStyle.tileFill());
        boolean flag2 = this.pieceLayout.iconRight();
        float f = flag2 ? 132.0F : 6.0F;
        float f1 = flag2 ? 6.0F : 6.0F + FLOAT_VALUE_3 + 6.0F;
        float f2 = var1.animate("music:cover", f, 0.34, 0.9);
        float f3 = var1.animate("music:content", f1, 0.34, 0.9);
        this.priv_qag(var1, flag ? MediaTracker.albumCover(mediatracker$track) : null, f2);
        this.pieceLayout.piece(var1, "icon", f, 6.0F, FLOAT_VALUE_3, FLOAT_VALUE_3);
        this.pieceLayout.items(FLOAT_VALUES.length);
        float f4 = 6.0F;

        for (int l : this.pieceLayout.order(FLOAT_VALUES.length)) {
            float f5 = var1.animate("music:row" + l, f4, 0.34, 0.9);
            switch (l) {
                case 0:
                    this.priv_rag(var1, s, s1, f3, f5, i);
                    break;
                case 1:
                    this.priv_sag(var1, flag1, f3, f5);
                    break;
                default:
                    this.priv_xag(var1, j1, f3, f5);
            }

            this.pieceLayout.piece(var1, "item" + l, f1, f4, 120.0F, FLOAT_VALUES[l]);
            f4 += FLOAT_VALUES[l];
        }
    }

    @Override
    public Measure measure(HudContext var1) {
        return new Measure(FLOAT_VALUE_5, FLOAT_VALUE_6);
    }

    private void priv_rag(HudContext var1, String var2, String var3, float var4, float var5, long var6) {
        float f = PieceStyle.measureText(var1, var2, 14.5F, true);
        var1.clip(var4, var5, 120.0F, FLOAT_VALUES[0]);
        PieceStyle.txt(var1.penalizedPathLength, var1, var2, var4 - priv_zag(f, 120.0F, var6), var5 + 10.0F, 14.5F, PieceStyle.txtColor(), true, 0);
        if (!var3.isEmpty()) {
            PieceStyle.txt(var1.penalizedPathLength, var1, var3, var4, var5 + 23.0F, 12.0F, PieceStyle.offColor(), false, 0);
        }

        var1.unclip();
    }

    private void priv_xag(HudContext var1, long var2, float var4, float var5) {
        float f = var5 + FLOAT_VALUES[2] / 2.0F;
        float f1 = PieceStyle.txt(var1.penalizedPathLength, var1, priv_eag(this.longValue), var4, f, 11.0F, PieceStyle.offColor(), false, 0);
        float f2 = PieceStyle.txt(var1.penalizedPathLength, var1, priv_eag(var2), var4 + 120.0F, f, 11.0F, PieceStyle.offColor(), false, 1);
        float f3 = var4 + f1 + 6.0F;
        float f4 = 120.0F - f1 - f2 - 12.0F;
        float f5 = var2 > 0L ? Math.clamp((float)this.longValue / (float)var2, 0.0F, 1.0F) : 0.0F;
        PieceStyle.rr(var1.penalizedPathLength, f3, f - 1.75F, f4, 3.5F, 1.75F, PieceStyle.trackFill());
        if (f5 > 0.01F) {
            PieceStyle.rr(var1.penalizedPathLength, f3, f - 1.75F, f4 * f5, 3.5F, 1.75F, PieceStyle.A());
        }
    }

    private void priv_qag(HudContext var1, Identifier var2, float var3) {
        AbstractTexture abstracttexture = var2 != null ? MinecraftClient.getInstance().getTextureManager().getTexture(var2) : null;
        if (abstracttexture != null) {
            TextureQuads.renderPreparedDraws(
                var1.penalizedPathLength, abstracttexture, 0.0F, 0.0F, 1.0F, 1.0F, var3, 6.0F, FLOAT_VALUE_3, FLOAT_VALUE_3, Corners.round(8.5F), var1.getAlpha
            );
        } else {
            PieceStyle.rr(var1.penalizedPathLength, var3, 6.0F, FLOAT_VALUE_3, FLOAT_VALUE_3, 8.5F, PieceStyle.chipFill());
            var1.icon(57634, var3 + FLOAT_VALUE_3 / 2.0F, 6.0F + FLOAT_VALUE_3 / 2.0F, 22.0F, PieceStyle.offColor());
        }
    }

    private static float priv_zag(float var0, float var1, long var2) {
        if (var0 <= var1) {
            return 0.0F;
        } else {
            float f = var0 - var1 + 14.0F;
            float f1 = (float)(var2 % 7000L) / 7000.0F;
            if (f1 < 0.25F) {
                return 0.0F;
            } else if (f1 < 0.65F) {
                return (f1 - 0.25F) / 0.4F * f;
            } else {
                return f1 < 0.85F ? f : f * (1.0F - (f1 - 0.85F) / 0.15F);
            }
        }
    }

    private static String priv_eag(long var0) {
        long i = var0 / 1000L;
        return String.format(Locale.ROOT, "%d:%02d", i / 60L, i % 60L);
    }

    private void priv_sag(HudContext var1, boolean var2, float var3, float var4) {
        int i = PieceStyle.A();
        float f = var3 + 60.0F;
        float f1 = var4 + FLOAT_VALUES[1] / 2.0F;
        this.floatValue = f;
        this.floatValue2 = f1;
        var1.icon(57454, f - 24.0F, f1, 13.0F, PieceStyle.offColor());
        PieceStyle.rr(var1.penalizedPathLength, f - 11.0F, f1 - 11.0F, 22.0F, 22.0F, 7.0F, i & 16777215 | 1073741824);
        var1.icon(var2 ? '\ue12e' : '\ue13c', f, f1, 11.5F, i);
        var1.icon(57455, f + 24.0F, f1, 13.0F, PieceStyle.offColor());
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    public static boolean handleClick(double var0, double var2, int var4) {
        if (var4 != 0) {
            return false;
        } else {
            MusicModule musicmodule = (MusicModule)HudModules.byId("music");
            if (musicmodule != null && musicmodule.isEnabled()) {
                float[] afloat = musicmodule.bounds();
                if (afloat != null && !(afloat[2] <= 0.0F)) {
                    float f = (float)var0;
                    float f1 = (float)var2;
                    if (!(f < afloat[0]) && !(f > afloat[0] + afloat[2]) && !(f1 < afloat[1]) && !(f1 > afloat[1] + afloat[3])) {
                        float f2 = musicmodule.scaleFactor();
                        if (f2 <= 0.01F) {
                            f2 = 1.0F;
                        }

                        float f3 = (f - afloat[0]) / f2 - musicmodule.floatValue;
                        float f4 = (f1 - afloat[1]) / f2;
                        if (Math.abs(f4 - musicmodule.floatValue2) > 12.0F) {
                            return false;
                        } else if (f3 >= -34.0F && f3 < -12.0F) {
                            long i = System.currentTimeMillis();
                            if (i - longValue3 < 450L) {
                                MediaTracker.getPrevious();
                                MediaTracker.getPrevious();
                                longValue3 = 0L;
                            } else {
                                longValue3 = i;
                                MediaTracker.getPrevious();
                            }

                            return true;
                        } else if (f3 >= -12.0F && f3 <= 12.0F) {
                            MediaTracker.playPause();
                            return true;
                        } else if (f3 > 12.0F && f3 <= 34.0F) {
                            MediaTracker.next();
                            return true;
                        } else {
                            return false;
                        }
                    } else {
                        return false;
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }
}
