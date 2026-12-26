package zelesta.topka.features.module.impl.render.targetesp;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Util;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import zelesta.topka.features.module.impl.render.TargetEsp;
import zelesta.topka.other.utils.render.ColorUtil;

@Environment(EnvType.CLIENT)
public final class GlowTargetRenderer {
    private static final Identifier GLOW = Identifier.of("client", "textures/visuals/targetesps/glow.png");
    private static final int INT_VALUE = 40;
    private static final int INT_VALUE_2 = 6;
    private static final float FLOAT_VALUE = (float) (Math.PI * 2);
    private static final Vector3f VECTOR3F = new Vector3f(0.35F, 1.0F, 0.25F).normalize();
    private static final RenderPipeline PIPELINE = createPipeline("crystal_esp", DepthTestFunction.LEQUAL_DEPTH_TEST);
    private static final RenderPipeline PIPELINE_2 = createPipeline("crystal_esp_through", DepthTestFunction.NO_DEPTH_TEST);
    private static final RenderLayer RENDER_LAYER = RenderLayer.of(
        "crystal_esp", RenderSetup.builder(PIPELINE).translucent().expectedBufferSize(65536).build()
    );
    private static final RenderLayer RENDER_LAYER_2 = RenderLayer.of(
        "crystal_esp_through", RenderSetup.builder(PIPELINE_2).translucent().expectedBufferSize(65536).build()
    );
    private final float[] floatValues = new float[40];
    private final float[] floatValues2 = new float[40];
    private final float[] floatValues3 = new float[40];
    private final float[] floatValues4 = new float[40];
    private final float[] floatValues5 = new float[40];
    private final float[] floatValues6 = new float[40];
    private final float[] floatValues7 = new float[40];
    private final float[] floatValues8 = new float[40];
    private final float[] floatValues9 = new float[120];
    private final Vector3f vector3f = new Vector3f();
    private final Vector3f vector3f2 = new Vector3f();
    private final Vector3f vector3f3 = new Vector3f();
    private final Vector3f vector3f4 = new Vector3f();
    private final Vector3f vector3f5 = new Vector3f();
    private final Vector3f[] vector3fs = new Vector3f[6];
    private final Vector3f vector3f6 = new Vector3f();
    private final Vector3f vector3f7 = new Vector3f();
    private final Vector3f vector3f8 = new Vector3f();
    private LivingEntity target;
    private int hurtTime;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private long lastTime;

    public GlowTargetRenderer() {
        for (int i = 0; i < 6; i++) {
            this.vector3fs[i] = new Vector3f();
        }

        for (int j = 0; j < 40; j++) {
            Random random = new Random((long)j * 7919L + 31L);
            this.floatValues[j] = random.nextFloat() * (float) (Math.PI * 2);
            this.floatValues2[j] = 0.05F + random.nextFloat() * 0.9F;
            this.floatValues3[j] = random.nextFloat();
            this.floatValues4[j] = (random.nextFloat() - 0.5F) * 1.4F;
            this.floatValues5[j] = (random.nextFloat() - 0.5F) * 1.2F;
            this.floatValues6[j] = (random.nextBoolean() ? 1.0F : -1.0F) * (0.6F + random.nextFloat() * 1.4F);
            this.floatValues7[j] = 0.75F + random.nextFloat() * 0.5F;
            this.floatValues8[j] = random.nextFloat() * (float) (Math.PI * 2);
        }
    }

    public void clear() {
        this.target = null;
        this.hurtTime = 0;
        this.floatValue = 0.0F;
        this.lastTime = 0L;
    }

