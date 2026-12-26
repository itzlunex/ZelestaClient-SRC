package zelesta.topka.other.utils.render;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

@Environment(EnvType.CLIENT)
public final class PoseTransform {
    private static final float PI = (float) Math.PI;
    private static final long LONG_VALUE = 250000000L;
    private final float[] floatValues = new float[2];
    private final float[] floatValues2 = new float[2];
    private final float[] floatValues3 = new float[2];
    private final long[] longValues = new long[2];
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;
    private float floatValue6;
    private float pitch;
    private float deltaPitch;
    private float length;
    private long lastTime;

    public float shield(int var1) {
        return this.floatValues3[var1];
    }

    private static float frameDelta(long now, long lastTime) {
        return lastTime != 0L && now - lastTime <= 250000000L ? Math.min((float)(now - lastTime) / 1.0E9F * 30.0F, 3.0F) : 0.0F;
    }

    public void reset() {
        Arrays.fill(this.floatValues, 0.0F);
        Arrays.fill(this.floatValues2, 0.0F);
        Arrays.fill(this.floatValues3, 0.0F);
        Arrays.fill(this.longValues, 0L);
        this.floatValue = this.floatValue2 = this.floatValue3 = this.floatValue4 = this.floatValue5 = this.floatValue6 = this.deltaPitch = this.length = 0.0F;
        this.lastTime = 0L;
    }

    public void update(PlayerEntity player, int var2, float var3, boolean var4, boolean var5) {
        long now = System.nanoTime();
        if (now - this.lastTime > 1000000L) {
            float f = frameDelta(now, this.lastTime);
            this.lastTime = now;
            Vec3d velocity = player.getVelocity();
            this.length = (float)Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
            float y = (float)velocity.y;
            if (this.length > 0.08F && Math.abs(y) < 0.08F && player.isOnGround()) {
                this.floatValue = this.floatValue + this.length * f;
                this.floatValue2 += 0.1F * f;
            } else {
                this.floatValue2 -= 0.1F * f;
            }

            this.floatValue2 = MathHelper.clamp(this.floatValue2, 0.0F, 1.0F);
            this.floatValue4 = this.floatValue4 + (-y + MathHelper.sin((double)(this.floatValue5 * (float) Math.PI)) * 0.14F) * 0.27F * f;
            this.floatValue4 = this.floatValue4 - 0.1F * this.floatValue3 * f;
            this.floatValue4 = this.floatValue4 * (float)Math.pow(0.82F, (double)f);
            this.floatValue3 = this.floatValue3 + this.floatValue4 * f;
            this.floatValue5 = MathHelper.clamp(this.floatValue5 + (player.isSneaking() ? 0.1F : -0.1F) * f, 0.0F, 1.0F);
            this.floatValue6 += 0.04F * f;
            float pitch = player.getPitch();
            this.deltaPitch = f == 0.0F ? 0.0F : pitch - this.pitch;
            this.pitch = pitch;
        }

        float f3 = frameDelta(now, this.longValues[var2]);
        this.longValues[var2] = now;
        this.floatValues3[var2] = MathHelper.clamp(this.floatValues3[var2] + (var5 ? 0.07F : -0.07F) * f3, 0.0F, 1.0F);
        float f4 = -this.length * 22.0F * this.floatValue2
            - MathHelper.sin((double)(var3 * (float) Math.PI)) * 8.0F
            + this.floatValue3 * 3.0F
            + MathHelper.sin((double)(this.floatValue5 * (float) Math.PI)) * 0.3F
            + this.deltaPitch;
        if (var4) {
            f4 += 12.0F * MathHelper.sin((double)(this.floatValues3[var2] * (float) Math.PI));
        }

        this.floatValues[var2] = this.floatValues[var2] + f4 * 0.15F * f3;
        this.floatValues[var2] = this.floatValues[var2] - 0.04F * this.floatValues2[var2] * f3;
        this.floatValues[var2] = this.floatValues[var2] * (float)Math.pow(0.85F, (double)f3);
        this.floatValues2[var2] = this.floatValues2[var2] + this.floatValues[var2] * f3;
    }

    public void apply(MatrixStack matrices, int var2, int var3, float var4, boolean var5) {
        float f = (float)var2;
        matrices.translate(0.0F, -0.08F * this.floatValue5, 0.0F);
        rotate(matrices, RotationAxis.POSITIVE_X, 4.0F * MathHelper.sin((double)(this.floatValue5 * (float) Math.PI)), 0.0F);
        rotate(matrices, RotationAxis.POSITIVE_X, var4 * -0.03F + this.floatValues2[var3] * 0.1F, 0.0F);
        matrices.translate(0.0F, 0.01F * MathHelper.sin((double)this.floatValue6), 0.0F);
        rotate(matrices, RotationAxis.POSITIVE_X, 1.1F * f * MathHelper.cos((double)this.floatValue6), 0.3F * f);
        rotate(matrices, RotationAxis.POSITIVE_Y, 0.5F * MathHelper.sin((double)this.floatValue6), 0.3F * f);
        rotate(matrices, RotationAxis.POSITIVE_Z, 2.0F * MathHelper.sin((double)(this.floatValue6 * 0.3F)), 0.3F * f);
        float f1 = var5 ? 0.7F : 1.0F;
        rotate(matrices, RotationAxis.POSITIVE_X, 2.0F * this.floatValue3 * f1, 0.0F);
        matrices.translate(0.0F, 0.06F * this.floatValue3 * f1, 0.0F);
        float f2 = var2 > 0 ? this.floatValue : this.floatValue - 0.75F;
        rotate(matrices, RotationAxis.POSITIVE_X, 1.5F * MathHelper.sin((double)f2) * this.floatValue2, 0.0F);
        rotate(matrices, RotationAxis.POSITIVE_Y, -0.5F * MathHelper.cos((double)(this.floatValue * 1.5F)) * this.floatValue2 * f, 0.0F);
        rotate(matrices, RotationAxis.POSITIVE_Z, MathHelper.cos((double)(this.floatValue * 1.5F)) * this.floatValue2 * f, 0.0F);
    }

    public static void rotate(MatrixStack matrices, RotationAxis positiveX, float var2, float var3) {
        if (var2 != 0.0F) {
            matrices.multiply(positiveX.rotationDegrees(var2), var3, -0.4F, 0.0F);
        }
    }
}
