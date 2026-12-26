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
    private static final float[] LAB = new float[16];
    private static VertexBuilder vertexBuilder;

    private ShapeBatch() {
    }

    public static void renderPreparedDraws(DrawContext context, float x, float y, float width, float height, float boxR, GlassMaterial glass, float alpha) {
        renderPreparedDraws(context, x, y, width, height, Corners.themed(boxR), glass, alpha);
    }

    public static void renderPreparedDraws(DrawContext context, float x, float y, float width, float height, Corners corners, GlassMaterial glass, float alpha) {
        shapes().add(x, y, width, height, corners).renderPreparedDraws(context, glass, 0.0F, alpha);
    }

    public static void useRipples(VertexBuilder vertexBuilder2) {
        vertexBuilder = vertexBuilder2;
    }

    public static ShapeBatch.Shapes shapes() {
        return SHAPES.resetShape();
    }

    @Environment(EnvType.CLIENT)
    public static final class Shapes {
        private final float[] floatValues = new float[32];
        private final float[] floatValues2 = new float[32];
        private final float[] lab = new float[32];
        private final float[] lab2 = new float[32];
        private final float[] lab3 = new float[32];
        private final Corners[] cornerss = new Corners[8];
        private int stopCount;
        private float floatValue;
        private float floatValue2;
        private float floatValue3;
        private float floatValue4;
        private float maxValue;

        public ShapeBatch.Shapes add(float x, float y, float width, float height, float boxR) {
            return this.add(x, y, width, height, Corners.themed(boxR));
        }

        public ShapeBatch.Shapes add(float x, float y, float width, float height, Corners corners) {
            if (this.stopCount < 8 && !(width <= 0.0F) && !(height <= 0.0F)) {
                int i = this.stopCount * 4;
                this.floatValues[i] = x + width / 2.0F;
                this.floatValues[i + 1] = y + height / 2.0F;
                this.floatValues[i + 2] = width / 2.0F;
                this.floatValues[i + 3] = height / 2.0F;
                corners.writeRadii(this.floatValues2, i);
                corners.writeShapes(this.lab, i);
                this.cornerss[this.stopCount] = corners;
                this.maxValue = Math.min(this.maxValue, Math.min(width, height) / 2.0F);
                this.floatValue = Math.min(this.floatValue, x);
                this.floatValue2 = Math.min(this.floatValue2, y);
                this.floatValue3 = Math.max(this.floatValue3, x + width);
                this.floatValue4 = Math.max(this.floatValue4, y + height);
                this.stopCount++;
                return this;
            } else {
                return this;
            }
        }

        private void drawFrostedGlass(DrawContext context, GlassMaterial lens, float alpha) {
            int color = lens.tint.getColor(0);
            int j = HudColors.withAlpha(color, Math.max(HudColors.getAlpha(color), 200));
            int color2 = HudColors.lerp(j, HudColors.withAlpha(-1, HudColors.getAlpha(j)), 0.07F);
            int color3 = HudColors.withAlpha(-1, Math.round(56.0F * Math.min(1.0F, lens.rim * 2.5F + 0.2F)));

            for (int i1 = 0; i1 < this.stopCount; i1++) {
                int j1 = i1 * 4;
                float x = this.floatValues[j1] - this.floatValues[j1 + 2];
                float y = this.floatValues[j1 + 1] - this.floatValues[j1 + 3];
                float width = this.floatValues[j1 + 2] * 2.0F;
                float height = this.floatValues[j1 + 3] * 2.0F;
                HudDraw.fill(context, x, y, width, height, this.cornerss[i1], color2, color2, j, j, alpha);
                HudDraw.border(context, x, y, width, height, this.cornerss[i1], 0.8F, color3, alpha);
            }
        }

        private static void applyLight(KawaseBlur liquidGlass, GlassMaterial lens, MinecraftClient client, float var3, float var4) {
            float lightX = Paint.lightX();
            float lightY = Paint.lightY();
            if (lens.lightFollowsMouse) {
                Window window = client.getWindow();
                float f2 = (float)(client.mouse.getX() * (double)window.getScaledWidth() / (double)Math.max(1, window.getWidth()));
                float f3 = (float)(client.mouse.getY() * (double)window.getScaledHeight() / (double)Math.max(1, window.getHeight()));
                float f4 = f2 - var3;
                float f5 = f3 - var4;
                float length = (float)Math.hypot((double)f4, (double)f5);
                if (length > 1.0F) {
                    lightX = f4 / length;
                    lightY = f5 / length;
                }
            }

            liquidGlass.safeGetUniform("LightDir").setter(lightX, lightY);
        }

        public ShapeBatch.Shapes refreshBackdrop() {
            return this;
        }

        private void drawFlatGlass(DrawContext context, GlassMaterial lens, float alpha) {
            int color = lens.tint.getColor(0);
            int j = HudColors.withAlpha(color, Math.max(HudColors.getAlpha(color), 176));

            for (int k = 0; k < this.stopCount; k++) {
                int l = k * 4;
                HudDraw.fill(
                    context,
                    this.floatValues[l] - this.floatValues[l + 2],
                    this.floatValues[l + 1] - this.floatValues[l + 3],
                    this.floatValues[l + 2] * 2.0F,
                    this.floatValues[l + 3] * 2.0F,
                    this.cornerss[k],
                    j,
                    j,
                    j,
                    j,
                    alpha
                );
            }
        }

        private static GpuTextureView orElseTexture(GpuTextureView gpuTextureView, GpuTextureView sharpTexture) {
            return gpuTextureView == null ? sharpTexture : gpuTextureView;
        }

        public void renderPreparedDraws(DrawContext context, GlassMaterial lens, float var3, float alpha) {
            if (this.stopCount != 0 && !(alpha <= 0.001F)) {
                if (PerformanceModule.lite()) {
                    this.drawFrostedGlass(context, lens, alpha);
                } else {
                    KawaseBlur liquidGlass = HudPipelines.liquidGlass();
                    if (liquidGlass.ready(BlendMode.NORMAL) && Backdrop.profiles()) {
                        float f = Math.clamp(lens.blur, 0.0F, 1.0F) * 3.0F;
                        float f1 = this.stopCount > 1 ? var3 : 0.0F;
                        float f2 = f1 * 0.25F;

                        for (int b0 = 0; b0 < this.stopCount * 4; b0 += 4) {
                            this.lab2[b0] = this.floatValues[b0];
                            this.lab2[b0 + 1] = this.floatValues[b0 + 1];
                            this.lab2[b0 + 2] = Math.max(0.5F, this.floatValues[b0 + 2] - f2);
                            this.lab2[b0 + 3] = Math.max(0.5F, this.floatValues[b0 + 3] - f2);

                            for (int i = 0; i < 4; i++) {
                                this.lab3[b0 + i] = Math.max(0.0F, this.floatValues2[b0 + i] - f2);
                            }
                        }

                        MinecraftClient client = MinecraftClient.getInstance();
                        Framebuffer framebuffer = client.getFramebuffer();
                        Matrix4f matrix = GuiPrimitives.pose(context);
                        float length = (float)Math.hypot((double)matrix.m00(), (double)matrix.m01());
                        float f4 = this.floatValue3 - this.floatValue;
                        float f5 = this.floatValue4 - this.floatValue2;
                        liquidGlass.safeGetUniform("OutSize").setter((float)framebuffer.textureWidth, (float)framebuffer.textureHeight);
                        liquidGlass.safeGetUniform("PixelScale").setter((float)client.getWindow().getScaleFactor() * length);
                        liquidGlass.safeGetUniform("Time").setter(Paint.startTime());
                        liquidGlass.safeGetUniform("Shapes").setter(this.lab2);
                        liquidGlass.safeGetUniform("Radii").setter(this.lab3);
                        liquidGlass.safeGetUniform("Corners").setter(this.lab);
                        liquidGlass.safeGetUniform("ShapeCount").setter(this.stopCount);
                        liquidGlass.safeGetUniform("Merge").setter(f1);
                        liquidGlass.safeGetUniform("Bounds").setter(this.floatValue, this.floatValue2, f4, f5);
                        liquidGlass.safeGetUniform("Blur").setter(lens.blur);
                        liquidGlass.safeGetUniform("Refraction").setter(lens.refraction);
                        liquidGlass.safeGetUniform("Bevel").setter(Math.max(0.5F, Math.min(lens.bevel, this.maxValue - f2)));
                        liquidGlass.safeGetUniform("Curve").setter(lens.curve);
                        liquidGlass.safeGetUniform("Magnify").setter(lens.magnify);
                        liquidGlass.safeGetUniform("Dispersion").setter(lens.dispersion);
                        liquidGlass.safeGetUniform("Specular").setter(lens.specular);
                        liquidGlass.safeGetUniform("Sharpness").setter(lens.sharpness);
                        liquidGlass.safeGetUniform("SpecularColor")
                            .setter(
                                (float)HudColors.getRed(lens.specularColor) / 255.0F,
                                (float)HudColors.getGreen(lens.specularColor) / 255.0F,
                                (float)HudColors.getBlue(lens.specularColor) / 255.0F
                            );
                        applyLight(liquidGlass, lens, client, this.floatValue + f4 / 2.0F, this.floatValue2 + f5 / 2.0F);
                        liquidGlass.safeGetUniform("Rim").setter(lens.rim);
                        liquidGlass.safeGetUniform("RimWidth").setter(lens.rimWidth);
                        liquidGlass.safeGetUniform("Fresnel").setter(lens.fresnel);
                        liquidGlass.safeGetUniform("Saturation").setter(lens.saturation);
                        liquidGlass.safeGetUniform("Brightness").setter(lens.fs);
                        liquidGlass.safeGetUniform("Contrast").setter(lens.contrast);
                        liquidGlass.safeGetUniform("Grain").setter(lens.grain);
                        liquidGlass.safeGetUniform("Wobble").setter(lens.wobble);
                        liquidGlass.safeGetUniform("WobbleScale").setter(lens.wobbleScale);
                        liquidGlass.safeGetUniform("WobbleSpeed").setter(lens.wobbleSpeed);
                        liquidGlass.safeGetUniform("Depth").setter(lens.depth);
                        UniformUpload.upload(liquidGlass, "Tint", lens.tint);
                        liquidGlass.safeGetUniform("RippleCount")
                            .setter(ShapeBatch.vertexBuilder == null ? 0 : ShapeBatch.vertexBuilder.write(ShapeBatch.LAB));
                        if (ShapeBatch.vertexBuilder != null) {
                            liquidGlass.safeGetUniform("Ripples").setter(ShapeBatch.LAB);
                        }

                        float f6 = f1 + 2.0F;
                        float f7 = this.floatValue - f6;
                        float f8 = this.floatValue2 - f6;
                        float f9 = this.floatValue3 + f6;
                        float f10 = this.floatValue4 + f6;
                        int j = HudColors.fade(-1, alpha);
                        BufferBuilder bufferBuilder = GuiPrimitives.beginPhase(liquidGlass);
                        bufferBuilder.vertex(matrix, f7, f8, 0.0F).texture(f7, f8).color(j);
                        bufferBuilder.vertex(matrix, f7, f10, 0.0F).texture(f7, f10).color(j);
                        bufferBuilder.vertex(matrix, f9, f10, 0.0F).texture(f9, f10).color(j);
                        bufferBuilder.vertex(matrix, f9, f8, 0.0F).texture(f9, f8).color(j);
                        GuiPrimitives.add(
                            context,
                            liquidGlass,
                            BlendMode.NORMAL,
                            bufferBuilder,
                            runAt -> {
                                if (Backdrop.handleEvents()) {
                                    GpuTextureView sharpTexture = Backdrop.sharpTexture();
                                    GpuTextureView view = f > 0.0F && f < 2.0F
                                        ? orElseTexture(Backdrop.blurTexture(Backdrop.Mode_l.LIGHT), sharpTexture)
                                        : sharpTexture;
                                    GpuTextureView view2 = f >= 1.0F
                                        ? orElseTexture(Backdrop.blurTexture(Backdrop.Mode_l.MEDIUM), sharpTexture)
                                        : sharpTexture;
                                    GpuTextureView view3 = f >= 2.0F
                                        ? orElseTexture(Backdrop.blurTexture(Backdrop.Mode_l.STRONG), sharpTexture)
                                        : sharpTexture;
                                    runAt.texture("Sampler0", sharpTexture, RenderTargetHolder.linear());
                                    runAt.texture("Sampler1", view, RenderTargetHolder.linear());
                                    runAt.texture("Sampler2", view2, RenderTargetHolder.linear());
                                    runAt.texture("Sampler3", view3, RenderTargetHolder.linear());
                                } else {
                                    runAt.skip();
                                }
                            }
                        );
                    } else {
                        this.drawFlatGlass(context, lens, alpha);
                    }
                }
            }
        }

        private ShapeBatch.Shapes resetShape() {
            this.stopCount = 0;
            this.floatValue = this.floatValue2 = this.maxValue = Float.MAX_VALUE;
            this.floatValue3 = this.floatValue4 = -Float.MAX_VALUE;
            return this;
        }
    }
}
