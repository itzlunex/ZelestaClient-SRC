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
    private static final float FLOAT_VALUE_71 = 6.0F;
    private static final int INT_VALUE_5 = 0;
    private static final int INT_VALUE_6 = 1;
    private static final int INT_VALUE_7 = 2;
    private static final float[] FLOAT_VALUES = new float[]{30.0F, 24.0F, 16.0F};
    private static final float WIDTH = FLOAT_VALUES[0] + FLOAT_VALUES[1] + FLOAT_VALUES[2];
    private static final float WIDTH_2 = WIDTH;
    private static final float FLOAT_VALUE_72 = 120.0F;
    private static final float GET_WIDTH = 6.0F + WIDTH_2 + 6.0F + 120.0F + 6.0F;
    private static final float GET_HEIGHT = 6.0F + WIDTH + 6.0F;
    private static final float FLOAT_VALUE_73 = 24.0F;
    private static final float FLOAT_VALUE_74 = 11.0F;
    private static final float FLOAT_VALUE_75 = 8.5F;
    private String text = "";
    private long sessionPositionMs = 0L;
    private long lastTime9 = System.currentTimeMillis();
    private float floatValue11 = 6.0F + WIDTH_2 + 6.0F + 60.0F;
    private float floatValue12 = 6.0F + FLOAT_VALUES[0] + FLOAT_VALUES[1] / 2.0F;
    private final PieceLayout pieceLayout8 = this.pieces().icon(PieceLayout.IconSide.LEFT).reorder().build();
    private static long lastTime10 = 0L;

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
    public void render(HudContext hud, float innerWidth, float contentHeight) {
        MediaTracker.Track track = MediaTracker.selection(MediaTracker.Mode_u.ANY);
        boolean flag = track != null
            && track.present()
            && !track.message().isEmpty()
            && !track.message().equalsIgnoreCase("None")
            && !track.message().equalsIgnoreCase("Spotify");
        String text = flag ? track.message() : "None";
        String text2 = flag && track.artist() != null ? track.artist() : "";
        boolean flag1 = flag && track.isPlaying();
        long now = System.currentTimeMillis();
        long elapsed = Math.clamp(now - this.lastTime9, 0L, 500L);
        this.lastTime9 = now;
        if (!flag) {
            this.sessionPositionMs = 0L;
            this.text = "";
        } else {
            String text3 = (text2 + ":::" + text).toLowerCase(Locale.ROOT);
            if (!text3.equals(this.text)) {
                this.text = text3;
                this.sessionPositionMs = 0L;
            } else {
                long sessionPositionMs = MediaTracker.getSessionPositionMs();
                if (sessionPositionMs >= 0L) {
                    this.sessionPositionMs = sessionPositionMs;
                } else if (flag1) {
                    this.sessionPositionMs += elapsed;
                }
            }
        }

        int i1 = flag ? MediaTracker.durationSec(track) : 0;
        long sessionPositionMs = (long)i1 * 1000L;
        if (this.sessionPositionMs >= sessionPositionMs && sessionPositionMs > 0L) {
            this.sessionPositionMs %= sessionPositionMs;
        }

        PieceStyle.drawHudGlass(hud, 0.0F, 0.0F, innerWidth, contentHeight, 11.0F);
        PieceStyle.rr(hud.penalizedPathLength, 0.0F, 0.0F, innerWidth, contentHeight, 11.0F, PieceStyle.tileFill());
        boolean iconRight = this.pieceLayout8.iconRight();
        float x = iconRight ? 132.0F : 6.0F;
        float x2 = iconRight ? 6.0F : 6.0F + WIDTH_2 + 6.0F;
        float x3 = hud.animate("music:cover", x, 0.34, 0.9);
        float x4 = hud.animate("music:content", x2, 0.34, 0.9);
        this.drawCover(hud, flag ? MediaTracker.albumCover(track) : null, x3);
        this.pieceLayout8.piece(hud, "icon", x, 6.0F, WIDTH_2, WIDTH_2);
        this.pieceLayout8.items(FLOAT_VALUES.length);
        float y = 6.0F;

        for (int l : this.pieceLayout8.order(FLOAT_VALUES.length)) {
            float f5 = hud.animate("music:row" + l, y, 0.34, 0.9);
            switch (l) {
                case 0:
                    this.drawTitle(hud, text, text2, x4, f5, now);
                    break;
                case 1:
                    this.drawPlaybackControls(hud, flag1, x4, f5);
                    break;
                default:
                    this.drawProgress(hud, sessionPositionMs, x4, f5);
            }

            this.pieceLayout8.piece(hud, "item" + l, x2, y, 120.0F, FLOAT_VALUES[l]);
            y += FLOAT_VALUES[l];
        }
    }

    @Override
    public Measure measure(HudContext context) {
        return new Measure(GET_WIDTH, GET_HEIGHT);
    }

    private void drawTitle(HudContext hud, String text, String text2, float x, float var5, long now) {
        float f = PieceStyle.measureText(hud, text, 14.5F, true);
        hud.clip(x, var5, 120.0F, FLOAT_VALUES[0]);
        PieceStyle.txt(hud.penalizedPathLength, hud, text, x - marqueeOffset(f, 120.0F, now), var5 + 10.0F, 14.5F, PieceStyle.txtColor(), true, 0);
        if (!text2.isEmpty()) {
            PieceStyle.txt(hud.penalizedPathLength, hud, text2, x, var5 + 23.0F, 12.0F, PieceStyle.offColor(), false, 0);
        }

        hud.unclip();
    }

    private void drawProgress(HudContext hud, long sessionPositionMs, float x, float var5) {
        float centerY = var5 + FLOAT_VALUES[2] / 2.0F;
        float f1 = PieceStyle.txt(hud.penalizedPathLength, hud, formatTime(this.sessionPositionMs), x, centerY, 11.0F, PieceStyle.offColor(), false, 0);
        float f2 = PieceStyle.txt(hud.penalizedPathLength, hud, formatTime(sessionPositionMs), x + 120.0F, centerY, 11.0F, PieceStyle.offColor(), false, 1);
        float x2 = x + f1 + 6.0F;
        float width = 120.0F - f1 - f2 - 12.0F;
        float clamped = sessionPositionMs > 0L ? Math.clamp((float)this.sessionPositionMs / (float)sessionPositionMs, 0.0F, 1.0F) : 0.0F;
        PieceStyle.rr(hud.penalizedPathLength, x2, centerY - 1.75F, width, 3.5F, 1.75F, PieceStyle.trackFill());
        if (clamped > 0.01F) {
            PieceStyle.rr(hud.penalizedPathLength, x2, centerY - 1.75F, width * clamped, 3.5F, 1.75F, PieceStyle.A());
        }
    }

    private void drawCover(HudContext hud, Identifier id, float x) {
        AbstractTexture texture = id != null ? MinecraftClient.getInstance().getTextureManager().getTexture(id) : null;
        if (texture != null) {
            TextureQuads.renderPreparedDraws(
                hud.penalizedPathLength, texture, 0.0F, 0.0F, 1.0F, 1.0F, x, 6.0F, WIDTH_2, WIDTH_2, Corners.round(8.5F), hud.getAlpha
            );
        } else {
            PieceStyle.rr(hud.penalizedPathLength, x, 6.0F, WIDTH_2, WIDTH_2, 8.5F, PieceStyle.chipFill());
            hud.icon(57634, x + WIDTH_2 / 2.0F, 6.0F + WIDTH_2 / 2.0F, 22.0F, PieceStyle.offColor());
        }
    }

    private static float marqueeOffset(float var0, float var1, long now) {
        if (var0 <= var1) {
            return 0.0F;
        } else {
            float f = var0 - var1 + 14.0F;
            float f1 = (float)(now % 7000L) / 7000.0F;
            if (f1 < 0.25F) {
                return 0.0F;
            } else if (f1 < 0.65F) {
                return (f1 - 0.25F) / 0.4F * f;
            } else {
                return f1 < 0.85F ? f : f * (1.0F - (f1 - 0.85F) / 0.15F);
            }
        }
    }

    private static String formatTime(long sessionPositionMs) {
        long i = sessionPositionMs / 1000L;
        return String.format(Locale.ROOT, "%d:%02d", i / 60L, i % 60L);
    }

    private void drawPlaybackControls(HudContext hud, boolean var2, float x, float var4) {
        int color = PieceStyle.A();
        float x2 = x + 60.0F;
        float y = var4 + FLOAT_VALUES[1] / 2.0F;
        this.floatValue11 = x2;
        this.floatValue12 = y;
        hud.icon(57454, x2 - 24.0F, y, 13.0F, PieceStyle.offColor());
        PieceStyle.rr(hud.penalizedPathLength, x2 - 11.0F, y - 11.0F, 22.0F, 22.0F, 7.0F, color & 16777215 | 1073741824);
        hud.icon(var2 ? '\ue12e' : '\ue13c', x2, y, 11.5F, color);
        hud.icon(57455, x2 + 24.0F, y, 13.0F, PieceStyle.offColor());
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }

    public static boolean handleClick(double scaledX, double scaledY, int var4) {
        if (var4 != 0) {
            return false;
        } else {
            MusicModule musicModule = (MusicModule)HudModules.byId("music");
            if (musicModule != null && musicModule.isEnabled()) {
                float[] bounds = musicModule.bounds();
                if (bounds != null && !(bounds[2] <= 0.0F)) {
                    float width = (float)scaledX;
                    float width2 = (float)scaledY;
                    if (!(width < bounds[0]) && !(width > bounds[0] + bounds[2]) && !(width2 < bounds[1]) && !(width2 > bounds[1] + bounds[3])) {
                        float scaleFactor = musicModule.scaleFactor();
                        if (scaleFactor <= 0.01F) {
                            scaleFactor = 1.0F;
                        }

                        float f3 = (width - bounds[0]) / scaleFactor - musicModule.floatValue11;
                        float f4 = (width2 - bounds[1]) / scaleFactor;
                        if (Math.abs(f4 - musicModule.floatValue12) > 12.0F) {
                            return false;
                        } else if (f3 >= -34.0F && f3 < -12.0F) {
                            long now = System.currentTimeMillis();
                            if (now - lastTime10 < 450L) {
                                MediaTracker.getPrevious();
                                MediaTracker.getPrevious();
                                lastTime10 = 0L;
                            } else {
                                lastTime10 = now;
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
