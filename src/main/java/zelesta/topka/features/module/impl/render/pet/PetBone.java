package zelesta.topka.features.module.impl.render.pet;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PetBone {
    private PetBone.Mode_pe modePe = PetBone.Mode_pe.GIVEN;
    private Vec3d vec3d = Vec3d.ZERO;
    private Vec3d vec3d2 = Vec3d.ZERO;
    private Vec3d pos = Vec3d.ZERO;
    private Vec3d vec3d3 = Vec3d.ZERO;
    private long longValue;
    private long longValue2 = 900L;
    private long longValue3;
    private long longValue4;
    private double doubleValue = 1.4;
    private float spin;

    public void update() {
        this.vec3d3 = this.pos;
        long i = System.currentTimeMillis();
        if (this.modePe == PetBone.Mode_pe.FLY) {
            float f = MathHelper.clamp((float)(i - this.longValue) / (float)this.longValue2, 0.0F, 1.0F);
            this.pos = new Vec3d(
                MathHelper.lerp((double)f, this.vec3d.x, this.vec3d2.x),
                MathHelper.lerp((double)f, this.vec3d.y, this.vec3d2.y) + Math.sin((double)f * Math.PI) * this.doubleValue,
                MathHelper.lerp((double)f, this.vec3d.z, this.vec3d2.z)
            );
            this.spin += 22.0F * (1.0F - f * 0.6F);
            if (f >= 1.0F) {
                this.modePe = PetBone.Mode_pe.IDLE;
                this.longValue3 = i;
                this.pos = this.vec3d2;
                this.vec3d3 = this.vec3d2;
            }
        } else if (this.modePe == PetBone.Mode_pe.GIVEN) {
            this.pos = this.pos.add(0.0, 0.012, 0.0);
        }
    }

    public boolean isDone() {
        return this.modePe == PetBone.Mode_pe.GIVEN && System.currentTimeMillis() - this.longValue4 > 1100L;
    }

    public Vec3d getPos(float var1) {
        return new Vec3d(
            MathHelper.lerp((double)var1, this.vec3d3.x, this.pos.x),
            MathHelper.lerp((double)var1, this.vec3d3.y, this.pos.y),
            MathHelper.lerp((double)var1, this.vec3d3.z, this.pos.z)
        );
    }

    public Vec3d getPos() {
        return this.pos;
    }

    public boolean canBeFetched() {
        return this.modePe == PetBone.Mode_pe.IDLE && System.currentTimeMillis() - this.longValue3 > 350L;
    }

    public void throwTo(Vec3d var1, Vec3d var2) {
        this.modePe = PetBone.Mode_pe.FLY;
        this.vec3d = var1;
        this.vec3d2 = var2;
        this.pos = var1;
        this.vec3d3 = var1;
        this.longValue = System.currentTimeMillis();
        this.longValue2 = 700L + (long)(var1.distanceTo(var2) * 90.0);
        this.doubleValue = 1.1 + var1.y - var2.y + var1.distanceTo(var2) * 0.08;
        this.spin = 0.0F;
    }

    public float getSpin() {
        return this.spin;
    }

    public void hold(Vec3d var1) {
        this.modePe = PetBone.Mode_pe.HELD;
        this.vec3d3 = this.pos;
        this.pos = var1;
    }

    public float getAlpha() {
        if (this.modePe != PetBone.Mode_pe.GIVEN) {
            return 1.0F;
        } else {
            long i = System.currentTimeMillis() - this.longValue4;
            return MathHelper.clamp(1.0F - (float)i / 1100.0F, 0.0F, 1.0F);
        }
    }

    public boolean isHeld() {
        return this.modePe == PetBone.Mode_pe.HELD;
    }

    public boolean isLanded() {
        return this.modePe == PetBone.Mode_pe.IDLE;
    }

    public boolean isFlying() {
        return this.modePe == PetBone.Mode_pe.FLY;
    }

    public void deliver(Vec3d var1) {
        this.modePe = PetBone.Mode_pe.GIVEN;
        this.pos = var1.add(0.0, 0.4, 0.0);
        this.vec3d3 = this.pos;
        this.longValue4 = System.currentTimeMillis();
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_pe {
        FLY,
        IDLE,
        HELD,
        GIVEN;
    }
}
