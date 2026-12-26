package zelesta.topka.features.module.impl.combat.aura.rotation;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.utils.aura.RayTraceUtil;

@Environment(EnvType.CLIENT)
public class PredictRotation implements AuraRotation {
    private static final float FLOAT_VALUE = 0.5F;
    private static final float FLOAT_VALUE_2 = 0.75F;
    private static final float FLOAT_VALUE_3 = 0.9F;
    private static final float FLOAT_VALUE_4 = 0.7F;
    private static final float FLOAT_VALUE_5 = 1.2F;
    private static final float FLOAT_VALUE_6 = 0.8F;
    private static final double DOUBLE_VALUE = 4.25;
    private static final float FLOAT_VALUE_7 = 0.2F;
    private static final double DOUBLE_VALUE_2 = 0.2;
    private static final double DOUBLE_VALUE_3 = 8.0;
    private float floatValue;
    private float floatValue2;

    @Override
    public void reset() {
        this.floatValue = 0.0F;
        this.floatValue2 = 0.0F;
    }

    public static float predictAngle(float var0, float var1, float var2) {
        return var0 + var1 * var2;
    }

    private static float priv_met(float var0, float var1) {
        return MathHelper.clamp(var0, Math.min(0.0F, var1), Math.max(0.0F, var1));
    }

    public static float calcStep(float var0, float var1, float var2, float var3) {
        return MathHelper.clamp(var0 * var1, -var2, var3);
    }

    public static float accelerate(float var0, float var1, float var2) {
        return MathHelper.lerp(MathHelper.clamp(var2, 0.0F, 1.0F), var0, var1);
    }

    public static float towards(float var0, float var1, float var2) {
        if (Math.abs(var0) < 1.0E-4F) {
            return 0.0F;
        } else {
            float noise = var2 > 0.0F ? (ThreadLocalRandom.current().nextFloat() * 2.0F - 1.0F) * var2 : 0.0F;
            return var0 * var1 + noise;
        }
    }

    private static boolean priv_let(LivingEntity var0, float var1, float var2) {
        Box box = var0.getBoundingBox();
        Box box1 = box.expand(-box.getLengthX() * 0.2, -box.getLengthY() * 0.2, -box.getLengthZ() * 0.2);
        Vec3d vec3d = mc.player.getEyePos();
        Vec3d vec3d1 = vec3d.add(RayTraceUtil.getVectorForRotation(var2, var1).multiply(8.0));
        return box1.raycast(vec3d, vec3d1).isPresent();
    }

    public static float jitter(float var0, float var1, float var2) {
        return var0 + MathHelper.lerp(ThreadLocalRandom.current().nextFloat(), var1, var2);
    }

    @Override
    public void onRotation(AttackAura var1, LivingEntity var2, Vec3d var3, boolean var4) {
        if (!mc.player.isBlocking()) {
            boolean flag = mc.player.isGliding();
            float f = flag && mc.player.getEyePos().distanceTo(var3) <= 4.25 ? MathHelper.clamp(var1.aimPitch, -35.0F, 25.0F) : var1.aimPitch;
            float f1 = mc.player.getYaw();
            float f2 = mc.player.getPitch();
            float f3 = MathHelper.wrapDegrees(var1.aimYaw - f1);
            float f4 = f - f2;
            boolean flag1 = !flag && priv_let(var2, f1, f2);
            float f5 = flag ? 0.9F : (flag1 ? 0.2F : (var4 ? 0.75F : 0.5F));
            this.floatValue = MathHelper.lerp(0.7F, this.floatValue, towards(f3, f5, flag1 ? 0.0F : 1.2F));
            this.floatValue2 = MathHelper.lerp(0.7F, this.floatValue2, towards(f4, f5, flag1 ? 0.0F : 0.8F));
            float f6 = priv_met(this.floatValue, f3);
            float f7 = priv_met(this.floatValue2, f4);
            if (var4 && !var1.lookHits(f1 + f6, f2 + f7)) {
                f6 = f3;
                f7 = f4;
            }

            AuraRotation.rotate(f1 + f6, f2 + f7);
        }
    }

    @Override
    public void onAttack() {
        this.floatValue *= 0.5F;
        this.floatValue2 *= 0.5F;
    }
}
