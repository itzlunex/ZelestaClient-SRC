package zelesta.topka.features.module.impl.render.pet;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PetBone {
    private PetBone.Mode_pe given = PetBone.Mode_pe.GIVEN;
    private Vec3d zero = Vec3d.ZERO;
    private Vec3d pos2 = Vec3d.ZERO;
    private Vec3d pos = Vec3d.ZERO;
    private Vec3d pos3 = Vec3d.ZERO;
    private long lastTime;
    private long longValue2 = 900L;
    private long lastTime2;
    private long lastTime3;
    private double doubleValue = 1.4;
    private float spin;

    public void update() {
        this.pos3 = this.pos;
        long now = System.currentTimeMillis();
        if (this.given == PetBone.Mode_pe.FLY) {
            float clamped = MathHelper.clamp((float)(now - this.lastTime) / (float)this.longValue2, 0.0F, 1.0F);
            this.pos = new Vec3d(
                MathHelper.lerp((double)clamped, this.zero.x, this.pos2.x),
                MathHelper.lerp((double)clamped, this.zero.y, this.pos2.y) + Math.sin((double)clamped * Math.PI) * this.doubleValue,
                MathHelper.lerp((double)clamped, this.zero.z, this.pos2.z)
            );
            this.spin += 22.0F * (1.0F - clamped * 0.6F);
            if (clamped >= 1.0F) {
                this.given = PetBone.Mode_pe.IDLE;
                this.lastTime2 = now;
                this.pos = this.pos2;
                this.pos3 = this.pos2;
            }
        } else if (this.given == PetBone.Mode_pe.GIVEN) {
            this.pos = this.pos.add(0.0, 0.012, 0.0);
        }
    }

    public boolean isDone() {
        return this.given == PetBone.Mode_pe.GIVEN && System.currentTimeMillis() - this.lastTime3 > 1100L;
    }

    public Vec3d getPos(float tickDelta) {
        return new Vec3d(
            MathHelper.lerp((double)tickDelta, this.pos3.x, this.pos.x),
            MathHelper.lerp((double)tickDelta, this.pos3.y, this.pos.y),
            MathHelper.lerp((double)tickDelta, this.pos3.z, this.pos.z)
        );
    }

    public Vec3d getPos() {
        return this.pos;
    }

    public boolean canBeFetched() {
        return this.given == PetBone.Mode_pe.IDLE && System.currentTimeMillis() - this.lastTime2 > 350L;
    }

    public void throwTo(Vec3d pos, Vec3d pos2) {
        this.given = PetBone.Mode_pe.FLY;
        this.zero = pos;
        this.pos2 = pos2;
        this.pos = pos;
        this.pos3 = pos;
        this.lastTime = System.currentTimeMillis();
        this.longValue2 = 700L + (long)(pos.distanceTo(pos2) * 90.0);
        this.doubleValue = 1.1 + pos.y - pos2.y + pos.distanceTo(pos2) * 0.08;
        this.spin = 0.0F;
    }

    public float getSpin() {
        return this.spin;
    }

    public void hold(Vec3d pos) {
        this.given = PetBone.Mode_pe.HELD;
        this.pos3 = this.pos;
        this.pos = pos;
    }

    public float getAlpha() {
        if (this.given != PetBone.Mode_pe.GIVEN) {
            return 1.0F;
        } else {
            long elapsed = System.currentTimeMillis() - this.lastTime3;
            return MathHelper.clamp(1.0F - (float)elapsed / 1100.0F, 0.0F, 1.0F);
        }
    }

    public boolean isHeld() {
        return this.given == PetBone.Mode_pe.HELD;
    }

    public boolean isLanded() {
        return this.given == PetBone.Mode_pe.IDLE;
    }

    public boolean isFlying() {
        return this.given == PetBone.Mode_pe.FLY;
    }

    public void deliver(Vec3d eyePos) {
        this.given = PetBone.Mode_pe.GIVEN;
        this.pos = eyePos.add(0.0, 0.4, 0.0);
        this.pos3 = this.pos;
        this.lastTime3 = System.currentTimeMillis();
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_pe {
        FLY,
        IDLE,
        HELD,
        GIVEN;
    }
}
