package zelesta.topka.features.module.impl.player.basefinder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;

@Environment(EnvType.CLIENT)
public final class BotControls {
    private static final float FLOAT_VALUE = 38.0F;
    private static final int INT_VALUE = 5;
    private boolean flag;
    private boolean flag2;
    private boolean flag3;
    private boolean flag4;
    private boolean flag5;
    private boolean flag6;
    private boolean flag7;
    private boolean taken;

    public void clear() {
        this.flag = this.flag2 = this.flag3 = this.flag4 = this.flag5 = this.flag6 = this.flag7 = false;
    }

    public void apply(MoveInputEvent var1) {
        if (this.taken) {
            float f = (this.flag3 ? 1.0F : 0.0F) - (this.flag4 ? 1.0F : 0.0F);
            float f1 = (this.flag ? 1.0F : 0.0F) - (this.flag2 ? 1.0F : 0.0F);
            var1.setInput(new PlayerInput(this.flag, this.flag2, this.flag3, this.flag4, this.flag5, this.flag6, this.flag7));
            var1.setForward(f1);
            var1.setStrafe(f);
        }
    }

    public void keys(boolean var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6) {
        this.flag = var1;
        this.flag2 = var2;
        this.flag3 = var3;
        this.flag4 = var4;
        this.flag5 = var5;
        this.flag6 = var6;
        this.flag7 = var1 && !var6;
    }

    public void walk(ClientPlayerEntity var1, float var2, boolean var3, boolean var4) {
        float f = MathHelper.wrapDegrees(var2 - var1.getYaw());
        boolean flagx = Math.abs(f) < 67.5F;
        boolean flag1 = Math.abs(f) > 112.5F;
        boolean flag2x = f > 22.5F && f < 157.5F;
        boolean flag3x = f < -22.5F && f > -157.5F;
        this.keys(flagx, flag1, flag3x, flag2x, var3, var4);
        this.flag7 = flagx && !var4 && !var1.isTouchingWater();
    }

    public void take(boolean var1) {
        this.taken = var1;
        if (!var1) {
            this.clear();
        }
    }

    public static float yawTo(double var0, double var2, double var4, double var6) {
        return (float)Math.toDegrees(Math.atan2(-(var4 - var0), var6 - var2));
    }

    public void lookFast(float var1, float var2) {
        RotationComponent.update(new Rotation(var1, MathHelper.clamp(var2, -90.0F, 90.0F)), 180.0F, 180.0F, 2, 5);
    }

    public void sprint(boolean var1) {
        this.flag7 = var1;
    }

    public static float offYaw(ClientPlayerEntity var0, float var1) {
        return Math.abs(MathHelper.wrapDegrees(var1 - var0.getYaw()));
    }

    public boolean taken() {
        return this.taken;
    }

    public void lookAt(ClientPlayerEntity var1, Vec3d var2, boolean var3) {
        Vec3d vec3d = var1.getEyePos();
        double d0 = var2.x - vec3d.x;
        double d1 = var2.y - vec3d.y;
        double d2 = var2.z - vec3d.z;
        float f = (float)Math.toDegrees(Math.atan2(-d0, d2));
        float f1 = (float)(-Math.toDegrees(Math.atan2(d1, Math.hypot(d0, d2))));
        if (var3) {
            this.lookFast(f, f1);
        } else {
            this.look(f, f1);
        }
    }

    public void look(float var1, float var2) {
        RotationComponent.update(new Rotation(var1, MathHelper.clamp(var2, -90.0F, 90.0F)), 38.0F, 38.0F, 2, 5);
    }
}
