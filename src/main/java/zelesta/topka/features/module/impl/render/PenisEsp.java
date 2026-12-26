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
    private static final int INT_VALUE_154 = 24;
    private static final int INT_VALUE_155 = 20;
    private static final float[] FLOAT_VALUES_8 = new float[]{0.0F, 0.45F, 0.72F, 0.8F, 0.86F, 0.92F, 1.0F};
    private static final float[] FLOAT_VALUES_9 = new float[]{1.0F, 0.9F, 0.82F, 0.88F, 1.13F, 0.9F, 0.0F};
    private static final float FLOAT_VALUE_111 = -0.35F;
    private static final float FLOAT_VALUE_112 = 0.82F;
    private static final float FLOAT_VALUE_113 = 0.45F;
    private static final float FLOAT_VALUE_114 = 0.55F;
    private static final float FLOAT_VALUE_115 = 0.12F;
    private static final float FLOAT_VALUE_116 = -0.55F;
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
    private static final RenderPipeline RENDER_PIPELINE_25 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "penisesp"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(true)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderPipeline RENDER_PIPELINE_26 = RenderPipelines.register(
        RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "penisesp_seethrough"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.TRANSLUCENT)
            .build()
    );
    private static final RenderLayer RENDER_LAYER_20 = RenderLayer.of(
        "penisesp", RenderSetup.builder(RENDER_PIPELINE_25).expectedBufferSize(1048576).build()
    );
    private static final RenderLayer RENDER_LAYER_21 = RenderLayer.of(
        "penisesp_seethrough", RenderSetup.builder(RENDER_PIPELINE_26).expectedBufferSize(1048576).build()
    );
    private final BufferAllocator bufferAllocator35 = new BufferAllocator(1048576);
    private final float[] floatValues14 = new float[24];
    private final float[] floatValues15 = new float[24];
    private final float[] floatValues16 = new float[24];
    private final float[] floatValues17 = new float[24];
    private final float[] floatValues18 = new float[24];
    private final float[] floatValues19 = new float[24];
    private final float[] floatValues20 = new float[24];
    private final float[] floatValues21 = new float[24];
    private final float[] floatValues22 = new float[24];
    private final int[] intValues6 = new int[24];
    private final float[] floatValues23 = new float[20];
    private final float[] floatValues24 = new float[20];

    public static PenisEsp get() {
        return Modules.get(PenisEsp.class);
    }

    private void renderModel(
        VertexConsumer buffer,
        Matrix4f positionMatrix,
        PlayerEntity player,
        float deltaX,
        float var5,
        float deltaZ,
        float tickDelta,
        long now,
        int var10,
        int detail,
        int var12,
        boolean var13
    ) {
        float f = (player == mc.player ? this.ownLength : (var13 ? this.friendsLength : this.enemiesLength)).getValue();
        float girth = this.girth.getValue();
        float balls = this.balls.getValue();
        float bodyYaw = (float)Math.toRadians((double)MathHelper.lerpAngleDegrees(tickDelta, player.lastBodyYaw, player.bodyYaw));
        float f4 = -MathHelper.sin((double)bodyYaw);
        float cos = MathHelper.cos((double)bodyYaw);
        float f6 = -cos;
        float f7 = deltaX + f4 * 0.06F;
        float f8 = var5 + player.getHeight() * 0.46F - (player.isSneaking() ? 0.18F : 0.0F);
        float f9 = deltaZ + cos * 0.06F;
        float f10 = balls * 1.25F;
        float f11 = balls * 0.45F;
        float f12 = balls * 0.55F;
        int shaftColor = this.shaftColor.getValue();
        this.drawSphere(buffer, positionMatrix, f7 - f6 * f10 + f4 * f11, f8 - f12, f9 - f4 * f10 + cos * f11, balls, detail, shaftColor, var12);
        this.drawSphere(buffer, positionMatrix, f7 + f6 * f10 + f4 * f11, f8 - f12, f9 + f4 * f10 + cos * f11, balls, detail, shaftColor, var12);
        float f13 = f / (float)(var10 - 1);
        float f14 = (float)player.getId() * 1.7F;
        float sin = MathHelper.sin((double)((float)now * 0.0016F + f14));
        float f16 = f7 + f4 * balls * 0.35F;
        float f17 = f8 + balls * 0.5F;
        float f18 = f9 + cos * balls * 0.35F;
        float f19 = f6;
        float f20 = f4;

        for (int j = 0; j < var10; j++) {
            float f21 = (float)j / (float)(var10 - 1);
            float f22 = bodyYaw + (float)Math.toRadians((double)(this.sway.getValue() * sin * 0.6F)) * f21;
            float f23 = (float)Math.toRadians((double)(this.angle.getValue() - this.droop.getValue() * (float)Math.pow((double)f21, 1.25)))
                + (float)Math.toRadians((double)(this.sway.getValue() * 0.35F)) * sin * f21;
            float f24 = -MathHelper.sin((double)f22) * MathHelper.cos((double)f23);
            float sin2 = MathHelper.sin((double)f23);
            float f26 = MathHelper.cos((double)f22) * MathHelper.cos((double)f23);
            this.floatValues14[j] = f16;
            this.floatValues15[j] = f17;
            this.floatValues16[j] = f18;
            float f27 = -f24;
            float length = (float)Math.sqrt((double)(f26 * f26 + f27 * f27));
            if (length > 0.02F) {
                f19 = f26 / length;
                f20 = f27 / length;
            }

            this.floatValues17[j] = f19;
            this.floatValues18[j] = f20;
            this.floatValues19[j] = sin2 * f20;
            this.floatValues20[j] = f26 * f19 - f24 * f20;
            this.floatValues21[j] = -sin2 * f19;
            this.floatValues22[j] = girth * profileRadius(f21);
            this.intValues6[j] = lerpColor(shaftColor, this.tipColor.getValue(), smoothStep(0.5F, 0.95F, f21));
            f16 += f24 * f13;
            f17 += sin2 * f13;
            f18 += f26 * f13;
        }

        for (int k = 0; k < var10 - 1; k++) {
            for (int l = 0; l < detail; l++) {
                int i1 = (l + 1) % detail;
                this.putShaftVertex(buffer, positionMatrix, k, l, var12);
                this.putShaftVertex(buffer, positionMatrix, k + 1, l, var12);
                this.putShaftVertex(buffer, positionMatrix, k + 1, i1, var12);
                this.putShaftVertex(buffer, positionMatrix, k, l, var12);
                this.putShaftVertex(buffer, positionMatrix, k + 1, i1, var12);
                this.putShaftVertex(buffer, positionMatrix, k, i1, var12);
            }
        }
    }

    private void drawSphere(VertexConsumer buffer, Matrix4f positionMatrix, float var3, float var4, float var5, float balls, int detail, int shaftColor, int var9) {
        int halfDetail = Math.max(4, detail / 2);

        for (int j = 0; j < halfDetail; j++) {
            float f = (float) Math.PI * (float)j / (float)halfDetail;
            float f1 = (float) Math.PI * (float)(j + 1) / (float)halfDetail;
            float sin = MathHelper.sin((double)f);
            float sin2 = MathHelper.sin((double)f1);

            for (int k = 0; k < detail; k++) {
                int l = (k + 1) % detail;
                if (j == 0) {
                    this.putSphereVertex(buffer, positionMatrix, var3, var4, var5, balls, sin2, f1, l, shaftColor, var9);
                    this.putSphereVertex(buffer, positionMatrix, var3, var4, var5, balls, sin2, f1, k, shaftColor, var9);
                    this.putShadedVertex(buffer, positionMatrix, var3, var4 + balls, var5, shaftColor, 0.0F, 1.0F, 0.0F, var9);
                } else if (j == halfDetail - 1) {
                    this.putSphereVertex(buffer, positionMatrix, var3, var4, var5, balls, sin, f, k, shaftColor, var9);
                    this.putSphereVertex(buffer, positionMatrix, var3, var4, var5, balls, sin, f, l, shaftColor, var9);
                    this.putShadedVertex(buffer, positionMatrix, var3, var4 - balls, var5, shaftColor, 0.0F, -1.0F, 0.0F, var9);
                } else {
                    this.putSphereVertex(buffer, positionMatrix, var3, var4, var5, balls, sin, f, k, shaftColor, var9);
                    this.putSphereVertex(buffer, positionMatrix, var3, var4, var5, balls, sin, f, l, shaftColor, var9);
                    this.putSphereVertex(buffer, positionMatrix, var3, var4, var5, balls, sin2, f1, l, shaftColor, var9);
                    this.putSphereVertex(buffer, positionMatrix, var3, var4, var5, balls, sin, f, k, shaftColor, var9);
                    this.putSphereVertex(buffer, positionMatrix, var3, var4, var5, balls, sin2, f1, l, shaftColor, var9);
                    this.putSphereVertex(buffer, positionMatrix, var3, var4, var5, balls, sin2, f1, k, shaftColor, var9);
                }
            }
        }
    }

    private static float profileRadius(float var0) {
        int i = 1;

        while (i < FLOAT_VALUES_8.length - 1 && FLOAT_VALUES_8[i] < var0) {
            i++;
        }

        float f = FLOAT_VALUES_8[i] - FLOAT_VALUES_8[i - 1];
        float f1 = f <= 0.0F ? 1.0F : (var0 - FLOAT_VALUES_8[i - 1]) / f;
        float f2 = f1 * f1 * (3.0F - 2.0F * f1);
        return FLOAT_VALUES_9[i - 1] + (FLOAT_VALUES_9[i] - FLOAT_VALUES_9[i - 1]) * f2;
    }

    private static float smoothStep(float var0, float var1, float var2) {
        float clamped = MathHelper.clamp((var2 - var0) / (var1 - var0), 0.0F, 1.0F);
        return clamped * clamped * (3.0F - 2.0F * clamped);
    }

    private static int lerpColor(int shaftColor, int tipColor, float var2) {
        int i = (int)((float)(shaftColor >> 16 & 0xFF) + (float)((tipColor >> 16 & 0xFF) - (shaftColor >> 16 & 0xFF)) * var2);
        int j = (int)((float)(shaftColor >> 8 & 0xFF) + (float)((tipColor >> 8 & 0xFF) - (shaftColor >> 8 & 0xFF)) * var2);
        int k = (int)((float)(shaftColor & 0xFF) + (float)((tipColor & 0xFF) - (shaftColor & 0xFF)) * var2);
        return 0xFF000000 | i << 16 | j << 8 | k;
    }

    private void putShaftVertex(VertexConsumer buffer, Matrix4f positionMatrix, int var3, int var4, int var5) {
        float f = this.floatValues23[var4];
        float f1 = this.floatValues24[var4];
        float f2 = this.floatValues17[var3] * f + this.floatValues19[var3] * f1;
        float cos = this.floatValues20[var3] * f1;
        float f4 = this.floatValues18[var3] * f + this.floatValues21[var3] * f1;
        float f5 = this.floatValues22[var3];
        this.putShadedVertex(
            buffer,
            positionMatrix,
            this.floatValues14[var3] + f2 * f5,
            this.floatValues15[var3] + cos * f5,
            this.floatValues16[var3] + f4 * f5,
            this.intValues6[var3],
            f2,
            cos,
            f4,
            var5
        );
    }

    private void putShadedVertex(VertexConsumer buffer, Matrix4f positionMatrix, float var3, float var4, float var5, int shaftColor, float var7, float cos, float var9, int var10) {
        float f = 0.4F
            + 0.55F * Math.max(0.0F, var7 * -0.35F + cos * 0.82F + var9 * 0.45F)
            + 0.2F * Math.max(0.0F, var7 * 0.55F + cos * 0.12F + var9 * -0.55F);
        if (f > 1.0F) {
            f = 1.0F;
        }

        buffer.vertex(positionMatrix, var3, var4, var5)
            .color((int)((float)(shaftColor >> 16 & 0xFF) * f), (int)((float)(shaftColor >> 8 & 0xFF) * f), (int)((float)(shaftColor & 0xFF) * f), var10);
    }

    private void putSphereVertex(
        VertexConsumer buffer, Matrix4f positionMatrix, float var3, float var4, float var5, float balls, float sin, float var8, int var9, int shaftColor, int var11
    ) {
        float f = this.floatValues23[var9] * sin;
        float cos = MathHelper.cos((double)var8);
        float f2 = this.floatValues24[var9] * sin;
        this.putShadedVertex(buffer, positionMatrix, var3 + f * balls, var4 + cos * balls, var5 + f2 * balls, shaftColor, f, cos, f2, var11);
    }

    @Subscribe
    public void onRender(RenderEvent renderEvent) {
        if (mc.player != null && mc.world != null) {
            int detail = Math.min(20, Math.max(6, this.detail.getValue().intValue()));
            int j = Math.min(24, detail + 4);
            float tickDelta = renderEvent.getTickDelta();
            long now = System.currentTimeMillis();
            int l = (int)(this.opacity.getValue() * 2.55F);

            for (int i1 = 0; i1 < detail; i1++) {
                float f1 = (float)((Math.PI * 2) * (double)i1 / (double)detail);
                this.floatValues23[i1] = MathHelper.cos((double)f1);
                this.floatValues24[i1] = MathHelper.sin((double)f1);
            }

            Matrix4f positionMatrix = renderEvent.getMatrixStack().peek().getPositionMatrix();
            Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
            Immediate consumers = VertexConsumerProvider.immediate(this.bufferAllocator35);
            VertexConsumer buffer = consumers.getBuffer(this.throughWalls.getValue() ? RENDER_LAYER_21 : RENDER_LAYER_20);

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player.isAlive() && !player.isInvisible() && (player != mc.player || this.showSelf.getValue())) {
                    boolean flag = player != mc.player && Client.get().friendManager().isFriend(player.getNameForScoreboard());
                    if (!flag || this.friends.getValue()) {
                        float deltaX = (float)(MathHelper.lerp((double)tickDelta, player.lastRenderX, player.getX()) - cameraPos.x);
                        float f3 = (float)(
                            Speed.tpAuraRenderY(player, MathHelper.lerp((double)tickDelta, player.lastRenderY, player.getY()))
                                - cameraPos.y
                        );
                        float deltaZ = (float)(MathHelper.lerp((double)tickDelta, player.lastRenderZ, player.getZ()) - cameraPos.z);
                        float range = this.range.getValue();
                        if (!(deltaX * deltaX + f3 * f3 + deltaZ * deltaZ > range * range)) {
                            this.renderModel(buffer, positionMatrix, player, deltaX, f3, deltaZ, tickDelta, now, j, detail, l, flag);
                        }
                    }
                }
            }

            consumers.draw();
        }
    }
}
