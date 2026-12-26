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
    public static RotationComponent.CurrentTask idle = RotationComponent.CurrentTask.IDLE;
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

    public static void update(Rotation rotation, float speed, float returnSpeed, int timeout, int priority) {
        update(rotation, speed, speed, returnSpeed, returnSpeed, timeout, priority, false);
    }

    public static void update(Rotation rotation, float yawSpeed, float pitchSpeed, float yawReturnSpeed, float pitchReturnSpeed, int timeout, int priority, boolean var7) {
        if (currentPriority <= priority) {
            if (idle.equals(RotationComponent.CurrentTask.IDLE) && !var7) {
                if (!FreeLookComponent.active && mc.player != null) {
                    FreeLookComponent.lock(mc.player.getYaw(), mc.player.getPitch());
                } else {
                    FreeLookComponent.active = true;
                }
            }

            currentYawSpeed = yawSpeed;
            currentPitchSpeed = pitchSpeed;
            currentYawReturnSpeed = yawReturnSpeed;
            currentPitchReturnSpeed = pitchReturnSpeed;
            currentTimeout = timeout;
            currentPriority = priority;
            idle = RotationComponent.CurrentTask.AIM;
            targetRotation = rotation;
            updateRotation(rotation, yawSpeed, pitchSpeed);
        }
    }

    public void stopRotation() {
        idle = RotationComponent.CurrentTask.IDLE;
        currentPriority = 0;
        currentTimeout = 0;
        idleTicks = 0;
        FreeLookComponent.forced = false;
        FreeLookComponent.setActive(false);
    }

    public static boolean updateRotation(Rotation rotation, float yawSpeed, float pitchSpeed) {
        if (mc.player == null) {
            return false;
        } else {
            Rotation rotation2 = new Rotation(mc.player);
            float deltaPitch = rotation.pitch - rotation2.pitch;
            float deltaYaw = MathHelper.wrapDegrees(rotation.yaw - rotation2.yaw);
            float f2 = Math.min(Math.abs(deltaYaw), yawSpeed);
            float f3 = Math.min(Math.abs(deltaPitch), pitchSpeed);
            float f4 = mc.player.getYaw() + GcdUtil.getSensitivity(MathHelper.clamp(deltaYaw, -f2, f2));
            mc.player.setYaw(f4);
            mc.player.setHeadYaw(f4);
            mc.player
                .setPitch(
                    MathHelper.clamp(mc.player.getPitch() + GcdUtil.getSensitivity(MathHelper.clamp(deltaPitch, -f3, f3)), -90.0F, 90.0F)
                );
            idleTicks = 0;
            return new Rotation(mc.player).getDelta(rotation) < 1.0F;
        }
    }

    @Subscribe(
        priority = -250
    )
    public void onEventMovement(RenderEvent renderEvent) {
        LivingEntity target = AttackAura.target;
        if (target != null) {
            this.target = target;
        }
    }

    @Subscribe
    public void onEventMovement(MoveInputEvent moveInputEvent) {
        if (idle.equals(RotationComponent.CurrentTask.RESET)) {
            MovementUtil.fixMovement(moveInputEvent, mc.player.getYaw(), mc.gameRenderer.getCamera().getYaw());
        }
    }

    public static boolean isRotating() {
        return !idle.equals(RotationComponent.CurrentTask.IDLE);
    }

    public static void resetParentTimeout() {
        currentTimeout = 0;
        idle = RotationComponent.CurrentTask.IDLE;
        currentPriority = 0;
        idleTicks = 0;
        FreeLookComponent.forced = false;
        FreeLookComponent.setActive(false);
    }

    private void returnToFreeLook() {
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
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.stopRotation();
        resetParentTimeout();
    }

    @Subscribe
    public void onEvent(TickEvent tickEvent) {
        if (idle.equals(RotationComponent.CurrentTask.AIM) && idleTicks > currentTimeout) {
            idle = RotationComponent.CurrentTask.RESET;
        }

        if (idle.equals(RotationComponent.CurrentTask.RESET)) {
            if (!ServerUtil.isHolyWorld() && !ServerUtil.isCopyTime()) {
                this.returnToFreeLook();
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