    public void render(
        MatrixStack matrixStack,
        Immediate consumers,
        LivingEntity target,
        int crystalCount,
        float crystalSize,
        float crystalSpeed,
        float crystalSpread,
        boolean crystalThroughWalls,
        int from,
        int to,
        float alpha,
        float tickDelta
    ) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && target != null && !(alpha <= 0.001F)) {
            long now = Util.getMeasuringTimeMs();
            float clamped = this.lastTime == 0L ? 0.016F : MathHelper.clamp((float)(now - this.lastTime) / 1000.0F, 0.001F, 0.05F);
            this.lastTime = now;
            if (target != this.target) {
                this.target = target;
                this.hurtTime = target.hurtTime;
                this.floatValue = 0.0F;
            }

            if (target.hurtTime > this.hurtTime) {
                this.floatValue = 1.0F;
            }

            this.hurtTime = target.hurtTime;
            this.floatValue = this.floatValue * (float)Math.exp((double)(-clamped * 3.2F));
            this.floatValue2 = (this.floatValue2 + clamped * crystalSpeed * (0.55F + this.floatValue * 2.5F)) % 628.31854F;
            this.floatValue3 = (this.floatValue3 + clamped * crystalSpeed) % 3600.0F;
            Camera camera = client.gameRenderer.getCamera();
            Vec3d cameraPos = camera.getCameraPos();
            Vec3d lerpedPos = target.getLerpedPos(tickDelta);
            float height = Math.max(0.4F, target.getHeight());
            float f2 = target.getWidth() * 0.5F + 0.25F * crystalSpread;
            float deltaX = (float)(lerpedPos.x - cameraPos.x);
            float deltaY = (float)(lerpedPos.y - cameraPos.y);
            float deltaZ = (float)(lerpedPos.z - cameraPos.z);
            int crystalCount2 = MathHelper.clamp(crystalCount, 1, 40);
            float f6 = 0.2F * crystalSize * MathHelper.clamp((float)Math.sqrt((double)(height / 1.8F)), 0.6F, 1.6F);
            Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
            VertexConsumer buffer = consumers.getBuffer(crystalThroughWalls ? RENDER_LAYER_2 : RENDER_LAYER);

            for (int k = 0; k < crystalCount2; k++) {
                float f7 = this.floatValue2 + this.floatValues[k];
                float f8 = f2 * (1.0F + this.floatValues3[k] * 0.55F * crystalSpread) * (1.0F + this.floatValue * 0.7F * crystalSpread);
                float f9 = height * this.floatValues2[k] + MathHelper.sin((double)(this.floatValue3 * 1.6F + this.floatValues8[k])) * 0.06F;
                float cos = MathHelper.cos((double)f7);
                float sin = MathHelper.sin((double)f7);
                float f12 = deltaX + cos * f8;
                float f13 = deltaZ + sin * f8;
                float f14 = deltaY + f9;
                this.floatValues9[k * 3] = f12;
                this.floatValues9[k * 3 + 1] = f14;
                this.floatValues9[k * 3 + 2] = f13;
                this.vector3f.set(cos - sin * this.floatValues5[k], this.floatValues4[k], sin + cos * this.floatValues5[k]).normalize();
                this.vector3f2.set(this.vector3f.y, -this.vector3f.x, 0.0F);
                if (this.vector3f2.lengthSquared() < 1.0E-4F) {
                    this.vector3f2.set(1.0F, 0.0F, 0.0F);
                }

                this.vector3f2.normalize();
                this.vector3f.cross(this.vector3f2, this.vector3f3).normalize();
                float f15 = this.floatValue3 * this.floatValues6[k] * 1.8F + this.floatValues[k];
                float cos2 = MathHelper.cos((double)f15);
                float sin2 = MathHelper.sin((double)f15);
                float f18 = f6 * (1.0F - this.floatValue * 0.25F);
                float f19 = this.floatValues7[k] * f18;
                float f20 = 0.34F * f18;
                this.vector3f4.set(this.vector3f).mul(f19).add(f12, f14, f13);
                this.vector3f5.set(this.vector3f).mul(-f19 * 0.55F).add(f12, f14, f13);

                for (int l = 0; l < 6; l++) {
                    float f21 = (float)l * (float) (Math.PI * 2) / 6.0F;
                    float f22 = MathHelper.cos((double)f21) * cos2 - MathHelper.sin((double)f21) * sin2;
                    float f23 = MathHelper.sin((double)f21) * cos2 + MathHelper.cos((double)f21) * sin2;
                    this.vector3fs[l]
                        .set(this.vector3f2)
                        .mul(f22 * f20)
                        .add(this.vector3f3.x * f23 * f20, this.vector3f3.y * f23 * f20, this.vector3f3.z * f23 * f20)
                        .add(f12, f14, f13);
                }

                float f35 = (float)k / (float)crystalCount2;
                int i2 = ColorUtil.interpolateColor(from, to, f35 * 0.4F);
                int j2 = ColorUtil.interpolateColor(from, to, 0.5F + f35 * 0.3F);
                int k2 = ColorUtil.interpolateColor(from, to, 0.85F);
                float f24 = alpha * 0.88F;

                for (int i1 = 0; i1 < 6; i1++) {
                    Vector3f vector3f = this.vector3fs[i1];
                    Vector3f vector3f2 = this.vector3fs[(i1 + 1) % 6];
                    this.drawTriangle(buffer, positionMatrix, this.vector3f4, vector3f, vector3f2, i2, j2, f24);
                    this.drawTriangle(buffer, positionMatrix, this.vector3f5, vector3f2, vector3f, k2, j2, f24);
                }
            }

            float cos = (float)Math.cos(Math.toRadians((double)camera.getYaw()));
            float sin = (float)Math.sin(Math.toRadians((double)camera.getYaw()));
            float pitch = (float)Math.toRadians((double)camera.getPitch());
            float f28 = -sin * (float)Math.sin((double)pitch);
            float cos2 = (float)Math.cos((double)pitch);
            float f30 = cos * (float)Math.sin((double)pitch);
            VertexConsumer buffer2 = consumers.getBuffer(TargetEsp.ROMB_ESP.apply(GLOW));

            for (int j1 = 0; j1 < crystalCount2; j1++) {
                float f31 = this.floatValues9[j1 * 3];
                float f32 = this.floatValues9[j1 * 3 + 1];
                float f33 = this.floatValues9[j1 * 3 + 2];
                float f34 = 0.75F + 0.25F * MathHelper.sin((double)(this.floatValue3 * 4.0F + this.floatValues8[j1] * 3.0F));
                int k1 = ColorUtil.replAlpha(ColorUtil.interpolateColor(from, to, (float)j1 / (float)crystalCount2), alpha * 0.32F * f34);
                int l1 = ColorUtil.replAlpha(ColorUtil.interpolateColor(-1, from, 0.35F), alpha * 0.5F * f34);
                putQuad(buffer2, positionMatrix, f31, f32, f33, f6 * 1.7F, cos, sin, f28, cos2, f30, k1);
                putQuad(buffer2, positionMatrix, f31, f32, f33, f6 * 0.45F, cos, sin, f28, cos2, f30, l1);
            }
        }
    }

    private void drawTriangle(VertexConsumer buffer, Matrix4f positionMatrix, Vector3f vector3f, Vector3f vector3f2, Vector3f vector3f3, int var6, int var7, float var8) {
        vector3f2.sub(vector3f, this.vector3f6);
        vector3f3.sub(vector3f, this.vector3f7);
        this.vector3f6.cross(this.vector3f7, this.vector3f8);
        if (!(this.vector3f8.lengthSquared() < 1.0E-10F)) {
            this.vector3f8.normalize();
            float f = -(vector3f.x + vector3f2.x + vector3f3.x) / 3.0F;
            float f1 = -(vector3f.y + vector3f2.y + vector3f3.y) / 3.0F;
            float f2 = -(vector3f.z + vector3f2.z + vector3f3.z) / 3.0F;
            float length = (float)Math.sqrt((double)(f * f + f1 * f1 + f2 * f2));
            float f4 = length > 1.0E-4F ? Math.abs(this.vector3f8.x * f + this.vector3f8.y * f1 + this.vector3f8.z * f2) / length : 1.0F;
            float f5 = 0.5F + 0.5F * Math.abs(this.vector3f8.dot(VECTOR3F));
            float f6 = (1.0F - f4) * (1.0F - f4) * 0.75F;
            float f7 = (float)Math.pow((double)Math.abs(this.vector3f8.dot(VECTOR3F)), 12.0) * 0.6F;
            int i = shadeColor(var6, f5, f6 + f7, var8);
            int j = shadeColor(var7, f5 * 0.9F, f6, var8 * 0.92F);
            buffer.vertex(positionMatrix, vector3f.x, vector3f.y, vector3f.z).color(i);
            buffer.vertex(positionMatrix, vector3f2.x, vector3f2.y, vector3f2.z).color(j);
            buffer.vertex(positionMatrix, vector3f3.x, vector3f3.y, vector3f3.z).color(j);
        }
    }

    private static RenderPipeline createPipeline(String text, DepthTestFunction noDepthTest) {
        return RenderPipelines.register(
            RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
                .withLocation(Identifier.of("client", text))
                .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLES)
                .withCull(false)
                .withDepthTestFunction(noDepthTest)
                .withDepthWrite(false)
                .withBlend(BlendFunction.TRANSLUCENT)
                .build()
        );
    }

    private static void putQuad(
        VertexConsumer buffer, Matrix4f positionMatrix, float var2, float var3, float var4, float var5, float cos, float sin, float var8, float cos2, float var10, int var11
    ) {
        buffer.vertex(positionMatrix, var2 - cos * var5 - var8 * var5, var3 - cos2 * var5, var4 - sin * var5 - var10 * var5)
            .texture(0.0F, 0.0F)
            .color(var11);
        buffer.vertex(positionMatrix, var2 - cos * var5 + var8 * var5, var3 + cos2 * var5, var4 - sin * var5 + var10 * var5)
            .texture(0.0F, 1.0F)
            .color(var11);
        buffer.vertex(positionMatrix, var2 + cos * var5 + var8 * var5, var3 + cos2 * var5, var4 + sin * var5 + var10 * var5)
            .texture(1.0F, 1.0F)
            .color(var11);
        buffer.vertex(positionMatrix, var2 + cos * var5 - var8 * var5, var3 - cos2 * var5, var4 + sin * var5 - var10 * var5)
            .texture(1.0F, 0.0F)
            .color(var11);
    }

    private static int shadeColor(int var0, float var1, float var2, float var3) {
        float f = (float)(var0 >> 16 & 0xFF) / 255.0F * var1 + var2;
        float f1 = (float)(var0 >> 8 & 0xFF) / 255.0F * var1 + var2;
        float f2 = (float)(var0 & 0xFF) / 255.0F * var1 + var2;
        int i = (int)(MathHelper.clamp(f, 0.0F, 1.0F) * 255.0F);
        int j = (int)(MathHelper.clamp(f1, 0.0F, 1.0F) * 255.0F);
        int k = (int)(MathHelper.clamp(f2, 0.0F, 1.0F) * 255.0F);
        int l = (int)(MathHelper.clamp(var3, 0.0F, 1.0F) * 255.0F);
        return l << 24 | i << 16 | j << 8 | k;
    }
}
