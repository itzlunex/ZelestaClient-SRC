package zelesta.topka.features.module.impl.render.targetesp;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.joml.Matrix4f;
import zelesta.topka.other.utils.render.GlowSprites;

@Environment(EnvType.CLIENT)
public final class OrbitRingRenderer {
    private static final int INT_VALUE = 96;
    private static final int INT_VALUE_2 = 36;
    private static final float FLOAT_VALUE = 2.4F;
    private static final float FLOAT_VALUE_2 = 0.8F;
    private final GlowSprites glowSprites = new GlowSprites();
    private long longValue;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private double doubleValue;

    public void renderOrbitRing(
        MatrixStack var1,
        Immediate var2,
        LivingEntity var3,
        float var4,
        float var5,
        float var6,
        float var7,
        int var8,
        int var9,
        float var10,
        float var11,
        boolean var12
    ) {
        long i = Util.getMeasuringTimeMs();
        if (this.longValue != 0L) {
            float f = Math.clamp((float)(i - this.longValue) / 1000.0F, 0.0F, 0.08F) * var5;
            this.floatValue = (this.floatValue + f * 2.4F) % (float) (Math.PI * 2);
            this.floatValue2 = (this.floatValue2 + f * 3.4F) % (float) (Math.PI * 2);
            this.floatValue3 = (this.floatValue3 + f * 1.35F) % (float) (Math.PI * 2);
            this.doubleValue += (double)f;
        }

        this.longValue = i;
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        this.glowSprites.camera(camera);
        Vec3d vec3d = var3.getLerpedPos(var11).subtract(camera.getCameraPos());
        float f1 = Math.max(0.2F, var3.getHeight());
        float f2 = MathHelper.clamp(var3.getWidth() / 0.6F, 0.45F, 4.0F);
        float f3 = 0.72F * var4 * f2;
        float f4 = Math.min(f1 * 0.1F, 0.028F * var6 * (float)Math.sqrt((double)f2));
        float f5 = Math.min(f3 * (float)Math.tan(Math.toRadians((double)var7)), f1 * 0.3F);
        float f6 = (float)vec3d.x;
        float f7 = (float)vec3d.y;
        float f8 = (float)vec3d.z;
        float f9 = f7 + priv_vlz(this.floatValue, f1);
        float f10 = MathHelper.sin((double)this.floatValue);
        float f11 = -f1 * 0.3F * f10 * Math.abs(f10);
        VertexConsumer vertexconsumer = var2.getBuffer(GlowSprites.layer(var12));
        Matrix4f matrix4f = var1.peek().getPositionMatrix();
        this.glowSprites.clear();

        for (int j = 0; j < 96; j++) {
            float f12 = (float)j * (float) (Math.PI * 2) / 96.0F;
            float f13 = (float)(j + 1) * (float) (Math.PI * 2) / 96.0F;
            float f14 = 0.5F + 0.5F * MathHelper.cos((double)(f12 - this.floatValue2));
            int k = GlowSprites.mix(var9, var8, f14) | 0xFF000000;
            float f15 = f6 + f3 * MathHelper.cos((double)f12);
            float f16 = f9 + f5 * MathHelper.sin((double)(f12 + this.floatValue3));
            float f17 = f8 + f3 * MathHelper.sin((double)f12);
            float f18 = f6 + f3 * MathHelper.cos((double)f13);
            float f19 = f9 + f5 * MathHelper.sin((double)(f13 + this.floatValue3));
            float f20 = f8 + f3 * MathHelper.sin((double)f13);
            int l = GlowSprites.withAlpha(k, var10 * 0.34F * Math.abs(f10));
            int i1 = GlowSprites.withAlpha(k, 0.0F);
            vertexconsumer.vertex(matrix4f, f15, f16, f17).texture(0.5F, 0.5F).color(l);
            vertexconsumer.vertex(matrix4f, f18, f19, f20).texture(0.5F, 0.5F).color(l);
            vertexconsumer.vertex(matrix4f, f18, f19 + f11, f20).texture(0.5F, 0.5F).color(i1);
            vertexconsumer.vertex(matrix4f, f15, f16 + f11, f17).texture(0.5F, 0.5F).color(i1);
            this.glowSprites.add(f15, f16, f17, f4 * (0.9F + 0.3F * f14), GlowSprites.withAlpha(k, var10 * (0.75F + 0.25F * f14)));
        }

        this.glowSprites.glow(vertexconsumer, matrix4f, true, 1.4F, 1.0F);

        for (int j1 = 0; j1 < 36; j1++) {
            double d0 = this.doubleValue / 0.8F + (double)priv_olz(j1, 0L);
            long k1 = (long)d0;
            float f21 = (float)(d0 - (double)k1);
            float f22 = f21 * 0.8F;
            float f23 = priv_olz(j1, k1 + 1L) * (float) (Math.PI * 2);
            float f24 = f3 * (1.0F + 0.22F * priv_olz(j1, k1 + 2L) * f21);
            float f25 = f7 + priv_vlz(this.floatValue - f22 * 2.4F, f1) + f5 * MathHelper.sin((double)(f23 + this.floatValue3)) - f22 * f22 * 0.35F;
            if (!(f25 < f7)) {
                float f26 = (1.0F - f21) * Math.min(1.0F, f21 * 6.0F);
                int l1 = GlowSprites.mix(var8, var9, priv_olz(j1, k1 + 3L)) | 0xFF000000;
                this.glowSprites
                    .orb(
                        vertexconsumer,
                        matrix4f,
                        f6 + f24 * MathHelper.cos((double)f23),
                        f25,
                        f8 + f24 * MathHelper.sin((double)f23),
                        f4 * (0.55F + 0.45F * priv_olz(j1, k1 + 4L)) * (1.0F - 0.5F * f21),
                        GlowSprites.withAlpha(l1, var10 * f26),
                        0.5F
                    );
            }
        }
    }

    private static float priv_olz(int var0, long var1) {
        long i = (long)var0 * -7046029254386353131L ^ var1 * -4417276706812531889L;
        i ^= i >>> 29;
        i *= -4658895280553007687L;
        return (float)(i >>> 40) / 1.6777216E7F;
    }

    private static float priv_vlz(float var0, float var1) {
        return var1 * (0.52F - 0.46F * MathHelper.cos((double)var0));
    }
}
