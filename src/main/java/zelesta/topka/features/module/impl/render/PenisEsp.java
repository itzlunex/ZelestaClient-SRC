package zelesta.topka.features.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.movement.Speed;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.RenderEvent;

@ModuleInfo(
    name = "PenisEsp",
    desc = "Custom player model",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class PenisEsp extends Module {
    private static final int INT_VALUE = 24;
    private static final int INT_VALUE_2 = 20;
    private static final float[] FLOAT_VALUES = new float[]{0.0F, 0.45F, 0.72F, 0.8F, 0.86F, 0.92F, 1.0F};
    private static final float[] FLOAT_VALUES_2 = new float[]{1.0F, 0.9F, 0.82F, 0.88F, 1.13F, 0.9F, 0.0F};
    private static final float FLOAT_VALUE = -0.35F;
    private static final float FLOAT_VALUE_2 = 0.82F;
    private static final float FLOAT_VALUE_3 = 0.45F;
    private static final float FLOAT_VALUE_4 = 0.55F;
    private static final float FLOAT_VALUE_5 = 0.12F;
    private static final float FLOAT_VALUE_6 = -0.55F;
    private final BooleanSetting showSelf = new BooleanSetting(this, "Show self", false);
    private final BooleanSetting friends = new BooleanSetting(this, "Friends", true);
    private final BooleanSetting throughWalls = new BooleanSetting(this, "Through walls", false);
    private final NumberSetting ownLength = new NumberSetting(this, "Own length", 0.9F, 0.2F, 2.0F, 0.05F);
    private final NumberSetting friendsLength = new NumberSetting(this, "Friends length", 1.4F, 0.2F, 2.0F, 0.05F);
    private final NumberSetting enemiesLength = new NumberSetting(this, "Enemies length", 0.5F, 0.2F, 2.0F, 0.05F);
    private final NumberSetting girth = new NumberSetting(this, "Girth", 0.11F, 0.05F, 0.22F, 0.005F);
    private final NumberSetting balls = new NumberSetting(this, "Balls", 0.115F, 0.05F, 0.2F, 0.005F);
    private final NumberSetting angle = new NumberSetting(this, "Angle", 10.0F, -60.0F, 40.0F, 1.0F);
    private final NumberSetting droop = new NumberSetting(this, "Droop", 55.0F, 0.0F, 90.0F, 1.0F);
    private final NumberSetting sway = new NumberSetting(this, "Sway", 6.0F, 0.0F, 20.0F, 0.5F);
    private final NumberSetting detail = new NumberSetting(this, "Detail", 10.0F, 6.0F, 16.0F, 1.0F);
    private final NumberSetting opacity = new NumberSetting(this, "Opacity", 100.0F, 30.0F, 100.0F, 1.0F);
    private final NumberSetting range = new NumberSetting(this, "Range", 64.0F, 16.0F, 128.0F, 1.0F);
    private final ColorSetting shaftColor = new ColorSetting(this, "Shaft color", -2053015);
    private final ColorSetting tipColor = new ColorSetting(this, "Tip color", -1021302);
    private static final RenderPipeline RENDER_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "penisesp"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_2 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "penisesp_seethrough"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "penisesp", RenderSetup.builder(RENDER_PIPELINE).expectedBufferSize(1048576).build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "penisesp_seethrough", RenderSetup.builder(RENDER_PIPELINE_2).expectedBufferSize(1048576).build()
    );
    private final BufferAllocator bufferAllocator = new BufferAllocator(1048576);
    private final float[] floatValues = new float[24];
    private final float[] floatValues2 = new float[24];
    private final float[] floatValues3 = new float[24];
    private final float[] floatValues4 = new float[24];
    private final float[] floatValues5 = new float[24];
    private final float[] floatValues6 = new float[24];
    private final float[] floatValues7 = new float[24];
    private final float[] floatValues8 = new float[24];
    private final float[] floatValues9 = new float[24];
    private final int[] intValues = new int[24];
    private final float[] floatValues10 = new float[20];
    private final float[] floatValues11 = new float[20];

    public static PenisEsp get() {
        return Modules.get(PenisEsp.class);
    }

    private void priv_ijf(
        VertexConsumer var1,
        Matrix4f var2,
        PlayerEntity var3,
        float var4,
        float var5,
        float var6,
        float var7,
        long var8,
        int var10,
        int var11,
        int var12,
        boolean var13
    ) {
        float f = (var3 == mc.player ? this.ownLength : (var13 ? this.friendsLength : this.enemiesLength)).getValue();
        float f1 = this.girth.getValue();
        float f2 = this.balls.getValue();
        float f3 = (float)Math.toRadians((double)MathHelper.lerpAngleDegrees(var7, var3.lastBodyYaw, var3.bodyYaw));
        float f4 = -MathHelper.sin((double)f3);
        float f5 = MathHelper.cos((double)f3);
        float f6 = -f5;
        float f7 = var4 + f4 * 0.06F;
        float f8 = var5 + var3.getHeight() * 0.46F - (var3.isSneaking() ? 0.18F : 0.0F);
        float f9 = var6 + f5 * 0.06F;
        float f10 = f2 * 1.25F;
        float f11 = f2 * 0.45F;
        float f12 = f2 * 0.55F;
        int i = this.shaftColor.getValue();
        this.priv_vjf(var1, var2, f7 - f6 * f10 + f4 * f11, f8 - f12, f9 - f4 * f10 + f5 * f11, f2, var11, i, var12);
        this.priv_vjf(var1, var2, f7 + f6 * f10 + f4 * f11, f8 - f12, f9 + f4 * f10 + f5 * f11, f2, var11, i, var12);
        float f13 = f / (float)(var10 - 1);
        float f14 = (float)var3.getId() * 1.7F;
        float f15 = MathHelper.sin((double)((float)var8 * 0.0016F + f14));
        float f16 = f7 + f4 * f2 * 0.35F;
        float f17 = f8 + f2 * 0.5F;
        float f18 = f9 + f5 * f2 * 0.35F;
        float f19 = f6;
        float f20 = f4;

        for (int j = 0; j < var10; j++) {
            float f21 = (float)j / (float)(var10 - 1);
            float f22 = f3 + (float)Math.toRadians((double)(this.sway.getValue() * f15 * 0.6F)) * f21;
            float f23 = (float)Math.toRadians((double)(this.angle.getValue() - this.droop.getValue() * (float)Math.pow((double)f21, 1.25)))
                + (float)Math.toRadians((double)(this.sway.getValue() * 0.35F)) * f15 * f21;
            float f24 = -MathHelper.sin((double)f22) * MathHelper.cos((double)f23);
            float f25 = MathHelper.sin((double)f23);
            float f26 = MathHelper.cos((double)f22) * MathHelper.cos((double)f23);
            this.floatValues[j] = f16;
            this.floatValues2[j] = f17;
            this.floatValues3[j] = f18;
            float f27 = -f24;
            float f28 = (float)Math.sqrt((double)(f26 * f26 + f27 * f27));
            if (f28 > 0.02F) {
                f19 = f26 / f28;
                f20 = f27 / f28;
            }

            this.floatValues4[j] = f19;
            this.floatValues5[j] = f20;
            this.floatValues6[j] = f25 * f20;
            this.floatValues7[j] = f26 * f19 - f24 * f20;
            this.floatValues8[j] = -f25 * f19;
            this.floatValues9[j] = f1 * priv_fjf(f21);
            this.intValues[j] = priv_pjf(i, this.tipColor.getValue(), priv_wjf(0.5F, 0.95F, f21));
            f16 += f24 * f13;
            f17 += f25 * f13;
            f18 += f26 * f13;
        }

        for (int k = 0; k < var10 - 1; k++) {
            for (int l = 0; l < var11; l++) {
                int i1 = (l + 1) % var11;
                this.priv_ujf(var1, var2, k, l, var12);
                this.priv_ujf(var1, var2, k + 1, l, var12);
                this.priv_ujf(var1, var2, k + 1, i1, var12);
                this.priv_ujf(var1, var2, k, l, var12);
                this.priv_ujf(var1, var2, k + 1, i1, var12);
                this.priv_ujf(var1, var2, k, i1, var12);
            }
        }
    }

    private void priv_vjf(VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, float var6, int var7, int var8, int var9) {
        int i = Math.max(4, var7 / 2);

        for (int j = 0; j < i; j++) {
            float f = (float) Math.PI * (float)j / (float)i;
            float f1 = (float) Math.PI * (float)(j + 1) / (float)i;
            float f2 = MathHelper.sin((double)f);
            float f3 = MathHelper.sin((double)f1);

            for (int k = 0; k < var7; k++) {
                int l = (k + 1) % var7;
                if (j == 0) {
                    this.priv_ojf(var1, var2, var3, var4, var5, var6, f3, f1, l, var8, var9);
                    this.priv_ojf(var1, var2, var3, var4, var5, var6, f3, f1, k, var8, var9);
                    this.priv_gjf(var1, var2, var3, var4 + var6, var5, var8, 0.0F, 1.0F, 0.0F, var9);
                } else if (j == i - 1) {
                    this.priv_ojf(var1, var2, var3, var4, var5, var6, f2, f, k, var8, var9);
                    this.priv_ojf(var1, var2, var3, var4, var5, var6, f2, f, l, var8, var9);
                    this.priv_gjf(var1, var2, var3, var4 - var6, var5, var8, 0.0F, -1.0F, 0.0F, var9);
                } else {
                    this.priv_ojf(var1, var2, var3, var4, var5, var6, f2, f, k, var8, var9);
                    this.priv_ojf(var1, var2, var3, var4, var5, var6, f2, f, l, var8, var9);
                    this.priv_ojf(var1, var2, var3, var4, var5, var6, f3, f1, l, var8, var9);
                    this.priv_ojf(var1, var2, var3, var4, var5, var6, f2, f, k, var8, var9);
                    this.priv_ojf(var1, var2, var3, var4, var5, var6, f3, f1, l, var8, var9);
                    this.priv_ojf(var1, var2, var3, var4, var5, var6, f3, f1, k, var8, var9);
                }
            }
        }
    }

    private static float priv_fjf(float var0) {
        int i = 1;

        while (i < FLOAT_VALUES.length - 1 && FLOAT_VALUES[i] < var0) {
            i++;
        }

        float f = FLOAT_VALUES[i] - FLOAT_VALUES[i - 1];
        float f1 = f <= 0.0F ? 1.0F : (var0 - FLOAT_VALUES[i - 1]) / f;
        float f2 = f1 * f1 * (3.0F - 2.0F * f1);
        return FLOAT_VALUES_2[i - 1] + (FLOAT_VALUES_2[i] - FLOAT_VALUES_2[i - 1]) * f2;
    }

    private static float priv_wjf(float var0, float var1, float var2) {
        float f = MathHelper.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return f * f * (3.0F - 2.0F * f);
    }

    private static int priv_pjf(int var0, int var1, float var2) {
        int i = (int)((float)(var0 >> 16 & 0xFF) + (float)((var1 >> 16 & 0xFF) - (var0 >> 16 & 0xFF)) * var2);
        int j = (int)((float)(var0 >> 8 & 0xFF) + (float)((var1 >> 8 & 0xFF) - (var0 >> 8 & 0xFF)) * var2);
        int k = (int)((float)(var0 & 0xFF) + (float)((var1 & 0xFF) - (var0 & 0xFF)) * var2);
        return 0xFF000000 | i << 16 | j << 8 | k;
    }

    private void priv_ujf(VertexConsumer var1, Matrix4f var2, int var3, int var4, int var5) {
        float f = this.floatValues10[var4];
        float f1 = this.floatValues11[var4];
        float f2 = this.floatValues4[var3] * f + this.floatValues6[var3] * f1;
        float f3 = this.floatValues7[var3] * f1;
        float f4 = this.floatValues5[var3] * f + this.floatValues8[var3] * f1;
        float f5 = this.floatValues9[var3];
        this.priv_gjf(
            var1,
            var2,
            this.floatValues[var3] + f2 * f5,
            this.floatValues2[var3] + f3 * f5,
            this.floatValues3[var3] + f4 * f5,
            this.intValues[var3],
            f2,
            f3,
            f4,
            var5
        );
    }

    private void priv_gjf(VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, int var6, float var7, float var8, float var9, int var10) {
        float f = 0.4F
            + 0.55F * Math.max(0.0F, var7 * -0.35F + var8 * 0.82F + var9 * 0.45F)
            + 0.2F * Math.max(0.0F, var7 * 0.55F + var8 * 0.12F + var9 * -0.55F);
        if (f > 1.0F) {
            f = 1.0F;
        }

        var1.vertex(var2, var3, var4, var5)
            .color((int)((float)(var6 >> 16 & 0xFF) * f), (int)((float)(var6 >> 8 & 0xFF) * f), (int)((float)(var6 & 0xFF) * f), var10);
    }

    private void priv_ojf(
        VertexConsumer var1, Matrix4f var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9, int var10, int var11
    ) {
        float f = this.floatValues10[var9] * var7;
        float f1 = MathHelper.cos((double)var8);
        float f2 = this.floatValues11[var9] * var7;
        this.priv_gjf(var1, var2, var3 + f * var6, var4 + f1 * var6, var5 + f2 * var6, var10, f, f1, f2, var11);
    }

    @Subscribe
    public void onRender(RenderEvent var1) {
        if (mc.player != null && mc.world != null) {
            int i = Math.min(20, Math.max(6, this.detail.getValue().intValue()));
            int j = Math.min(24, i + 4);
            float f = var1.getTickDelta();
            long k = System.currentTimeMillis();
            int l = (int)(this.opacity.getValue() * 2.55F);

            for (int i1 = 0; i1 < i; i1++) {
                float f1 = (float)((Math.PI * 2) * (double)i1 / (double)i);
                this.floatValues10[i1] = MathHelper.cos((double)f1);
                this.floatValues11[i1] = MathHelper.sin((double)f1);
            }

            Matrix4f matrix4f = var1.getMatrixStack().peek().getPositionMatrix();
            Vec3d vec3d = mc.gameRenderer.getCamera().getCameraPos();
            Immediate immediate = VertexConsumerProvider.immediate(this.bufferAllocator);
            VertexConsumer vertexconsumer = immediate.getBuffer(this.throughWalls.getValue() ? RENDER_LAYER_2 : RENDER_LAYER);

            for (PlayerEntity playerentity : mc.world.getPlayers()) {
                if (playerentity.isAlive() && !playerentity.isInvisible() && (playerentity != mc.player || this.showSelf.getValue())) {
                    boolean flag = playerentity != mc.player && Client.get().friendManager().isFriend(playerentity.getNameForScoreboard());
                    if (!flag || this.friends.getValue()) {
                        float f2 = (float)(MathHelper.lerp((double)f, playerentity.lastRenderX, playerentity.getX()) - vec3d.x);
                        float f3 = (float)(
                            Speed.tpAuraRenderY(playerentity, MathHelper.lerp((double)f, playerentity.lastRenderY, playerentity.getY()))
                                - vec3d.y
                        );
                        float f4 = (float)(MathHelper.lerp((double)f, playerentity.lastRenderZ, playerentity.getZ()) - vec3d.z);
                        float f5 = this.range.getValue();
                        if (!(f2 * f2 + f3 * f3 + f4 * f4 > f5 * f5)) {
                            this.priv_ijf(vertexconsumer, matrix4f, playerentity, f2, f3, f4, f, k, j, i, l, flag);
                        }
                    }
                }
            }

            immediate.draw();
        }
    }
}
