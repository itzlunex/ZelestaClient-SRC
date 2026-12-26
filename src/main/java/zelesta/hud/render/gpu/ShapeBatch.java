package zelesta.hud.render.gpu;

import com.mojang.blaze3d.textures.GpuTextureView;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Window;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix4f;
import zelesta.hud.module.impl.PerformanceModule;
import zelesta.hud.render.Backdrop;
import zelesta.hud.render.Corners;
import zelesta.hud.render.GlassMaterial;
import zelesta.hud.render.HudColors;
import zelesta.hud.render.HudDraw;
import zelesta.hud.render.Paint;
import zelesta.hud.render.VertexBuilder;
import zelesta.topka.other.utils.render.GuiPrimitives;
import zelesta.topka.other.utils.render.KawaseBlur;
import zelesta.topka.other.utils.render.RenderTargetHolder;

@Environment(EnvType.CLIENT)
public final class ShapeBatch {
    public static final int MAX_SHAPES = 8;
    private static final ShapeBatch.Shapes SHAPES = new ShapeBatch.Shapes();
    private static final float[] FLOAT_VALUES = new float[16];
    private static VertexBuilder vertexBuilder;

    private ShapeBatch() {
    }

    public static void renderPreparedDraws(DrawContext var0, float var1, float var2, float var3, float var4, float var5, GlassMaterial var6, float var7) {
        renderPreparedDraws(var0, var1, var2, var3, var4, Corners.themed(var5), var6, var7);
    }

    public static void renderPreparedDraws(DrawContext var0, float var1, float var2, float var3, float var4, Corners var5, GlassMaterial var6, float var7) {
        shapes().add(var1, var2, var3, var4, var5).renderPreparedDraws(var0, var6, 0.0F, var7);
    }

    public static void useRipples(VertexBuilder var0) {
        vertexBuilder = var0;
    }

    public static ShapeBatch.Shapes shapes() {
        return SHAPES.priv_aaau();
    }

    @Environment(EnvType.CLIENT)
    public static final class Shapes {
        private final float[] floatValues = new float[32];
        private final float[] floatValues2 = new float[32];
        private final float[] floatValues3 = new float[32];
        private final float[] floatValues4 = new float[32];
        private final float[] floatValues5 = new float[32];
        private final Corners[] cornerss = new Corners[8];
        private int intValue;
        private float floatValue;
        private float floatValue2;
        private float floatValue3;
        private float floatValue4;
        private float floatValue5;

        public ShapeBatch.Shapes add(float var1, float var2, float var3, float var4, float var5) {
            return this.add(var1, var2, var3, var4, Corners.themed(var5));
        }

        public ShapeBatch.Shapes add(float var1, float var2, float var3, float var4, Corners var5) {
            if (this.intValue < 8 && !(var3 <= 0.0F) && !(var4 <= 0.0F)) {
                int i = this.intValue * 4;
                this.floatValues[i] = var1 + var3 / 2.0F;
                this.floatValues[i + 1] = var2 + var4 / 2.0F;
                this.floatValues[i + 2] = var3 / 2.0F;
                this.floatValues[i + 3] = var4 / 2.0F;
                var5.writeRadii(this.floatValues2, i);
                var5.writeShapes(this.floatValues3, i);
                this.cornerss[this.intValue] = var5;
                this.floatValue5 = Math.min(this.floatValue5, Math.min(var3, var4) / 2.0F);
                this.floatValue = Math.min(this.floatValue, var1);
                this.floatValue2 = Math.min(this.floatValue2, var2);
                this.floatValue3 = Math.max(this.floatValue3, var1 + var3);
                this.floatValue4 = Math.max(this.floatValue4, var2 + var4);
                this.intValue++;
                return this;
            } else {
                return this;
            }
        }

        private void priv_bav(DrawContext var1, GlassMaterial var2, float var3) {
            int i = var2.tint.getColor(0);
            int j = HudColors.withAlpha(i, Math.max(HudColors.getAlpha(i), 200));
            int k = HudColors.lerp(j, HudColors.withAlpha(-1, HudColors.getAlpha(j)), 0.07F);
            int l = HudColors.withAlpha(-1, Math.round(56.0F * Math.min(1.0F, var2.rim * 2.5F + 0.2F)));

            for (int i1 = 0; i1 < this.intValue; i1++) {
                int j1 = i1 * 4;
                float f = this.floatValues[j1] - this.floatValues[j1 + 2];
                float f1 = this.floatValues[j1 + 1] - this.floatValues[j1 + 3];
                float f2 = this.floatValues[j1 + 2] * 2.0F;
                float f3 = this.floatValues[j1 + 3] * 2.0F;
                HudDraw.fill(var1, f, f1, f2, f3, this.cornerss[i1], k, k, j, j, var3);
                HudDraw.border(var1, f, f1, f2, f3, this.cornerss[i1], 0.8F, l, var3);
            }
        }

