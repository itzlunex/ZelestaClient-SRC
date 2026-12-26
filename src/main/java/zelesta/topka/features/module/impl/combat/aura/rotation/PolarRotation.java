package zelesta.topka.features.module.impl.combat.aura.rotation;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.manager.rotation.Rotation;

@Environment(EnvType.CLIENT)
public class PolarRotation implements AuraRotation {
    private static final float FLOAT_VALUE = 95.0F;
    private static final float FLOAT_VALUE_2 = 0.3F;
    private static final int INT_VALUE = 8;
    private static final float FLOAT_VALUE_3 = 25.0F;
    private static final float FLOAT_VALUE_4 = 45.0F;
    private static final float FLOAT_VALUE_5 = 15.0F;
    private static final float FLOAT_VALUE_6 = 6.0F;
    private static final int INT_VALUE_2 = 400;
    private static final int INT_VALUE_3 = 11;
    private int intValue;
    private float floatValue;
    private float floatValue2;
    private boolean flag;

    @Override
    public void reset() {
        this.intValue = 0;
        this.flag = false;
    }

    public static float polarSpeed(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var0 / 90.0F, 0.0F, 1.0F), var1, var2);
    }

    public static float calcPolarDelta(float var0, float var1, float var2, float var3) {
        float delta = MathHelper.wrapDegrees(var1 - var0);
        return MathHelper.clamp(delta * var2, -var3, var3);
    }

    public static float polarSmooth(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var2, 0.0F, 1.0F), var0, var1);
    }

    public static float polarDecel(float var0, float var1, float var2) {
        return var0 * MathHelper.clamp(1.0F - var1 * var2, 0.0F, 1.0F);
    }

    public static float polarAccel(float var0, float var1, float var2) {
        float step = Math.max(0.0F, var2);
        return MathHelper.clamp(var1, var0 - step, var0 + step);
    }

    private float priv_veu(boolean var1, float var2) {
        if (var1) {
            return ((float)Math.sin((double)mc.player.age) + var2) * 15.0F;
        } else {
            float f = (float)mc.player.age + 2.0F;
            double d0 = 0.2 * Math.sin(0.4 * (double)f * 0.7 + 1.23);
            double d1 = 1.0 + 0.3 * Math.sin(0.4 * (double)f * 0.5 + 2.45);
            return (float)(d1 * Math.sin((double)f) + d0) * 6.0F;
        }
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        float f = mc.player.getYaw();
        if (!this.flag) {
            this.floatValue = f;
            this.floatValue2 = mc.player.getPitch();
            this.flag = true;
        }

        this.intValue++;
        float f1 = this.priv_veu(false, threadlocalrandom.nextFloat() * 0.2F - 0.1F) + this.floatValue2;
        boolean flagx = var4 && mc.player.getEyePos().distanceTo(var2.getEyePos()) <= (double)(var1.range.getValue() + 0.3F);
        float f2;
        if (flagx) {
            this.intValue = 0;
            f2 = f + MathHelper.clamp(MathHelper.wrapDegrees(var1.aimYaw - f), -95.0F, 95.0F);
            f1 = var1.aimPitch;
            this.floatValue = f2;
            this.floatValue2 = f1;
        } else {
            if (this.intValue > 8) {
                float f4 = 25.0F + threadlocalrandom.nextFloat() * 20.0F;
                float f3 = MathHelper.wrapDegrees(this.priv_veu(true, threadlocalrandom.nextFloat() * 0.2F - 0.1F) + Rotation.cameraYaw() - f);
                AuraRotation.rotate(f + MathHelper.clamp(f3, -f4, f4), f1);
                return;
            }

            f2 = this.priv_veu(true, threadlocalrandom.nextFloat() * 0.2F - 0.1F) + this.floatValue;
        }

        int i = mc.player.age % 400;
        if (i < 11) {
            f1 = -90.0F + (18.0F + threadlocalrandom.nextFloat() * 2.0F) * ((float)i / 10.0F) + (threadlocalrandom.nextFloat() * 2.0F - 1.0F);
        }

        AuraRotation.rotate(f2, f1);
    }
}
