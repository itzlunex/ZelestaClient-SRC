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
    private Fqwa fqwa;
    private NeuroPolicy neuroPolicy;
    private int intValue = Integer.MIN_VALUE;
    private int intValue2 = Integer.MIN_VALUE;
    private int intValue3 = Integer.MIN_VALUE;
    private int intValue4;
    private int intValue5;
    private boolean flag;
    private float floatValue = Float.NaN;
    private float floatValue2 = Float.NaN;
    private Vec3d vec3d = Vec3d.ZERO;
    private Vec3d vec3d2 = Vec3d.ZERO;

    public void reset() {
        this.priv_vef(Integer.MIN_VALUE, null);
        this.floatValue = Float.NaN;
        this.floatValue2 = Float.NaN;
        this.intValue4 = 0;
        this.flag = false;
    }

    public void rotate(AttackAura var1, LivingEntity var2, boolean var3) {
        Fqwa fqwax = NeuroManager.brain();
        NeuroFrame neuroframe = NeuroCalibration.frame(var2, this.flag);
        this.flag = false;
        float f = neuroframe.yaw();
        float f1 = neuroframe.pitch();
        int i = neuroframe.tick();
        int j = this.intValue2;
        if (var2.getId() != this.intValue || i - j < 1 || i - j > 3 || this.priv_gef(f, f1)) {
            this.priv_vef(var2.getId(), var2);
        }

        this.intValue2 = neuroframe.tick();
        this.neuroFeatures.observe(neuroframe);
        float[] afloat = this.neuroFeatures.policyInputs();
        float f2;
        float f3;
        if (fqwax == null) {
            f2 = 0.9F;
            f3 = 0.0F;
        } else {
            NeuroPolicy neuropolicy = this.priv_oef(fqwax);
            neuropolicy.observe(afloat);
            float f4 = Math.max(neuropolicy.aimHeight(), 0.85F);
            float f5 = neuropolicy.aimLateral();
            f2 = f4;
            f3 = f5;
        }

        Vec3d vec3dx = var2.getEntityPos();
        Vec3d vec3d1 = vec3dx.subtract(this.vec3d);
        double d0 = vec3d1.horizontalLength();
        if (!(d0 > 1.0) && (d0 == 1.0 || 1.0 > d0)) {
            double d1 = Math.abs(vec3d1.y);
            if (!(d1 > 1.0) && (d1 == 1.0 || 1.0 > d1)) {
                this.vec3d2 = vec3d1;
            }
        }

        this.vec3d = vec3dx;
        float[] afloat1 = priv_ief(var2.getBoundingBox().offset(this.vec3d2), f2, f3);
        float f6;
        if (!Float.isNaN(afloat1[0])) {
            f6 = NeuroFeatures.wrap(afloat1[0] - f);
        } else {
            f6 = 0.0F;
        }

        float f7 = afloat1[1];
        int k;
        if (var3 && !var1.cursorOnTarget(f, f1)) {
            k = Math.min(this.intValue5 + 1, 4);
        } else {
            k = 0;
        }

        this.intValue5 = k;
        Fqwa.Vzc fqwa$vzc;
        if (fqwax != null) {
            fqwa$vzc = fqwax.style();
        } else {
            fqwa$vzc = Fqwa.DEFAULT_STYLE;
        }

        float f8 = Math.max(Math.clamp(Math.abs(f6) / (fqwa$vzc.yawPeak() * 2.0F), 1.0F, 3.0F), 1.0F + (float)this.intValue5 * 0.12F);
        Fqwa.Vzc fqwa$vzc1;
        if (!(f8 > 1.0F) && f8 == 1.0F) {
            fqwa$vzc1 = fqwa$vzc;
        } else {
            fqwa$vzc1 = fqwa$vzc.scaled(f8);
        }

        float f9 = NeuroMotor.gridStep(NeuroCalibration.sensitivity());
        float[] afloat2;
        if (fqwax != null) {
            NeuroPlanner neuroplanner = this.neuroPlanner;
            NeuroPolicy neuropolicy1 = this.neuroPolicy;
            float f10 = this.neuroFeatures.errorYaw();
            float f11 = this.neuroFeatures.errorPitch();
            afloat2 = neuroplanner.choose(neuropolicy1, f, f1, f10, f11, f6, f7 - f1, fqwa$vzc1, f9, var3, var1::cursorOnTarget);
        } else {
            afloat2 = this.priv_uef(f6, f7 - f1, fqwa$vzc1, f9);
        }

        float f12 = afloat2[0];
        float f13 = Math.clamp(f1 + afloat2[1], -90.0F, 90.0F);
        this.floatValue = f + f12;
        this.floatValue2 = f13;
        AuraRotation.rotate(f + f12, f13);
    }

    public boolean allowsAttack() {
        Fqwa fqwax = NeuroManager.brain();
        boolean flag1;
        if (fqwax != null && this.neuroPolicy != null && mc.player != null && this.intValue2 == mc.player.age) {
            if (mc.player.age - this.intValue3 > 1) {
                this.intValue4 = 0;
            }

            boolean flagx;
            label32: {
                this.intValue3 = mc.player.age;
                if (this.intValue4 < fqwax.style().maxAttackDelay()) {
                    double d0 = Math.random();
                    float f = this.neuroPolicy.attackProbability();
                    if (d0 > (double)f || d0 == (double)f || !((double)f > d0)) {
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

    private static float[] priv_ief(Box var0, float var1, float var2) {
        Vec3d vec3dx = mc.player.getEyePos().add(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
        Vec3d vec3d1 = var0.getCenter();
        double d0 = vec3d1.x;
        double d1 = vec3dx.x;
        double d2 = vec3d1.z;
        double d3 = vec3dx.z;
        double d4 = Math.hypot(d0 - d1, d2 - d3);
        double d5;
        if (!(d4 > 0.3) && d4 != 0.3 && 0.3 > d4) {
            d5 = 0.0;
        } else {
            d5 = var0.getLengthX() * (double)var2 / d4;
        }

        double d6 = var0.minY;
        double d7 = var0.getLengthY();
        double d8 = vec3dx.y;
        float f;
        if (!(d4 > 0.3) && d4 != 0.3 && 0.3 > d4) {
            f = Float.NaN;
        } else {
            f = (float)Math.toDegrees(Math.atan2(d5 * (d0 - d1) + (d2 - d3), d0 - d1 - d5 * (d2 - d3))) - 90.0F;
        }

        double d9 = Math.toDegrees(Math.atan2(d6 + (double)var1 * d7 - d8, Math.hypot(d0 - d1 - d5 * (d2 - d3), d5 * (d0 - d1) + (d2 - d3))));
        return new float[]{f, (float)(-d9)};
    }

    private float[] priv_uef(float var1, float var2, Fqwa.Vzc var3, float var4) {
        float f = NeuroMotor.quantize(
            NeuroMotor.limit(
                var1 * 0.75F + this.neuroPlanner.lastYawStep() * 0.55F,
                var1,
                var3.yawPeak(),
                var3.yawAccel(),
                this.neuroPlanner.lastYawStep(),
                this.neuroPlanner.lastYawAccel()
            ),
            var4
        );
        float f1 = NeuroMotor.quantize(
            NeuroMotor.limit(
                var2 * 0.75F + this.neuroPlanner.lastPitchStep() * 0.55F,
                var2,
                var3.pitchPeak(),
                var3.pitchAccel(),
                this.neuroPlanner.lastPitchStep(),
                this.neuroPlanner.lastPitchAccel()
            ),
            var4
        );
        this.neuroPlanner.remember(f, f1);
        this.floatValues[0] = f;
        this.floatValues[1] = f1;
        return this.floatValues;
    }

    private void priv_vef(int var1, LivingEntity var2) {
        if (this.neuroPolicy != null) {
            this.neuroPolicy.reset();
        }

        this.neuroPlanner.reset();
        this.neuroFeatures.reset();
        this.intValue5 = 0;
        this.intValue = var1;
        this.vec3d2 = Vec3d.ZERO;
        Vec3d vec3dx;
        if (var2 != null) {
            vec3dx = var2.getEntityPos();
        } else {
            vec3dx = Vec3d.ZERO;
        }

        this.vec3d = vec3dx;
    }

    private NeuroPolicy priv_oef(Fqwa var1) {
        if (var1 != this.fqwa) {
            this.fqwa = var1;
            this.neuroPolicy = new NeuroPolicy(var1);
        }

        return this.neuroPolicy;
    }

    private boolean priv_gef(float var1, float var2) {
        boolean flagx;
        if (!Float.isNaN(this.floatValue) && (Math.abs(NeuroFeatures.wrap(var1 - this.floatValue)) > 30.0F || Math.abs(var2 - this.floatValue2) > 30.0F)) {
            flagx = true;
        } else {
            flagx = false;
        }

        return flagx;
    }
}
