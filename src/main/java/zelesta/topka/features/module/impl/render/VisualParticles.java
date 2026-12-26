package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.other.manager.event_impl.RenderEvent;

@Environment(EnvType.CLIENT)
public final class VisualParticles {
    private static final float[][] FLOAT_VALUES = new float[][]{
        {-0.25F, 1.5F, -0.25F, 0.25F, 2.0F, 0.25F},
        {-0.25F, 0.75F, -0.125F, 0.25F, 1.5F, 0.125F},
        {0.25F, 0.75F, -0.125F, 0.5F, 1.5F, 0.125F},
        {-0.5F, 0.75F, -0.125F, -0.25F, 1.5F, 0.125F},
        {0.0F, 0.0F, -0.125F, 0.25F, 0.75F, 0.125F},
        {-0.25F, 0.0F, -0.125F, 0.0F, 0.75F, 0.125F}
    };
    private static final float[][] FLOAT_VALUES_2 = new float[][]{
        {0.0F, 1.5F, 0.0F}, {0.0F, 0.75F, 0.0F}, {0.375F, 1.4F, 0.0F}, {-0.375F, 1.4F, 0.0F}, {0.125F, 0.75F, 0.0F}, {-0.125F, 0.75F, 0.0F}
    };
    private static final int INT_VALUE = FLOAT_VALUES.length;
    private static final int[][] INT_VALUES = new int[][]{{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
    private static final int[][] INT_VALUES_2 = new int[][]{{0, 1}, {1, 3}, {3, 2}, {2, 0}, {4, 5}, {5, 7}, {7, 6}, {6, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
    private static final float[][] FLOAT_VALUES_3 = new float[][]{
        {0.1F, 0.55F}, {0.45F, 0.78F}, {0.8F, 0.55F}, {1.05F, 0.1F}, {1.1F, -0.35F}, {0.85F, -0.75F}, {0.45F, -0.85F}, {0.15F, -0.45F}
    };
    private static final Identifier IDENTIFIER = Identifier.of("client", "textures/visuals/particles_1.png");
    private static final Identifier IDENTIFIER_2 = Identifier.of("client", "textures/visuals/particles_2.png");
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "totem_ghost_fill"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "totem_ghost_fill", RenderSetup.builder(RENDER_PIPELINE).translucent().expectedBufferSize(4096).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "totem_ghost_lines"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "totem_ghost_lines", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(4096).build()
    );
    private static final RenderPipeline RENDER_PIPELINE_3 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "totem_ghost_glow"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_3 = RenderLayer.of(
        "totem_ghost_glow_big",
        RenderSetup.builder(RENDER_PIPELINE_3).texture("Sampler0", IDENTIFIER).translucent().expectedBufferSize(1024).build()
    );
    private static final RenderLayer RENDER_LAYER_4 = RenderLayer.of(
        "totem_ghost_glow_small",
        RenderSetup.builder(RENDER_PIPELINE_3).texture("Sampler0", IDENTIFIER_2).translucent().expectedBufferSize(1024).build()
    );
    private final List<VisualParticles.Inner_pr> list = new ArrayList<>();
    private final BufferAllocator bufferAllocator = new BufferAllocator(16384);
    private final BufferAllocator bufferAllocator2 = new BufferAllocator(8192);

    public void clear() {
        this.list.clear();
    }

    public boolean isEmpty() {
        return this.list.isEmpty();
    }

    public void render(RenderEvent var1, boolean var2, float var3, float var4, int var5) {
        if (!this.list.isEmpty()) {
            long i = System.currentTimeMillis();
            long j = Math.max(1L, (long)(var4 * 1000.0F));
            int k = var5 >> 16 & 0xFF;
            int l = var5 >> 8 & 0xFF;
            int i1 = var5 & 0xFF;
            MatrixStack matrixstack = var1.getMatrixStack();
            Vec3d vec3d = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
            Iterator iterator = this.list.iterator();

            while (iterator.hasNext()) {
                VisualParticles.Inner_pr visualparticles$inner_pr = (VisualParticles.Inner_pr)iterator.next();
                float f = (float)(i - visualparticles$inner_pr.start) / (float)j;
                if (f >= 1.0F) {
                    iterator.remove();
                } else {
                    float f1 = 1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f);
                    float f2 = Math.min(f * 8.0F, 1.0F);
                    float f3 = f > 0.55F ? 1.0F - (f - 0.55F) / 0.45F : 1.0F;
                    visualparticles$inner_pr.alphaValue = f2 * f3;
                    double d0 = visualparticles$inner_pr.x - vec3d.x;
                    double d1 = visualparticles$inner_pr.y - vec3d.y + (double)(f1 * var3);
                    double d2 = visualparticles$inner_pr.z - vec3d.z;
                    matrixstack.push();
                    matrixstack.translate(d0, d1, d2);
                    matrixstack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-visualparticles$inner_pr.bodyYaw + f * 40.0F));

                    for (int k1 = 0; k1 < INT_VALUE; k1++) {
                        float f4 = visualparticles$inner_pr.partPitchDeg[k1];
                        float f5 = k1 == 0 ? visualparticles$inner_pr.headYawDeg : 0.0F;
                        if (f4 == 0.0F && f5 == 0.0F) {
                            visualparticles$inner_pr.partMatrices[k1].set(matrixstack.peek().getPositionMatrix());
                        } else {
                            float[] afloat = FLOAT_VALUES_2[k1];
                            matrixstack.push();
                            matrixstack.translate(afloat[0], afloat[1], afloat[2]);
                            if (f5 != 0.0F) {
                                matrixstack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-f5));
                            }

                            if (f4 != 0.0F) {
                                matrixstack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f4));
                            }

                            matrixstack.translate(-afloat[0], -afloat[1], -afloat[2]);
                            visualparticles$inner_pr.partMatrices[k1].set(matrixstack.peek().getPositionMatrix());
                            matrixstack.pop();
                        }
                    }

