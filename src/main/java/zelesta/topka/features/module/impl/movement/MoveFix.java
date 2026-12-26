package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.math.RotationMathUtil;

@ModuleInfo(
    name = "MoveFix",
    desc = "Camera-relative move",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class MoveFix extends Module {
    private static final float FLOAT_VALUE_22 = 2.0F;
    private static final float FLOAT_VALUE_23 = 30.0F;
    private static final float FLOAT_VALUE_24 = 50.0F;
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Free", "Strict");
    public final BooleanSetting global = new BooleanSetting(this, "Global", true);
    public final BooleanSetting keepSprint = new BooleanSetting(this, "Keep sprint", true);
    private float floatValue6;

    public static MoveFix get() {
        return Modules.get(MoveFix.class);
    }

    public void apply(MoveInputEvent moveInputEvent, float yaw, float yaw2) {
        if (!moveInputEvent.isFixed() && mc.player != null) {
            moveInputEvent.setFixed(true);
            float forward = moveInputEvent.getForward();
            float strafe = moveInputEvent.getStrafe();
            if (forward == 0.0F && strafe == 0.0F) {
                this.floatValue6 = 0.0F;
            } else if (!mc.player.isGliding() && !(Math.abs(MathHelper.wrapDegrees(yaw - yaw2)) < 2.0F)) {
                boolean flag = this.mode.is("Strict");
                float f2 = MathHelper.wrapDegrees((float)Math.toDegrees(RotationMathUtil.direction(yaw2, forward, strafe)) + (flag ? 0.0F : this.floatValue6));
                boolean flag1 = this.keepSprint.getValue() && forward > 0.0F && (mc.player.isSprinting() || mc.options.sprintKey.isPressed());
                float forward2 = 0.0F;
                float strafe2 = 0.0F;
                float maxValue = Float.MAX_VALUE;
                float forward3 = 0.0F;
                float strafe3 = 0.0F;
                float maxValue2 = Float.MAX_VALUE;

                for (float forward4 = -1.0F; forward4 <= 1.0F; forward4++) {
                    for (float strafe4 = -1.0F; strafe4 <= 1.0F; strafe4++) {
                        if (forward4 != 0.0F || strafe4 != 0.0F) {
                            float f11 = (float)Math.toDegrees(RotationMathUtil.direction(yaw, forward4, strafe4));
                            float maxValue3 = Math.abs(MathHelper.wrapDegrees(f2 - f11));
                            if (maxValue3 < maxValue) {
                                maxValue = maxValue3;
                                forward2 = forward4;
                                strafe2 = strafe4;
                            }

                            if (forward4 > 0.0F && maxValue3 < maxValue2) {
                                maxValue2 = maxValue3;
                                forward3 = forward4;
                                strafe3 = strafe4;
                            }
                        }
                    }
                }

                if (flag1 && forward2 <= 0.0F && maxValue2 <= 50.0F) {
                    forward2 = forward3;
                    strafe2 = strafe3;
                }

                float f13 = (float)Math.toDegrees(RotationMathUtil.direction(yaw, forward2, strafe2));
                this.floatValue6 = flag ? 0.0F : MathHelper.clamp(MathHelper.wrapDegrees(f2 - f13), -30.0F, 30.0F);
                moveInputEvent.setForward(forward2);
                moveInputEvent.setStrafe(strafe2);
            } else {
                this.floatValue6 = 0.0F;
            }
        }
    }

    @Subscribe(
        priority = -500
    )
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (mc.player != null && this.global.getValue() && RotationComponent.isRotating()) {
            this.apply(moveInputEvent, mc.player.getYaw(), mc.gameRenderer.getCamera().getYaw());
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.floatValue6 = 0.0F;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.floatValue6 = 0.0F;
    }
}
