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
    private long lastTime;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private double doubleValue;

    public void renderOrbitRing(
        MatrixStack matrixStack,
        Immediate consumers,
        LivingEntity target,
        float donutRadius,
        float donutSpeed,
        float donutThickness,
        float donutTilt,
        int primaryColor,
        int primaryColor2,
        float alpha,
        float tickDelta,
        boolean glowThroughWalls
    ) {
        long now = Util.getMeasuringTimeMs();
        if (this.lastTime != 0L) {
            float f = Math.clamp((float)(now - this.lastTime) / 1000.0F, 0.0F, 0.08F) * donutSpeed;
            this.floatValue = (this.floatValue + f * 2.4F) % (float) (Math.PI * 2);
            this.floatValue2 = (this.floatValue2 + f * 3.4F) % (float) (Math.PI * 2);
            this.floatValue3 = (this.floatValue3 + f * 1.35F) % (float) (Math.PI * 2);
            this.doubleValue += (double)f;
        }

        this.lastTime = now;
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        this.glowSprites.camera(camera);
        Vec3d vec = target.getLerpedPos(tickDelta).subtract(camera.getCameraPos());
        float height = Math.max(0.2F, target.getHeight());
        float clamped = MathHelper.clamp(target.getWidth() / 0.6F, 0.45F, 4.0F);
        float f3 = 0.72F * donutRadius * clamped;
        float f4 = Math.min(height * 0.1F, 0.028F * donutThickness * (float)Math.sqrt((double)clamped));
        float f5 = Math.min(f3 * (float)Math.tan(Math.toRadians((double)donutTilt)), height * 0.3F);
        float x = (float)vec.x;
        float y = (float)vec.y;
        float z = (float)vec.z;
        float f9 = y + orbitHeight(this.floatValue, height);
        float sin = MathHelper.sin((double)this.floatValue);
        float f11 = -height * 0.3F * sin * Math.abs(sin);
        VertexConsumer buffer = consumers.getBuffer(GlowSprites.layer(glowThroughWalls));
        Matrix4f positionMatrix = matrixStack.peek().getPositionMatrix();
        this.glowSprites.clear();

        for (int j = 0; j < 96; j++) {
            float f12 = (float)j * (float) (Math.PI * 2) / 96.0F;
            float f13 = (float)(j + 1) * (float) (Math.PI * 2) / 96.0F;
            float f14 = 0.5F + 0.5F * MathHelper.cos((double)(f12 - this.floatValue2));
            int color = GlowSprites.mix(primaryColor2, primaryColor, f14) | 0xFF000000;
            float f15 = x + f3 * MathHelper.cos((double)f12);
            float f16 = f9 + f5 * MathHelper.sin((double)(f12 + this.floatValue3));
            float f17 = z + f3 * MathHelper.sin((double)f12);
            float f18 = x + f3 * MathHelper.cos((double)f13);
            float f19 = f9 + f5 * MathHelper.sin((double)(f13 + this.floatValue3));
            float f20 = z + f3 * MathHelper.sin((double)f13);
            int l = GlowSprites.withAlpha(color, alpha * 0.34F * Math.abs(sin));
            int i1 = GlowSprites.withAlpha(color, 0.0F);
            buffer.vertex(positionMatrix, f15, f16, f17).texture(0.5F, 0.5F).color(l);
            buffer.vertex(positionMatrix, f18, f19, f20).texture(0.5F, 0.5F).color(l);
            buffer.vertex(positionMatrix, f18, f19 + f11, f20).texture(0.5F, 0.5F).color(i1);
            buffer.vertex(positionMatrix, f15, f16 + f11, f17).texture(0.5F, 0.5F).color(i1);
            this.glowSprites.add(f15, f16, f17, f4 * (0.9F + 0.3F * f14), GlowSprites.withAlpha(color, alpha * (0.75F + 0.25F * f14)));
        }

        this.glowSprites.glow(buffer, positionMatrix, true, 1.4F, 1.0F);

        for (int j1 = 0; j1 < 36; j1++) {
            double d0 = this.doubleValue / 0.8F + (double)hash(j1, 0L);
            long k1 = (long)d0;
            float f21 = (float)(d0 - (double)k1);
            float f22 = f21 * 0.8F;
            float f23 = hash(j1, k1 + 1L) * (float) (Math.PI * 2);
            float f24 = f3 * (1.0F + 0.22F * hash(j1, k1 + 2L) * f21);
            float f25 = y + orbitHeight(this.floatValue - f22 * 2.4F, height) + f5 * MathHelper.sin((double)(f23 + this.floatValue3)) - f22 * f22 * 0.35F;
            if (!(f25 < y)) {
                float f26 = (1.0F - f21) * Math.min(1.0F, f21 * 6.0F);
                int color = GlowSprites.mix(primaryColor, primaryColor2, hash(j1, k1 + 3L)) | 0xFF000000;
                this.glowSprites
                    .orb(
                        buffer,
                        positionMatrix,
                        x + f24 * MathHelper.cos((double)f23),
                        f25,
                        z + f24 * MathHelper.sin((double)f23),
                        f4 * (0.55F + 0.45F * hash(j1, k1 + 4L)) * (1.0F - 0.5F * f21),
                        GlowSprites.withAlpha(color, alpha * f26),
                        0.5F
                    );
            }
        }
    }

    private static float hash(int var0, long var1) {
        long i = (long)var0 * -7046029254386353131L ^ var1 * -4417276706812531889L;
        i ^= i >>> 29;
        i *= -4658895280553007687L;
        return (float)(i >>> 40) / 1.6777216E7F;
    }

    private static float orbitHeight(float var0, float height) {
        return height * (0.52F - 0.46F * MathHelper.cos((double)var0));
    }
}