        private static void priv_bbau(KawaseBlur var0, GlassMaterial var1, MinecraftClient var2, float var3, float var4) {
            float f = Paint.lightX();
            float f1 = Paint.lightY();
            if (var1.lightFollowsMouse) {
                Window window = var2.getWindow();
                float f2 = (float)(var2.mouse.getX() * (double)window.getScaledWidth() / (double)Math.max(1, window.getWidth()));
                float f3 = (float)(var2.mouse.getY() * (double)window.getScaledHeight() / (double)Math.max(1, window.getHeight()));
                float f4 = f2 - var3;
                float f5 = f3 - var4;
                float f6 = (float)Math.hypot((double)f4, (double)f5);
                if (f6 > 1.0F) {
                    f = f4 / f6;
                    f1 = f5 / f6;
                }
            }

            var0.safeGetUniform("LightDir").setter(f, f1);
        }

        public ShapeBatch.Shapes refreshBackdrop() {
            return this;
        }

        private void priv_tav(DrawContext var1, GlassMaterial var2, float var3) {
            int i = var2.tint.getColor(0);
            int j = HudColors.withAlpha(i, Math.max(HudColors.getAlpha(i), 176));

            for (int k = 0; k < this.intValue; k++) {
                int l = k * 4;
                HudDraw.fill(
                    var1,
                    this.floatValues[l] - this.floatValues[l + 2],
                    this.floatValues[l + 1] - this.floatValues[l + 3],
                    this.floatValues[l + 2] * 2.0F,
                    this.floatValues[l + 3] * 2.0F,
                    this.cornerss[k],
                    j,
                    j,
                    j,
                    j,
                    var3
                );
            }
        }

        private static GpuTextureView priv_aav(GpuTextureView var0, GpuTextureView var1) {
            return var0 == null ? var1 : var0;
        }

