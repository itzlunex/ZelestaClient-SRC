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
    private static final Identifier PARTICLES1 = Identifier.of("client", "textures/visuals/particles_1.png");
    private static final Identifier PARTICLES2 = Identifier.of("client", "textures/visuals/particles_2.png");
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
        RenderSetup.builder(RENDER_PIPELINE_3).texture("Sampler0", PARTICLES1).translucent().expectedBufferSize(1024).build()
    );
    private static final RenderLayer RENDER_LAYER_4 = RenderLayer.of(
        "totem_ghost_glow_small",
        RenderSetup.builder(RENDER_PIPELINE_3).texture("Sampler0", PARTICLES2).translucent().expectedBufferSize(1024).build()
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

    public void render(RenderEvent renderEvent, boolean var2, float rise, float duration, int currentColor) {
        if (!this.list.isEmpty()) {
            long now = System.currentTimeMillis();
            long j = Math.max(1L, (long)(duration * 1000.0F));
            int k = currentColor >> 16 & 0xFF;
            int l = currentColor >> 8 & 0xFF;
            int i1 = currentColor & 0xFF;
            MatrixStack matrixStack = renderEvent.getMatrixStack();
            Vec3d cameraPos = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
            Iterator iterator = this.list.iterator();

            while (iterator.hasNext()) {
                VisualParticles.Inner_pr inner = (VisualParticles.Inner_pr)iterator.next();
                float f = (float)(now - inner.start) / (float)j;
                if (f >= 1.0F) {
                    iterator.remove();
                } else {
                    float f1 = 1.0F - (1.0F - f) * (1.0F - f) * (1.0F - f);
                    float f2 = Math.min(f * 8.0F, 1.0F);
                    float f3 = f > 0.55F ? 1.0F - (f - 0.55F) / 0.45F : 1.0F;
                    inner.alphaValue = f2 * f3;
                    double deltaX = inner.x - cameraPos.x;
                    double d1 = inner.y - cameraPos.y + (double)(f1 * rise);
                    double deltaZ = inner.z - cameraPos.z;
                    matrixStack.push();
                    matrixStack.translate(deltaX, d1, deltaZ);
                    matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-inner.bodyYaw + f * 40.0F));

                    for (int k1 = 0; k1 < INT_VALUE; k1++) {
                        float f4 = inner.partPitchDeg[k1];
                        float headYawDeg = k1 == 0 ? inner.headYawDeg : 0.0F;
                        if (f4 == 0.0F && headYawDeg == 0.0F) {
                            inner.partMatrices[k1].set(matrixStack.peek().getPositionMatrix());
                        } else {
                            float[] afloat = FLOAT_VALUES_2[k1];
                            matrixStack.push();
                            matrixStack.translate(afloat[0], afloat[1], afloat[2]);
                            if (headYawDeg != 0.0F) {
                                matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-headYawDeg));
                            }

                            if (f4 != 0.0F) {
                                matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f4));
                            }

                            matrixStack.translate(-afloat[0], -afloat[1], -afloat[2]);
                            inner.partMatrices[k1].set(matrixStack.peek().getPositionMatrix());
                            matrixStack.pop();
                        }
                    }

                    matrixStack.pop();
                    matrixStack.push();
                    matrixStack.translate(deltaX, d1 + 1.1, deltaZ);
                    matrixStack.multiply(MinecraftClient.getInstance().gameRenderer.getCamera().getRotation());
                    inner.glowMatrix.set(matrixStack.peek().getPositionMatrix());
                    matrixStack.pop();
                }
            }

            if (!this.list.isEmpty()) {
                Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator);
                VertexConsumer buffer = consumers.getBuffer(RENDER_LAYER);

                for (VisualParticles.Inner_pr inner : this.list) {
                    int l1 = (int)(inner.alphaValue * 0.25F * 255.0F);
                    if (l1 > 0) {
                        for (int j2 = 0; j2 < INT_VALUE; j2++) {
                            drawCubeEdges(buffer, inner.partMatrices[j2], FLOAT_VALUES[j2], k, l, i1, l1);
                        }
                    }
                }

                buffer = consumers.getBuffer(RENDER_LAYER_2);

                for (VisualParticles.Inner_pr inner : this.list) {
                    int i2 = (int)(inner.alphaValue * 0.45F * 255.0F);
                    if (i2 > 0) {
                        for (int k2 = 0; k2 < INT_VALUE; k2++) {
                            drawCubeFaces(buffer, inner.partMatrices[k2], FLOAT_VALUES[k2], k, l, i1, i2);
                        }
                    }
                }

                if (var2) {
                    VertexConsumer buffer2 = consumers.getBuffer(RENDER_LAYER);
                    Immediate consumers2 = VertexConsumerProvider.immediate(this.bufferAllocator2);
                    VertexConsumer buffer3 = consumers2.getBuffer(RENDER_LAYER_2);

                    for (VisualParticles.Inner_pr inner : this.list) {
                        float f6 = (float)(now - inner.start) / (float)j;
                        int j1 = (int)(inner.alphaValue * 255.0F);
                        if (j1 > 0) {
                            this.renderParticle(matrixStack, cameraPos, inner, f6, rise, buffer2, buffer3, k, l, i1, j1);
                        }
                    }

                    consumers2.draw();
                }

                buffer = consumers.getBuffer(RENDER_LAYER_3);

                for (VisualParticles.Inner_pr inner : this.list) {
                    putGlowQuad(buffer, inner.glowMatrix, k, l, i1, (int)(110.0F * inner.alphaValue), 1.5F);
                }

                buffer = consumers.getBuffer(RENDER_LAYER_4);

                for (VisualParticles.Inner_pr inner : this.list) {
                    putGlowQuad(buffer, inner.glowMatrix, k, l, i1, (int)(160.0F * inner.alphaValue), 0.7F);
                }

                consumers.draw();
            }
        }
    }

    private void renderParticle(
        MatrixStack matrixStack,
        Vec3d cameraPos,
        VisualParticles.Inner_pr inner,
        float var4,
        float rise,
        VertexConsumer buffer,
        VertexConsumer buffer2,
        int var8,
        int var9,
        int var10,
        int var11
    ) {
        double deltaX = inner.x - cameraPos.x;
        double d1 = inner.y - cameraPos.y + (double)((1.0F - (1.0F - var4) * (1.0F - var4) * (1.0F - var4)) * rise);
        double deltaZ = inner.z - cameraPos.z;
        float f = (float)Math.toRadians((double)(20.0F + 55.0F * Math.min(var4 * 2.0F, 1.0F)));
        float f1 = MathHelper.sin((double)(var4 % 1.0F * 12.56F)) * 0.08F;
        matrixStack.push();
        matrixStack.translate(deltaX, d1, deltaZ);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-inner.bodyYaw + var4 * 40.0F));
        matrixStack.translate(0.0F, 1.35F, -0.12F);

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
                buffer.vertex(matrixStack.peek().getPositionMatrix(), 0.0F, f6 * 0.35F, 0.0F).color(var8, var9, var10, var11);
                buffer.vertex(matrixStack.peek().getPositionMatrix(), f2, f6, f3).color(var8, var9, var10, j);
                buffer.vertex(matrixStack.peek().getPositionMatrix(), f4, f7, f5).color(var8, var9, var10, j);
                buffer.vertex(matrixStack.peek().getPositionMatrix(), 0.0F, f7 * 0.35F, 0.0F).color(var8, var9, var10, var11);
            }

            float[] afloat2 = FLOAT_VALUES_3[0];
            float[] afloat3 = FLOAT_VALUES_3[FLOAT_VALUES_3.length - 1];
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            float f11 = (float)b0 * afloat2[0] * MathHelper.cos((double)(f + f1));
            float f12 = -afloat2[0] * MathHelper.sin((double)(f + f1));
            float f14 = (float)b0 * afloat3[0] * MathHelper.cos((double)(f + f1));
            float f16 = -afloat3[0] * MathHelper.sin((double)(f + f1));
            buffer2.vertex(positionMatrix, f11, afloat2[1], f12).color(var8, var9, var10, var11);

            for (int l = 1; l < FLOAT_VALUES_3.length; l++) {
                float[] afloat4 = FLOAT_VALUES_3[l];
                float f20 = (float)b0 * afloat4[0] * MathHelper.cos((double)(f + f1));
                float f8 = -afloat4[0] * MathHelper.sin((double)(f + f1));
                buffer2.vertex(positionMatrix, f20, afloat4[1], f8).color(var8, var9, var10, var11);
                buffer2.vertex(positionMatrix, f20, afloat4[1], f8).color(var8, var9, var10, var11);
            }

            buffer2.vertex(positionMatrix, f14, afloat3[1], f16).color(var8, var9, var10, var11);
        }

        matrixStack.pop();
        matrixStack.push();
        matrixStack.translate(deltaX, d1 + 2.15F + (double)(MathHelper.sin((double)(var4 * 6.28F)) * 0.05F), deltaZ);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(var4 * 120.0F));
        Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
        byte b1 = 40;
        float f9 = 0.32F;
        float f10 = 0.06F;

        for (int k = 0; k < b1; k++) {
            float f13 = (float)((double)k / (double)b1 * Math.PI * 2.0);
            float f15 = (float)((double)(k + 1) / (double)b1 * Math.PI * 2.0);
            float cos = MathHelper.cos((double)f13);
            float sin = MathHelper.sin((double)f13);
            float cos2 = MathHelper.cos((double)f15);
            float sin2 = MathHelper.sin((double)f15);
            buffer.vertex(positionMatrix, cos * (f9 - f10), 0.0F, sin * (f9 - f10)).color(var8, var9, var10, 0);
            buffer.vertex(positionMatrix, cos * f9, 0.0F, sin * f9).color(var8, var9, var10, var11);
            buffer.vertex(positionMatrix, cos2 * f9, 0.0F, sin2 * f9).color(var8, var9, var10, var11);
            buffer.vertex(positionMatrix, cos2 * (f9 - f10), 0.0F, sin2 * (f9 - f10)).color(var8, var9, var10, 0);
        }

        matrixStack.pop();
    }

    private static void putGlowQuad(VertexConsumer buffer, Matrix4f glowMatrix, int var2, int var3, int var4, int var5, float var6) {
        if (var5 > 0) {
            buffer.vertex(glowMatrix, -var6, -var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(0.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            buffer.vertex(glowMatrix, var6, -var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(1.0F, 1.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            buffer.vertex(glowMatrix, var6, var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(1.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
            buffer.vertex(glowMatrix, -var6, var6, 0.0F)
                .color(var2, var3, var4, var5)
                .texture(0.0F, 0.0F)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(15728880)
                .normal(0.0F, 0.0F, 1.0F);
        }
    }

    private static float corner(float[] var0, int var1, int var2) {
        return (var1 >> var2 & 1) == 0 ? var0[var2] : var0[var2 + 3];
    }

    private static void drawCubeEdges(VertexConsumer buffer, Matrix4f partMatrice, float[] var2, int var3, int var4, int var5, int var6) {
        for (int[] aint : INT_VALUES) {
            for (int i : aint) {
                buffer.vertex(partMatrice, corner(var2, i, 0), corner(var2, i, 1), corner(var2, i, 2)).color(var3, var4, var5, var6);
            }
        }
    }

    private static void drawCubeFaces(VertexConsumer buffer, Matrix4f partMatrice, float[] var2, int var3, int var4, int var5, int var6) {
        for (int[] aint : INT_VALUES_2) {
            buffer.vertex(partMatrice, corner(var2, aint[0], 0), corner(var2, aint[0], 1), corner(var2, aint[0], 2)).color(var3, var4, var5, var6);
            buffer.vertex(partMatrice, corner(var2, aint[1], 0), corner(var2, aint[1], 1), corner(var2, aint[1], 2)).color(var3, var4, var5, var6);
        }
    }

    public void spawn(Entity entity) {
        if (entity != null) {
            VisualParticles.Inner_pr inner = new VisualParticles.Inner_pr(entity.getEntityPos(), entity.getYaw());
            if (entity instanceof LivingEntity living) {
                inner.bodyYaw = living.getBodyYaw();
                inner.headYawDeg = MathHelper.clamp(
                    MathHelper.wrapDegrees(living.getHeadYaw() - living.getBodyYaw()), -75.0F, 75.0F
                );
                float animationProgress = living.limbAnimator.getAnimationProgress();
                float speed = Math.min(living.limbAnimator.getSpeed(), 1.0F);
                inner.partPitchDeg[0] = living.getPitch();
                inner.partPitchDeg[2] = (float)Math.toDegrees(
                    (double)(MathHelper.cos((double)(animationProgress * 0.6662F + (float) Math.PI)) * 2.0F * speed * 0.5F)
                );
                inner.partPitchDeg[3] = (float)Math.toDegrees((double)(MathHelper.cos((double)(animationProgress * 0.6662F)) * 2.0F * speed * 0.5F));
                inner.partPitchDeg[4] = (float)Math.toDegrees((double)(MathHelper.cos((double)(animationProgress * 0.6662F)) * 1.4F * speed));
                inner.partPitchDeg[5] = (float)Math.toDegrees(
                    (double)(MathHelper.cos((double)(animationProgress * 0.6662F + (float) Math.PI)) * 1.4F * speed)
                );
            } else {
                inner.bodyYaw = entity.getYaw();
            }

            this.list.add(inner);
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

        public Inner_pr(Vec3d entityPos, float bodyYaw) {
            this.x = entityPos.x;
            this.y = entityPos.y;
            this.z = entityPos.z;
            this.bodyYaw = bodyYaw;
            this.start = System.currentTimeMillis();

            for (int i = 0; i < VisualParticles.INT_VALUE; i++) {
                this.partMatrices[i] = new Matrix4f();
            }
        }
    }
}
