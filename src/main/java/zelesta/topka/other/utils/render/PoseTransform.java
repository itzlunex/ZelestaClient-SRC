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
    private static final float FLOAT_VALUE = (float) Math.PI;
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
    private float floatValue7;
    private float floatValue8;
    private float floatValue9;
    private long longValue;

    public float shield(int var1) {
        return this.floatValues3[var1];
    }

    private static float priv_dsa(long var0, long var2) {
        return var2 != 0L && var0 - var2 <= 250000000L ? Math.min((float)(var0 - var2) / 1.0E9F * 30.0F, 3.0F) : 0.0F;
    }

    public void reset() {
        Arrays.fill(this.floatValues, 0.0F);
        Arrays.fill(this.floatValues2, 0.0F);
        Arrays.fill(this.floatValues3, 0.0F);
        Arrays.fill(this.longValues, 0L);
        this.floatValue = this.floatValue2 = this.floatValue3 = this.floatValue4 = this.floatValue5 = this.floatValue6 = this.floatValue8 = this.floatValue9 = 0.0F;
        this.longValue = 0L;
    }

    public void update(PlayerEntity var1, int var2, float var3, boolean var4, boolean var5) {
        long i = System.nanoTime();
        if (i - this.longValue > 1000000L) {
            float f = priv_dsa(i, this.longValue);
            this.longValue = i;
            Vec3d vec3d = var1.getVelocity();
            this.floatValue9 = (float)Math.sqrt(vec3d.x * vec3d.x + vec3d.z * vec3d.z);
            float f1 = (float)vec3d.y;
            if (this.floatValue9 > 0.08F && Math.abs(f1) < 0.08F && var1.isOnGround()) {
                this.floatValue = this.floatValue + this.floatValue9 * f;
                this.floatValue2 += 0.1F * f;
            } else {
                this.floatValue2 -= 0.1F * f;
            }

            this.floatValue2 = MathHelper.clamp(this.floatValue2, 0.0F, 1.0F);
            this.floatValue4 = this.floatValue4 + (-f1 + MathHelper.sin((double)(this.floatValue5 * (float) Math.PI)) * 0.14F) * 0.27F * f;
            this.floatValue4 = this.floatValue4 - 0.1F * this.floatValue3 * f;
            this.floatValue4 = this.floatValue4 * (float)Math.pow(0.82F, (double)f);
            this.floatValue3 = this.floatValue3 + this.floatValue4 * f;
            this.floatValue5 = MathHelper.clamp(this.floatValue5 + (var1.isSneaking() ? 0.1F : -0.1F) * f, 0.0F, 1.0F);
            this.floatValue6 += 0.04F * f;
            float f2 = var1.getPitch();
            this.floatValue8 = f == 0.0F ? 0.0F : f2 - this.floatValue7;
            this.floatValue7 = f2;
        }

        float f3 = priv_dsa(i, this.longValues[var2]);
        this.longValues[var2] = i;
        this.floatValues3[var2] = MathHelper.clamp(this.floatValues3[var2] + (var5 ? 0.07F : -0.07F) * f3, 0.0F, 1.0F);
        float f4 = -this.floatValue9 * 22.0F * this.floatValue2
            - MathHelper.sin((double)(var3 * (float) Math.PI)) * 8.0F
            + this.floatValue3 * 3.0F
            + MathHelper.sin((double)(this.floatValue5 * (float) Math.PI)) * 0.3F
            + this.floatValue8;
        if (var4) {
            f4 += 12.0F * MathHelper.sin((double)(this.floatValues3[var2] * (float) Math.PI));
        }

        this.floatValues[var2] = this.floatValues[var2] + f4 * 0.15F * f3;
        this.floatValues[var2] = this.floatValues[var2] - 0.04F * this.floatValues2[var2] * f3;
        this.floatValues[var2] = this.floatValues[var2] * (float)Math.pow(0.85F, (double)f3);
        this.floatValues2[var2] = this.floatValues2[var2] + this.floatValues[var2] * f3;
    }

    public void apply(MatrixStack var1, int var2, int var3, float var4, boolean var5) {
        float f = (float)var2;
        var1.translate(0.0F, -0.08F * this.floatValue5, 0.0F);
        rotate(var1, RotationAxis.POSITIVE_X, 4.0F * MathHelper.sin((double)(this.floatValue5 * (float) Math.PI)), 0.0F);
        rotate(var1, RotationAxis.POSITIVE_X, var4 * -0.03F + this.floatValues2[var3] * 0.1F, 0.0F);
        var1.translate(0.0F, 0.01F * MathHelper.sin((double)this.floatValue6), 0.0F);
        rotate(var1, RotationAxis.POSITIVE_X, 1.1F * f * MathHelper.cos((double)this.floatValue6), 0.3F * f);
        rotate(var1, RotationAxis.POSITIVE_Y, 0.5F * MathHelper.sin((double)this.floatValue6), 0.3F * f);
        rotate(var1, RotationAxis.POSITIVE_Z, 2.0F * MathHelper.sin((double)(this.floatValue6 * 0.3F)), 0.3F * f);
        float f1 = var5 ? 0.7F : 1.0F;
        rotate(var1, RotationAxis.POSITIVE_X, 2.0F * this.floatValue3 * f1, 0.0F);
        var1.translate(0.0F, 0.06F * this.floatValue3 * f1, 0.0F);
        float f2 = var2 > 0 ? this.floatValue : this.floatValue - 0.75F;
        rotate(var1, RotationAxis.POSITIVE_X, 1.5F * MathHelper.sin((double)f2) * this.floatValue2, 0.0F);
        rotate(var1, RotationAxis.POSITIVE_Y, -0.5F * MathHelper.cos((double)(this.floatValue * 1.5F)) * this.floatValue2 * f, 0.0F);
        rotate(var1, RotationAxis.POSITIVE_Z, MathHelper.cos((double)(this.floatValue * 1.5F)) * this.floatValue2 * f, 0.0F);
    }

    public static void rotate(MatrixStack var0, RotationAxis var1, float var2, float var3) {
        if (var2 != 0.0F) {
            var0.multiply(var1.rotationDegrees(var2), var3, -0.4F, 0.0F);
        }
    }
}