        public void renderPreparedDraws(DrawContext var1, GlassMaterial var2, float var3, float var4) {
            if (this.intValue != 0 && !(var4 <= 0.001F)) {
                if (PerformanceModule.lite()) {
                    this.priv_bav(var1, var2, var4);
                } else {
                    KawaseBlur kawaseblur = HudPipelines.liquidGlass();
                    if (kawaseblur.ready(BlendMode.NORMAL) && Backdrop.profiles()) {
                        float f = Math.clamp(var2.blur, 0.0F, 1.0F) * 3.0F;
                        float f1 = this.intValue > 1 ? var3 : 0.0F;
                        float f2 = f1 * 0.25F;

                        for (int b0 = 0; b0 < this.intValue * 4; b0 += 4) {
                            this.floatValues4[b0] = this.floatValues[b0];
                            this.floatValues4[b0 + 1] = this.floatValues[b0 + 1];
                            this.floatValues4[b0 + 2] = Math.max(0.5F, this.floatValues[b0 + 2] - f2);
                            this.floatValues4[b0 + 3] = Math.max(0.5F, this.floatValues[b0 + 3] - f2);

                            for (int i = 0; i < 4; i++) {
                                this.floatValues5[b0 + i] = Math.max(0.0F, this.floatValues2[b0 + i] - f2);
                            }
                        }

                        MinecraftClient minecraftclient = MinecraftClient.getInstance();
                        Framebuffer framebuffer = minecraftclient.getFramebuffer();
                        Matrix4f matrix4f = GuiPrimitives.pose(var1);
                        float f3 = (float)Math.hypot((double)matrix4f.m00(), (double)matrix4f.m01());
                        float f4 = this.floatValue3 - this.floatValue;
                        float f5 = this.floatValue4 - this.floatValue2;
                        kawaseblur.safeGetUniform("OutSize").setter((float)framebuffer.textureWidth, (float)framebuffer.textureHeight);
                        kawaseblur.safeGetUniform("PixelScale").setter((float)minecraftclient.getWindow().getScaleFactor() * f3);
                        kawaseblur.safeGetUniform("Time").setter(Paint.startTime());
                        kawaseblur.safeGetUniform("Shapes").setter(this.floatValues4);
                        kawaseblur.safeGetUniform("Radii").setter(this.floatValues5);
                        kawaseblur.safeGetUniform("Corners").setter(this.floatValues3);
                        kawaseblur.safeGetUniform("ShapeCount").setter(this.intValue);
                        kawaseblur.safeGetUniform("Merge").setter(f1);
                        kawaseblur.safeGetUniform("Bounds").setter(this.floatValue, this.floatValue2, f4, f5);
                        kawaseblur.safeGetUniform("Blur").setter(var2.blur);
                        kawaseblur.safeGetUniform("Refraction").setter(var2.refraction);
                        kawaseblur.safeGetUniform("Bevel").setter(Math.max(0.5F, Math.min(var2.bevel, this.floatValue5 - f2)));
                        kawaseblur.safeGetUniform("Curve").setter(var2.curve);
                        kawaseblur.safeGetUniform("Magnify").setter(var2.magnify);
                        kawaseblur.safeGetUniform("Dispersion").setter(var2.dispersion);
                        kawaseblur.safeGetUniform("Specular").setter(var2.specular);
                        kawaseblur.safeGetUniform("Sharpness").setter(var2.sharpness);
                        kawaseblur.safeGetUniform("SpecularColor")
                            .setter(
                                (float)HudColors.getRed(var2.specularColor) / 255.0F,
                                (float)HudColors.getGreen(var2.specularColor) / 255.0F,
                                (float)HudColors.getBlue(var2.specularColor) / 255.0F
                            );
                        priv_bbau(kawaseblur, var2, minecraftclient, this.floatValue + f4 / 2.0F, this.floatValue2 + f5 / 2.0F);
                        kawaseblur.safeGetUniform("Rim").setter(var2.rim);
                        kawaseblur.safeGetUniform("RimWidth").setter(var2.rimWidth);
                        kawaseblur.safeGetUniform("Fresnel").setter(var2.fresnel);
                        kawaseblur.safeGetUniform("Saturation").setter(var2.saturation);
                        kawaseblur.safeGetUniform("Brightness").setter(var2.fs);
                        kawaseblur.safeGetUniform("Contrast").setter(var2.contrast);
                        kawaseblur.safeGetUniform("Grain").setter(var2.grain);
                        kawaseblur.safeGetUniform("Wobble").setter(var2.wobble);
                        kawaseblur.safeGetUniform("WobbleScale").setter(var2.wobbleScale);
                        kawaseblur.safeGetUniform("WobbleSpeed").setter(var2.wobbleSpeed);
                        kawaseblur.safeGetUniform("Depth").setter(var2.depth);
                        UniformUpload.upload(kawaseblur, "Tint", var2.tint);
                        kawaseblur.safeGetUniform("RippleCount")
                            .setter(ShapeBatch.vertexBuilder == null ? 0 : ShapeBatch.vertexBuilder.write(ShapeBatch.FLOAT_VALUES));
                        if (ShapeBatch.vertexBuilder != null) {
                            kawaseblur.safeGetUniform("Ripples").setter(ShapeBatch.FLOAT_VALUES);
                        }

                        float f6 = f1 + 2.0F;
                        float f7 = this.floatValue - f6;
                        float f8 = this.floatValue2 - f6;
                        float f9 = this.floatValue3 + f6;
                        float f10 = this.floatValue4 + f6;
                        int j = HudColors.fade(-1, var4);
                        BufferBuilder bufferbuilder = GuiPrimitives.beginPhase(kawaseblur);
                        bufferbuilder.vertex(matrix4f, f7, f8, 0.0F).texture(f7, f8).color(j);
                        bufferbuilder.vertex(matrix4f, f7, f10, 0.0F).texture(f7, f10).color(j);
                        bufferbuilder.vertex(matrix4f, f9, f10, 0.0F).texture(f9, f10).color(j);
                        bufferbuilder.vertex(matrix4f, f9, f8, 0.0F).texture(f9, f8).color(j);
                        GuiPrimitives.add(
                            var1,
                            kawaseblur,
                            BlendMode.NORMAL,
                            bufferbuilder,
                            var1x -> {
                                if (Backdrop.handleEvents()) {
                                    GpuTextureView gputextureview = Backdrop.sharpTexture();
                                    GpuTextureView gputextureview1 = f > 0.0F && f < 2.0F
                                        ? priv_aav(Backdrop.blurTexture(Backdrop.Mode_l.LIGHT), gputextureview)
                                        : gputextureview;
                                    GpuTextureView gputextureview2 = f >= 1.0F
                                        ? priv_aav(Backdrop.blurTexture(Backdrop.Mode_l.MEDIUM), gputextureview)
                                        : gputextureview;
                                    GpuTextureView gputextureview3 = f >= 2.0F
                                        ? priv_aav(Backdrop.blurTexture(Backdrop.Mode_l.STRONG), gputextureview)
                                        : gputextureview;
                                    var1x.texture("Sampler0", gputextureview, RenderTargetHolder.linear());
                                    var1x.texture("Sampler1", gputextureview1, RenderTargetHolder.linear());
                                    var1x.texture("Sampler2", gputextureview2, RenderTargetHolder.linear());
                                    var1x.texture("Sampler3", gputextureview3, RenderTargetHolder.linear());
                                } else {
                                    var1x.skip();
                                }
                            }
                        );
                    } else {
                        this.priv_tav(var1, var2, var4);
                    }
                }
            }
        }

        private ShapeBatch.Shapes priv_aaau() {
            this.intValue = 0;
            this.floatValue = this.floatValue2 = this.floatValue5 = Float.MAX_VALUE;
            this.floatValue3 = this.floatValue4 = -Float.MAX_VALUE;
            return this;
        }
    }
}
