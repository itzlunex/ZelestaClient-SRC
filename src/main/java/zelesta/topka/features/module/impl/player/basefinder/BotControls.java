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
    private boolean isTouchingWater;
    private boolean flag6;
    private boolean flag7;
    private boolean taken;

    public void clear() {
        this.flag = this.flag2 = this.flag3 = this.flag4 = this.isTouchingWater = this.flag6 = this.flag7 = false;
    }

    public void apply(MoveInputEvent moveInputEvent) {
        if (this.taken) {
            float strafe = (this.flag3 ? 1.0F : 0.0F) - (this.flag4 ? 1.0F : 0.0F);
            float forward = (this.flag ? 1.0F : 0.0F) - (this.flag2 ? 1.0F : 0.0F);
            moveInputEvent.setInput(new PlayerInput(this.flag, this.flag2, this.flag3, this.flag4, this.isTouchingWater, this.flag6, this.flag7));
            moveInputEvent.setForward(forward);
            moveInputEvent.setStrafe(strafe);
        }
    }

    public void keys(boolean var1, boolean var2, boolean var3, boolean var4, boolean isTouchingWater, boolean var6) {
        this.flag = var1;
        this.flag2 = var2;
        this.flag3 = var3;
        this.flag4 = var4;
        this.isTouchingWater = isTouchingWater;
        this.flag6 = var6;
        this.flag7 = var1 && !var6;
    }

    public void walk(ClientPlayerEntity player, float angle, boolean isTouchingWater, boolean var4) {
        float deltaYaw = MathHelper.wrapDegrees(angle - player.getYaw());
        boolean flagx = Math.abs(deltaYaw) < 67.5F;
        boolean flag1 = Math.abs(deltaYaw) > 112.5F;
        boolean flag2x = deltaYaw > 22.5F && deltaYaw < 157.5F;
        boolean flag3x = deltaYaw < -22.5F && deltaYaw > -157.5F;
        this.keys(flagx, flag1, flag3x, flag2x, isTouchingWater, var4);
        this.flag7 = flagx && !var4 && !player.isTouchingWater();
    }

    public void take(boolean taken) {
        this.taken = taken;
        if (!taken) {
            this.clear();
        }
    }

    public static float yawTo(double x, double z, double x2, double z2) {
        return (float)Math.toDegrees(Math.atan2(-(x2 - x), z2 - z));
    }

    public void lookFast(float angle, float var2) {
        RotationComponent.update(new Rotation(angle, MathHelper.clamp(var2, -90.0F, 90.0F)), 180.0F, 180.0F, 2, 5);
    }

    public void sprint(boolean var1) {
        this.flag7 = var1;
    }

    public static float offYaw(ClientPlayerEntity player, float angle) {
        return Math.abs(MathHelper.wrapDegrees(angle - player.getYaw()));
    }

    public boolean taken() {
        return this.taken;
    }

    public void lookAt(ClientPlayerEntity player, Vec3d pos, boolean var3) {
        Vec3d eyePos = player.getEyePos();
        double deltaX = pos.x - eyePos.x;
        double deltaY = pos.y - eyePos.y;
        double deltaZ = pos.z - eyePos.z;
        float angle = (float)Math.toDegrees(Math.atan2(-deltaX, deltaZ));
        float f1 = (float)(-Math.toDegrees(Math.atan2(deltaY, Math.hypot(deltaX, deltaZ))));
        if (var3) {
            this.lookFast(angle, f1);
        } else {
            this.look(angle, f1);
        }
    }

    public void look(float angle, float var2) {
        RotationComponent.update(new Rotation(angle, MathHelper.clamp(var2, -90.0F, 90.0F)), 38.0F, 38.0F, 2, 5);
    }
}
