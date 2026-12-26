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
public class HumanizedRotation implements AuraRotation {
    private static final float FLOAT_VALUE = 0.45F;
    private static final float FLOAT_VALUE_2 = 0.7F;
    private static final float FLOAT_VALUE_3 = 0.6F;
    private static final float FLOAT_VALUE_4 = 0.4F;
    private static final float FLOAT_VALUE_5 = 0.15F;
    private static final float FLOAT_VALUE_6 = 0.35F;
    private int intValue = Integer.MIN_VALUE;
    private float floatValue;
    private float floatValue2;
    private float floatValue3;
    private float floatValue4;
    private float floatValue5;

    @Override
    public void reset() {
        this.intValue = Integer.MIN_VALUE;
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
    }

    public static float rwSpeed(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var0 / 90.0F, 0.0F, 1.0F), var1, var2);
    }

    public static float rwCurve(float var0, float var1, float var2) {
        float t = MathHelper.clamp(var2, 0.0F, 1.0F);
        t = t * t * (3.0F - 2.0F * t);
        return MathHelper.lerp(t, var0, var1);
    }

    public static float rwSmooth(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var2, 0.0F, 1.0F), var0, var1);
    }

    public static float rwAngle(float var0, float var1, float var2, float var3) {
        float delta = MathHelper.wrapDegrees(var1 - var0);
        return var0 + MathHelper.clamp(delta * var2, -var3, var3);
    }

    public static float rwJitter(float var0, float var1, float var2) {
        return var0 + MathHelper.lerp(ThreadLocalRandom.current().nextFloat(), var1, var2);
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
        ThreadLocalRandom threadlocalrandom = ThreadLocalRandom.current();
        if (this.intValue != var2.getId()) {
            this.intValue = var2.getId();
            this.floatValue3 = 0.42F + threadlocalrandom.nextFloat() * 0.3F;
            this.floatValue4 = (threadlocalrandom.nextBoolean() ? 1.0F : -1.0F) * threadlocalrandom.nextFloat() * 0.05F;
            this.floatValue5 = (threadlocalrandom.nextBoolean() ? 1.0F : -1.0F) * (0.03F + threadlocalrandom.nextFloat() * 0.02F);
        }

        float f = mc.player.getYaw();
        float f1 = mc.player.getPitch();
        float f2 = var4 ? var2.getStandingEyeHeight() * 0.92F : var2.getHeight() * this.floatValue3;
        Vec3d vec3d = var2.getEntityPos().add((double)this.floatValue4, (double)f2, (double)this.floatValue5);
        if (var4) {
            vec3d = vec3d.add(var1.targetMotion);
        }

        Rotation rotation = Rotation.between(mc.player.getEyePos(), vec3d);
        float f3 = var4 ? 0.7F : 0.45F;
        float f4 = var4 ? 0.35F : 1.0F;
        this.floatValue = this.floatValue + ((float)threadlocalrandom.nextDouble(-0.6F, 0.6F) - this.floatValue) * 0.15F;
        this.floatValue2 = this.floatValue2 + ((float)threadlocalrandom.nextDouble(-0.4F, 0.4F) - this.floatValue2) * 0.15F;
        float f5 = f + MathHelper.wrapDegrees(rotation.yaw - f) * f3 + this.floatValue * f4;
        float f6 = MathHelper.clamp(f1 + (rotation.pitch - f1) * f3 + this.floatValue2 * f4, -89.9F, 89.9F);
        if (var4 && !var1.lookHits(f5, f6)) {
            f5 = var1.aimYaw;
            f6 = var1.aimPitch;
        }

        AuraRotation.rotate(f5, f6);
    }
}
