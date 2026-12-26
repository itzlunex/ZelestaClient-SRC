package zelesta.topka.other.manager.rotation;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.RenderEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.animation.EasedAnimation;
import zelesta.topka.other.utils.math.GcdUtil;
import zelesta.topka.other.utils.other.ServerUtil;
import zelesta.topka.other.utils.player.MovementUtil;

@Environment(EnvType.CLIENT)
public class RotationComponent extends Component {
    public static RotationComponent.CurrentTask currentTask = RotationComponent.CurrentTask.IDLE;
    public static float currentYawSpeed;
    public static float currentPitchSpeed;
    public static float currentYawReturnSpeed;
    public static float currentPitchReturnSpeed;
    public static int currentPriority;
    public static int currentTimeout;
    public static int idleTicks;
    public static Rotation targetRotation;
    public LivingEntity target = null;
    public EasedAnimation alpha = new EasedAnimation();

    public static void update(Rotation var0, float var1, float var2, int var3, int var4) {
        update(var0, var1, var1, var2, var2, var3, var4, false);
    }

    public static void update(Rotation var0, float var1, float var2, float var3, float var4, int var5, int var6, boolean var7) {
        if (currentPriority <= var6) {
            if (currentTask.equals(RotationComponent.CurrentTask.IDLE) && !var7) {
                if (!FreeLookComponent.active && mc.player != null) {
                    FreeLookComponent.lock(mc.player.getYaw(), mc.player.getPitch());
                } else {
                    FreeLookComponent.active = true;
                }
            }

            currentYawSpeed = var1;
            currentPitchSpeed = var2;
            currentYawReturnSpeed = var3;
            currentPitchReturnSpeed = var4;
            currentTimeout = var5;
            currentPriority = var6;
            currentTask = RotationComponent.CurrentTask.AIM;
            targetRotation = var0;
            updateRotation(var0, var1, var2);
        }
    }

    public void stopRotation() {
        currentTask = RotationComponent.CurrentTask.IDLE;
        currentPriority = 0;
        currentTimeout = 0;
        idleTicks = 0;
        FreeLookComponent.forced = false;
        FreeLookComponent.setActive(false);
    }

    public static boolean updateRotation(Rotation var0, float var1, float var2) {
        if (mc.player == null) {
            return false;
        } else {
            Rotation rotation = new Rotation(mc.player);
            float f = var0.pitch - rotation.pitch;
            float f1 = MathHelper.wrapDegrees(var0.yaw - rotation.yaw);
            float f2 = Math.min(Math.abs(f1), var1);
            float f3 = Math.min(Math.abs(f), var2);
            float f4 = mc.player.getYaw() + GcdUtil.getSensitivity(MathHelper.clamp(f1, -f2, f2));
            mc.player.setYaw(f4);
            mc.player.setHeadYaw(f4);
            mc.player
                .setPitch(
                    MathHelper.clamp(mc.player.getPitch() + GcdUtil.getSensitivity(MathHelper.clamp(f, -f3, f3)), -90.0F, 90.0F)
                );
            idleTicks = 0;
            return new Rotation(mc.player).getDelta(var0) < 1.0F;
        }
    }

    @Subscribe(
        priority = -250
    )
    public void onEventMovement(RenderEvent var1) {
        LivingEntity livingentity = AttackAura.target;
        if (livingentity != null) {
            this.target = livingentity;
        }
    }

    @Subscribe
    public void onEventMovement(MoveInputEvent var1) {
        if (currentTask.equals(RotationComponent.CurrentTask.RESET)) {
            MovementUtil.fixMovement(var1, mc.player.getYaw(), mc.gameRenderer.getCamera().getYaw());
        }
    }

    public static boolean isRotating() {
        return !currentTask.equals(RotationComponent.CurrentTask.IDLE);
    }

    public static void resetParentTimeout() {
        currentTimeout = 0;
        currentTask = RotationComponent.CurrentTask.IDLE;
        currentPriority = 0;
        idleTicks = 0;
        FreeLookComponent.forced = false;
        FreeLookComponent.setActive(false);
    }

    private void priv_zoi() {
        Rotation rotation = new Rotation(FreeLookComponent.freeYaw, FreeLookComponent.freePitch);
        if (ServerUtil.isHolyWorld() || currentYawReturnSpeed <= 0.001F || currentPitchReturnSpeed <= 0.001F) {
            this.stopRotation();
        } else if (updateRotation(rotation, currentYawReturnSpeed, currentPitchReturnSpeed)) {
            this.stopRotation();
        }
    }

    public static float easedSpeed(float var0, float var1, float var2) {
        return MathHelper.clamp(var0 * var2, var1, 180.0F);
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.stopRotation();
        resetParentTimeout();
    }

    @Subscribe
    public void onEvent(TickEvent var1) {
        if (currentTask.equals(RotationComponent.CurrentTask.AIM) && idleTicks > currentTimeout) {
            currentTask = RotationComponent.CurrentTask.RESET;
        }

        if (currentTask.equals(RotationComponent.CurrentTask.RESET)) {
            if (!ServerUtil.isHolyWorld() && !ServerUtil.isCopyTime()) {
                this.priv_zoi();
            } else {
                this.stopRotation();
            }
        }

        idleTicks++;
    }

    @Environment(EnvType.CLIENT)
    public static enum CurrentTask {
        AIM,
        RESET,
        IDLE;
    }
}
