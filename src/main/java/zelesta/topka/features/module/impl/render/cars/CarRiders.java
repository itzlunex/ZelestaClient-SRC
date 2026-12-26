package zelesta.topka.features.module.impl.render.cars;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CarRiders {
    private CarRiders.Mode_rj state = CarRiders.Mode_rj.ABSENT;
    private float floatValue;
    private float floatValue2;
    private float yaw;
    private float yaw2;
    private float speed;
    private float steering;
    private float floatValue5;
    private float floatValue6 = 0.45F;

    public float steering() {
        return this.steering;
    }

    public void summon(float yaw) {
        this.state = CarRiders.Mode_rj.PARKED;
        this.floatValue = this.floatValue2 = this.speed = this.steering = this.floatValue5 = 0.0F;
        this.yaw = this.yaw2 = yaw;
    }

    public boolean riding() {
        return this.state == CarRiders.Mode_rj.RIDING;
    }

    private static float approach(float var0, float var1, float var2) {
        return var0 < var1 ? Math.min(var1, var0 + var2) : Math.max(var1, var0 - var2);
    }

    public boolean enter(boolean canEnter, float var2) {
        if (this.state == CarRiders.Mode_rj.PARKED && canEnter) {
            this.state = CarRiders.Mode_rj.RIDING;
            this.floatValue6 = Math.max(0.1F, var2);
            return true;
        } else {
            return false;
        }
    }

    public boolean enter(boolean canEnter) {
        return this.enter(canEnter, 0.45F);
    }

    public void clear() {
        this.state = CarRiders.Mode_rj.ABSENT;
        this.floatValue = this.floatValue2 = this.speed = this.steering = this.floatValue5 = 0.0F;
    }

    public static float wrap(float deltaYaw) {
        return ((deltaYaw + 180.0F) % 360.0F + 360.0F) % 360.0F - 180.0F;
    }

    public float time(float partialTick) {
        return this.floatValue5 + Math.clamp(partialTick, 0.0F, 1.0F) * 0.05F;
    }

    public CarRiders.Mode_rj state() {
        return this.state;
    }

    public boolean visible() {
        return this.state != CarRiders.Mode_rj.ABSENT;
    }

    public void tick(float var1, float var2, float var3, boolean var4) {
        this.tick(var1, var2, var3, var4, 12.0F);
    }

    public void tick(float var1, float var2, float var3, boolean var4, float var5) {
        if (this.visible() && Float.isFinite(var1) && !(var1 <= 0.0F)) {
            float f = Math.min(var1, 0.1F);
            this.floatValue5 += f;
            this.floatValue2 = this.floatValue;
            this.yaw2 = this.yaw;
            float f1 = this.riding() ? 1.0F : 0.0F;
            this.floatValue = var4 ? f1 : approach(this.floatValue, f1, f / (this.riding() ? this.floatValue6 : 0.45F));
            float clamped = this.riding() && Float.isFinite(var2) ? Math.clamp(var2, 0.0F, 40.0F) : 0.0F;
            this.speed = this.speed + (clamped - this.speed) * (1.0F - (float)Math.exp((double)(-f * 9.0F)));
            float f3 = this.riding() && Float.isFinite(var3) ? wrap(var3 - this.yaw) : 0.0F;
            float clamped2 = Float.isFinite(var5) ? Math.clamp(var5, 1.0F, 30.0F) : 12.0F;
            float f5 = f3 * (1.0F - (float)Math.exp((double)(-f * clamped2)));
            this.yaw += f5;
            this.steering = this.steering + (Math.clamp(f3 / 40.0F, -1.0F, 1.0F) - this.steering) * (1.0F - (float)Math.exp((double)(-f * 8.0F)));
        }
    }

    public float speed() {
        return this.speed;
    }

    public void tickDriving(float var1, float var2, float var3, float var4, boolean var5) {
        this.tick(var1, var2, var3, var5);
        if (this.riding() && Float.isFinite(var1) && !(var1 <= 0.0F)) {
            if (Float.isFinite(var3)) {
                this.yaw = this.yaw2 + wrap(var3 - this.yaw2);
            }

            if (Float.isFinite(var4)) {
                this.steering = Math.clamp(var4, -1.0F, 1.0F);
            }
        }
    }

    public void leave() {
        if (this.state == CarRiders.Mode_rj.RIDING) {
            this.state = CarRiders.Mode_rj.PARKED;
        }
    }

    public float boarding(float partialTick) {
        return this.floatValue2 + (this.floatValue - this.floatValue2) * Math.clamp(partialTick, 0.0F, 1.0F);
    }

    public float yaw(float partialTick) {
        return this.yaw2 + wrap(this.yaw - this.yaw2) * Math.clamp(partialTick, 0.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public static enum Mode_rj {
        ABSENT,
        PARKED,
        RIDING;
    }
}
