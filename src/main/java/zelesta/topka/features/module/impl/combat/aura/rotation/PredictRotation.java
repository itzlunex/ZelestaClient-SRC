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

    private static float clampTowards(float var0, float var1) {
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

    private static boolean isLookingAtCore(LivingEntity target, float yaw, float pitch) {
        Box box = target.getBoundingBox();
        Box box1 = box.expand(-box.getLengthX() * 0.2, -box.getLengthY() * 0.2, -box.getLengthZ() * 0.2);
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d vec = eyePos.add(RayTraceUtil.getVectorForRotation(pitch, yaw).multiply(8.0));
        return box1.raycast(eyePos, vec).isPresent();
    }

    public static float jitter(float var0, float var1, float var2) {
        return var0 + MathHelper.lerp(ThreadLocalRandom.current().nextFloat(), var1, var2);
    }

    @Override
    public void onRotation(AttackAura attackAura, LivingEntity target, Vec3d predictedAimPoint, boolean isOutOfReach) {
        if (!mc.player.isBlocking()) {
            boolean isGliding = mc.player.isGliding();
            float aimPitch = isGliding && mc.player.getEyePos().distanceTo(predictedAimPoint) <= 4.25 ? MathHelper.clamp(attackAura.aimPitch, -35.0F, 25.0F) : attackAura.aimPitch;
            float yaw = mc.player.getYaw();
            float pitch = mc.player.getPitch();
            float f3 = MathHelper.wrapDegrees(attackAura.aimYaw - yaw);
            float f4 = aimPitch - pitch;
            boolean flag1 = !isGliding && isLookingAtCore(target, yaw, pitch);
            float f5 = isGliding ? 0.9F : (flag1 ? 0.2F : (isOutOfReach ? 0.75F : 0.5F));
            this.floatValue = MathHelper.lerp(0.7F, this.floatValue, towards(f3, f5, flag1 ? 0.0F : 1.2F));
            this.floatValue2 = MathHelper.lerp(0.7F, this.floatValue2, towards(f4, f5, flag1 ? 0.0F : 0.8F));
            float f6 = clampTowards(this.floatValue, f3);
            float f7 = clampTowards(this.floatValue2, f4);
            if (isOutOfReach && !attackAura.lookHits(yaw + f6, pitch + f7)) {
                f6 = f3;
                f7 = f4;
            }

            AuraRotation.rotate(yaw + f6, pitch + f7);
        }
    }

    @Override
    public void onAttack() {
        this.floatValue *= 0.5F;
        this.floatValue2 *= 0.5F;
    }
}