                    matrixstack.pop();
                    matrixstack.push();
                    matrixstack.translate(d0, d1 + 1.1, d2);
                    matrixstack.multiply(MinecraftClient.getInstance().gameRenderer.getCamera().getRotation());
                    visualparticles$inner_pr.glowMatrix.set(matrixstack.peek().getPositionMatrix());
                    matrixstack.pop();
                }
            }

            if (!this.list.isEmpty()) {
                Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
                VertexConsumer vertexconsumer = immediate.getBuffer(RENDER_LAYER);

                for (VisualParticles.Inner_pr visualparticles$inner_pr2 : this.list) {
                    int l1 = (int)(visualparticles$inner_pr2.alphaValue * 0.25F * 255.0F);
                    if (l1 > 0) {
                        for (int j2 = 0; j2 < INT_VALUE; j2++) {
                            priv_mkc(vertexconsumer, visualparticles$inner_pr2.partMatrices[j2], FLOAT_VALUES[j2], k, l, i1, l1);
                        }
                    }
                }

                vertexconsumer = immediate.getBuffer(RENDER_LAYER_2);

                for (VisualParticles.Inner_pr visualparticles$inner_pr3 : this.list) {
                    int i2 = (int)(visualparticles$inner_pr3.alphaValue * 0.45F * 255.0F);
                    if (i2 > 0) {
                        for (int k2 = 0; k2 < INT_VALUE; k2++) {
                            priv_nkc(vertexconsumer, visualparticles$inner_pr3.partMatrices[k2], FLOAT_VALUES[k2], k, l, i1, i2);
                        }
                    }
                }

                if (var2) {
                    VertexConsumer vertexconsumer1 = immediate.getBuffer(RENDER_LAYER);
                    Immediate immediate1 = VertexConsumerProvider.immediate(this.bufferAllocator2);
                    VertexConsumer vertexconsumer2 = immediate1.getBuffer(RENDER_LAYER_2);

                    for (VisualParticles.Inner_pr visualparticles$inner_pr1 : this.list) {
                        float f6 = (float)(i - visualparticles$inner_pr1.start) / (float)j;
                        int j1 = (int)(visualparticles$inner_pr1.alphaValue * 255.0F);
                        if (j1 > 0) {
                            this.priv_wkc(matrixstack, vec3d, visualparticles$inner_pr1, f6, var3, vertexconsumer1, vertexconsumer2, k, l, i1, j1);
                        }
                    }

                    immediate1.draw();
                }

                vertexconsumer = immediate.getBuffer(RENDER_LAYER_3);

                for (VisualParticles.Inner_pr visualparticles$inner_pr4 : this.list) {
                    priv_ykc(vertexconsumer, visualparticles$inner_pr4.glowMatrix, k, l, i1, (int)(110.0F * visualparticles$inner_pr4.alphaValue), 1.5F);
                }

                vertexconsumer = immediate.getBuffer(RENDER_LAYER_4);

                for (VisualParticles.Inner_pr visualparticles$inner_pr5 : this.list) {
                    priv_ykc(vertexconsumer, visualparticles$inner_pr5.glowMatrix, k, l, i1, (int)(160.0F * visualparticles$inner_pr5.alphaValue), 0.7F);
                }

                immediate.draw();
            }
        }
    }

    private void priv_wkc(
        MatrixStack var1,
        Vec3d var2,
        VisualParticles.Inner_pr var3,
        float var4,
        float var5,
        VertexConsumer var6,
        VertexConsumer var7,
        int var8,
        int var9,
        int var10,
        int var11
    ) {
        double d0 = var3.x - var2.x;
        double d1 = var3.y - var2.y + (double)((1.0F - (1.0F - var4) * (1.0F - var4) * (1.0F - var4)) * var5);
        double d2 = var3.z - var2.z;
        float f = (float)Math.toRadians((double)(20.0F + 55.0F * Math.min(var4 * 2.0F, 1.0F)));
        float f1 = MathHelper.sin((double)(var4 % 1.0F * 12.56F)) * 0.08F;
        var1.push();
        var1.translate(d0, d1, d2);
        var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-var3.bodyYaw + var4 * 40.0F));
        var1.translate(0.0F, 1.35F, -0.12F);

        for (int b0 = -1; b0 <= 1; b0 += 2) {
            for (int i = 0; i < FLOAT_VALUES_3.length - 1; i++) {
                float[] afloat = FLOAT_VALUES_3[i];
                float[] afloat1 = FLOAT_VALUES_3[i + 1];
                float f2 = (float)b0 * afloat[0] * MathHelper.cos((double)(f + f1));
                float f3 = -afloat[0] * MathHelper.sin((double)(f + f1));
                float f4 = (float)b0 * afloat1[0] * MathHelper.cos((double)(f + f1));
                float f5 = -afloat1[0] * MathHelper.sin((double)(f + f1));
                float f6 = afloat[1];
                float f7 = afloat1[1];
                int j = Math.max(0, var11 / 3);
                var6.vertex(var1.peek().getPositionMatrix(), 0.0F, f6 * 0.35F, 0.0F).color(var8, var9, var10, var11);
                var6.vertex(var1.peek().getPositionMatrix(), f2, f6, f3).color(var8, var9, var10, j);
                var6.vertex(var1.peek().getPositionMatrix(), f4, f7, f5).color(var8, var9, var10, j);
                var6.vertex(var1.peek().getPositionMatrix(), 0.0F, f7 * 0.35F, 0.0F).color(var8, var9, var10, var11);
            }

            float[] afloat2 = FLOAT_VALUES_3[0];
            float[] afloat3 = FLOAT_VALUES_3[FLOAT_VALUES_3.length - 1];
            Matrix4f matrix4f1 = var1.peek().getPositionMatrix();
            float f11 = (float)b0 * afloat2[0] * MathHelper.cos((double)(f + f1));
            float f12 = -afloat2[0] * MathHelper.sin((double)(f + f1));
            float f14 = (float)b0 * afloat3[0] * MathHelper.cos((double)(f + f1));
            float f16 = -afloat3[0] * MathHelper.sin((double)(f + f1));
            var7.vertex(matrix4f1, f11, afloat2[1], f12).color(var8, var9, var10, var11);

            for (int l = 1; l < FLOAT_VALUES_3.length; l++) {
                float[] afloat4 = FLOAT_VALUES_3[l];
                float f20 = (float)b0 * afloat4[0] * MathHelper.cos((double)(f + f1));
                float f8 = -afloat4[0] * MathHelper.sin((double)(f + f1));
                var7.vertex(matrix4f1, f20, afloat4[1], f8).color(var8, var9, var10, var11);
                var7.vertex(matrix4f1, f20, afloat4[1], f8).color(var8, var9, var10, var11);
            }

            var7.vertex(matrix4f1, f14, afloat3[1], f16).color(var8, var9, var10, var11);
        }

        var1.pop();
        var1.push();
        var1.translate(d0, d1 + 2.15F + (double)(MathHelper.sin((double)(var4 * 6.28F)) * 0.05F), d2);
        var1.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var4 * 120.0F));
        Matrix4f matrix4f = var1.peek().getPositionMatrix();
        byte b1 = 40;
        float f9 = 0.32F;
        float f10 = 0.06F;

        for (int k = 0; k < b1; k++) {
            float f13 = (float)((double)k / (double)b1 * Math.PI * 2.0);
            float f15 = (float)((double)(k + 1) / (double)b1 * Math.PI * 2.0);
            float f17 = MathHelper.cos((double)f13);
            float f18 = MathHelper.sin((double)f13);
            float f19 = MathHelper.cos((double)f15);
            float f21 = MathHelper.sin((double)f15);
            var6.vertex(matrix4f, f17 * (f9 - f10), 0.0F, f18 * (f9 - f10)).color(var8, var9, var10, 0);
            var6.vertex(matrix4f, f17 * f9, 0.0F, f18 * f9).color(var8, var9, var10, var11);
            var6.vertex(matrix4f, f19 * f9, 0.0F, f21 * f9).color(var8, var9, var10, var11);
            var6.vertex(matrix4f, f19 * (f9 - f10), 0.0F, f21 * (f9 - f10)).color(var8, var9, var10, 0);
        }

        var1.pop();
    }

    private static void priv_ykc(VertexConsumer var0, Matrix4f var1, int var2, int var3, int var4, int var5, float var6) {
        if (var5 > 0) {
            var0.vertex(var1, -var6, -var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(0.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            var0.vertex(var1, var6, -var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(1.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            var0.vertex(var1, var6, var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(1.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            var0.vertex(var1, -var6, var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(0.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
        }
    }

    private static float priv_lkc(float[] var0, int var1, int var2) {
        return (var1 >> var2 & 1) == 0 ? var0[var2] : var0[var2 + 3];
    }

    private static void priv_mkc(VertexConsumer var0, Matrix4f var1, float[] var2, int var3, int var4, int var5, int var6) {
        for (int[] aint : INT_VALUES) {
            for (int i : aint) {
                var0.vertex(var1, priv_lkc(var2, i, 0), priv_lkc(var2, i, 1), priv_lkc(var2, i, 2)).color(var3, var4, var5, var6);
            }
        }
    }

    private static void priv_nkc(VertexConsumer var0, Matrix4f var1, float[] var2, int var3, int var4, int var5, int var6) {
        for (int[] aint : INT_VALUES_2) {
            var0.vertex(var1, priv_lkc(var2, aint[0], 0), priv_lkc(var2, aint[0], 1), priv_lkc(var2, aint[0], 2)).color(var3, var4, var5, var6);
            var0.vertex(var1, priv_lkc(var2, aint[1], 0), priv_lkc(var2, aint[1], 1), priv_lkc(var2, aint[1], 2)).color(var3, var4, var5, var6);
        }
    }

    public void spawn(Entity var1) {
        if (var1 != null) {
            VisualParticles.Inner_pr visualparticles$inner_pr = new VisualParticles.Inner_pr(var1.getEntityPos(), var1.getYaw());
            if (var1 instanceof LivingEntity livingentity) {
                visualparticles$inner_pr.bodyYaw = livingentity.getBodyYaw();
                visualparticles$inner_pr.headYawDeg = MathHelper.clamp(
                    MathHelper.wrapDegrees(livingentity.getHeadYaw() - livingentity.getBodyYaw()), -75.0F, 75.0F
                );
                float f = livingentity.limbAnimator.getAnimationProgress();
                float f1 = Math.min(livingentity.limbAnimator.getSpeed(), 1.0F);
                visualparticles$inner_pr.partPitchDeg[0] = livingentity.getPitch();
                visualparticles$inner_pr.partPitchDeg[2] = (float)Math.toDegrees(
                    (double)(MathHelper.cos((double)(f * 0.6662F + (float) Math.PI)) * 2.0F * f1 * 0.5F)
                );
                visualparticles$inner_pr.partPitchDeg[3] = (float)Math.toDegrees((double)(MathHelper.cos((double)(f * 0.6662F)) * 2.0F * f1 * 0.5F));
                visualparticles$inner_pr.partPitchDeg[4] = (float)Math.toDegrees((double)(MathHelper.cos((double)(f * 0.6662F)) * 1.4F * f1));
                visualparticles$inner_pr.partPitchDeg[5] = (float)Math.toDegrees(
                    (double)(MathHelper.cos((double)(f * 0.6662F + (float) Math.PI)) * 1.4F * f1)
                );
            } else {
                visualparticles$inner_pr.bodyYaw = var1.getYaw();
            }

            this.list.add(visualparticles$inner_pr);
        }
    }

    @Environment(EnvType.CLIENT)
    private static final class Inner_pr {
        public final double x;
        public final double y;
        public final double z;
        public final long start;
        public float bodyYaw;
        public float headYawDeg;
        public final float[] partPitchDeg = new float[VisualParticles.INT_VALUE];
        public float alphaValue;
        public final Matrix4f[] partMatrices = new Matrix4f[VisualParticles.INT_VALUE];
        public final Matrix4f glowMatrix = new Matrix4f();

        public Inner_pr(Vec3d var1, float var2) {
            this.x = var1.x;
            this.y = var1.y;
            this.z = var1.z;
            this.bodyYaw = var2;
            this.start = System.currentTimeMillis();

            for (int i = 0; i < VisualParticles.INT_VALUE; i++) {
                this.partMatrices[i] = new Matrix4f();
            }
        }
    }
}
