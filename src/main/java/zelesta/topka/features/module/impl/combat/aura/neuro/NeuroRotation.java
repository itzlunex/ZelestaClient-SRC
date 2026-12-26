package zelesta.topka.features.module.impl.combat.aura.neuro;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.features.module.impl.combat.aura.rotation.AuraRotation;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class NeuroRotation implements IMinecraft {
    private static final double DOUBLE_VALUE = 1.0;
    private static final double DOUBLE_VALUE_2 = 0.3;
    private static final float FLOAT_VALUE = 30.0F;
    private static final int INT_VALUE = 3;
    private static final int INT_VALUE_2 = 4;
    private static final float FLOAT_VALUE_2 = 0.12F;
    private static final float FLOAT_VALUE_3 = 0.55F;
    private static final float FLOAT_VALUE_4 = 0.75F;
    public static final float HEAD_HEIGHT = 0.85F;
    private static final float FLOAT_VALUE_5 = 2.0F;
    private static final float FLOAT_VALUE_6 = 3.0F;
    private final NeuroFeatures neuroFeatures = new NeuroFeatures();
    private final NeuroPlanner neuroPlanner = new NeuroPlanner(new Random());
    private final float[] floatValues = new float[2];
    private Fqwa brain;
    private NeuroPolicy neuroPolicy;
    private int minValue = Integer.MIN_VALUE;
    private int minValue2 = Integer.MIN_VALUE;
    private int minValue3 = Integer.MIN_VALUE;
    private int intValue4;
    private int intValue5;
    private boolean flag;
    private float floatValue = Float.NaN;
    private float floatValue2 = Float.NaN;
    private Vec3d zero = Vec3d.ZERO;
    private Vec3d zero2 = Vec3d.ZERO;

    public void reset() {
        this.resetFor(Integer.MIN_VALUE, null);
        this.floatValue = Float.NaN;
        this.floatValue2 = Float.NaN;
        this.intValue4 = 0;
        this.flag = false;
    }

    public void rotate(AttackAura attackAura, LivingEntity partner, boolean isOutOfReach) {
        Fqwa brain = NeuroManager.brain();
        NeuroFrame neuroFrame = NeuroCalibration.frame(partner, this.flag);
        this.flag = false;
        float yaw = neuroFrame.yaw();
        float pitch = neuroFrame.pitch();
        int i = neuroFrame.tick();
        int minValue = this.minValue2;
        if (partner.getId() != this.minValue || i - minValue < 1 || i - minValue > 3 || this.wasRotationChanged(yaw, pitch)) {
            this.resetFor(partner.getId(), partner);
        }

        this.minValue2 = neuroFrame.tick();
        this.neuroFeatures.observe(neuroFrame);
        float[] policyInputs = this.neuroFeatures.policyInputs();
        float aimHeight;
        float aimLateral;
        if (brain == null) {
            aimHeight = 0.9F;
            aimLateral = 0.0F;
        } else {
            NeuroPolicy neuroPolicy = this.policyFor(brain);
            neuroPolicy.observe(policyInputs);
            float aimHeight2 = Math.max(neuroPolicy.aimHeight(), 0.85F);
            float aimLateral2 = neuroPolicy.aimLateral();
            aimHeight = aimHeight2;
            aimLateral = aimLateral2;
        }

        Vec3d entityPos = partner.getEntityPos();
        Vec3d zero = entityPos.subtract(this.zero);
        double d0 = zero.horizontalLength();
        if (!(d0 > 1.0) && (d0 == 1.0 || 1.0 > d0)) {
            double y = Math.abs(zero.y);
            if (!(y > 1.0) && (y == 1.0 || 1.0 > y)) {
                this.zero2 = zero;
            }
        }

        this.zero = entityPos;
        float[] afloat1 = aimAngles(partner.getBoundingBox().offset(this.zero2), aimHeight, aimLateral);
        float capped;
        if (!Float.isNaN(afloat1[0])) {
            capped = NeuroFeatures.wrap(afloat1[0] - yaw);
        } else {
            capped = 0.0F;
        }

        float f7 = afloat1[1];
        int k;
        if (isOutOfReach && !attackAura.cursorOnTarget(yaw, pitch)) {
            k = Math.min(this.intValue5 + 1, 4);
        } else {
            k = 0;
        }

        this.intValue5 = k;
        Fqwa.Vzc defaultStyle;
        if (brain != null) {
            defaultStyle = brain.style();
        } else {
            defaultStyle = Fqwa.DEFAULT_STYLE;
        }

        float f8 = Math.max(Math.clamp(Math.abs(capped) / (defaultStyle.yawPeak() * 2.0F), 1.0F, 3.0F), 1.0F + (float)this.intValue5 * 0.12F);
        Fqwa.Vzc defaultStyle2;
        if (!(f8 > 1.0F) && f8 == 1.0F) {
            defaultStyle2 = defaultStyle;
        } else {
            defaultStyle2 = defaultStyle.scaled(f8);
        }

        float f9 = NeuroMotor.gridStep(NeuroCalibration.sensitivity());
        float[] afloat2;
        if (brain != null) {
            NeuroPlanner neuroPlanner = this.neuroPlanner;
            NeuroPolicy neuroPolicy = this.neuroPolicy;
            float errorYaw = this.neuroFeatures.errorYaw();
            float errorPitch = this.neuroFeatures.errorPitch();
            afloat2 = neuroPlanner.choose(neuroPolicy, yaw, pitch, errorYaw, errorPitch, capped, f7 - pitch, defaultStyle2, f9, isOutOfReach, attackAura::cursorOnTarget);
        } else {
            afloat2 = this.approachStep(capped, f7 - pitch, defaultStyle2, f9);
        }

        float f12 = afloat2[0];
        float clamped = Math.clamp(pitch + afloat2[1], -90.0F, 90.0F);
        this.floatValue = yaw + f12;
        this.floatValue2 = clamped;
        AuraRotation.rotate(yaw + f12, clamped);
    }

    public boolean allowsAttack() {
        Fqwa brain = NeuroManager.brain();
        boolean flag1;
        if (brain != null && this.neuroPolicy != null && mc.player != null && this.minValue2 == mc.player.age) {
            if (mc.player.age - this.minValue3 > 1) {
                this.intValue4 = 0;
            }

            boolean flagx;
            label32: {
                this.minValue3 = mc.player.age;
                if (this.intValue4 < brain.style().maxAttackDelay()) {
                    double d0 = Math.random();
                    float attackProbability = this.neuroPolicy.attackProbability();
                    if (d0 > (double)attackProbability || d0 == (double)attackProbability || !((double)attackProbability > d0)) {
                        flagx = false;
                        break label32;
                    }
                }

                flagx = true;
            }

            if (!flagx) {
                this.intValue4++;
            }

            flag1 = flagx;
        } else {
            flag1 = true;
        }

        return flag1;
    }

    public void onAttack() {
        this.flag = true;
        this.intValue4 = 0;
    }

    private static float[] aimAngles(Box box, float aimHeight, float aimLateral) {
        Vec3d vec = mc.player.getEyePos().add(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
        Vec3d center = box.getCenter();
        double x = center.x;
        double x2 = vec.x;
        double z = center.z;
        double z2 = vec.z;
        double length = Math.hypot(x - x2, z - z2);
        double d5;
        if (!(length > 0.3) && length != 0.3 && 0.3 > length) {
            d5 = 0.0;
        } else {
            d5 = box.getLengthX() * (double)aimLateral / length;
        }

        double minY = box.minY;
        double lengthY = box.getLengthY();
        double y = vec.y;
        float f;
        if (!(length > 0.3) && length != 0.3 && 0.3 > length) {
            f = Float.NaN;
        } else {
            f = (float)Math.toDegrees(Math.atan2(d5 * (x - x2) + (z - z2), x - x2 - d5 * (z - z2))) - 90.0F;
        }

        double angle = Math.toDegrees(Math.atan2(minY + (double)aimHeight * lengthY - y, Math.hypot(x - x2 - d5 * (z - z2), d5 * (x - x2) + (z - z2))));
        return new float[]{f, (float)(-angle)};
    }

    private float[] approachStep(float capped, float capped2, Fqwa.Vzc defaultStyle, float var4) {
        float lastYawStep = NeuroMotor.quantize(
            NeuroMotor.limit(
                capped * 0.75F + this.neuroPlanner.lastYawStep() * 0.55F,
                capped,
                defaultStyle.yawPeak(),
                defaultStyle.yawAccel(),
                this.neuroPlanner.lastYawStep(),
                this.neuroPlanner.lastYawAccel()
            ),
            var4
        );
        float lastPitchStep = NeuroMotor.quantize(
            NeuroMotor.limit(
                capped2 * 0.75F + this.neuroPlanner.lastPitchStep() * 0.55F,
                capped2,
                defaultStyle.pitchPeak(),
                defaultStyle.pitchAccel(),
                this.neuroPlanner.lastPitchStep(),
                this.neuroPlanner.lastPitchAccel()
            ),
            var4
        );
        this.neuroPlanner.remember(lastYawStep, lastPitchStep);
        this.floatValues[0] = lastYawStep;
        this.floatValues[1] = lastPitchStep;
        return this.floatValues;
    }

    private void resetFor(int minValue, LivingEntity partner) {
        if (this.neuroPolicy != null) {
            this.neuroPolicy.reset();
        }

        this.neuroPlanner.reset();
        this.neuroFeatures.reset();
        this.intValue5 = 0;
        this.minValue = minValue;
        this.zero2 = Vec3d.ZERO;
        Vec3d zero;
        if (partner != null) {
            zero = partner.getEntityPos();
        } else {
            zero = Vec3d.ZERO;
        }

        this.zero = zero;
    }

    private NeuroPolicy policyFor(Fqwa brain) {
        if (brain != this.brain) {
            this.brain = brain;
            this.neuroPolicy = new NeuroPolicy(brain);
        }

        return this.neuroPolicy;
    }

    private boolean wasRotationChanged(float yaw, float pitch) {
        boolean flagx;
        if (!Float.isNaN(this.floatValue) && (Math.abs(NeuroFeatures.wrap(yaw - this.floatValue)) > 30.0F || Math.abs(pitch - this.floatValue2) > 30.0F)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }
}
