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
    private static final float FLOAT_VALUE = 2.0F;
    private static final float FLOAT_VALUE_2 = 30.0F;
    private static final float FLOAT_VALUE_3 = 50.0F;
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Free", "Strict");
    public final BooleanSetting global = new BooleanSetting(this, "Global", true);
    public final BooleanSetting keepSprint = new BooleanSetting(this, "Keep sprint", true);
    private float floatValue;

    public static MoveFix get() {
        return Modules.get(MoveFix.class);
    }

    public void apply(MoveInputEvent var1, float var2, float var3) {
        if (!var1.isFixed() && mc.player != null) {
            var1.setFixed(true);
            float f = var1.getForward();
            float f1 = var1.getStrafe();
            if (f == 0.0F && f1 == 0.0F) {
                this.floatValue = 0.0F;
            } else if (!mc.player.isGliding() && !(Math.abs(MathHelper.wrapDegrees(var2 - var3)) < 2.0F)) {
                boolean flag = this.mode.is("Strict");
                float f2 = MathHelper.wrapDegrees((float)Math.toDegrees(RotationMathUtil.direction(var3, f, f1)) + (flag ? 0.0F : this.floatValue));
                boolean flag1 = this.keepSprint.getValue() && f > 0.0F && (mc.player.isSprinting() || mc.options.sprintKey.isPressed());
                float f3 = 0.0F;
                float f4 = 0.0F;
                float f5 = Float.MAX_VALUE;
                float f6 = 0.0F;
                float f7 = 0.0F;
                float f8 = Float.MAX_VALUE;

                for (float f9 = -1.0F; f9 <= 1.0F; f9++) {
                    for (float f10 = -1.0F; f10 <= 1.0F; f10++) {
                        if (f9 != 0.0F || f10 != 0.0F) {
                            float f11 = (float)Math.toDegrees(RotationMathUtil.direction(var2, f9, f10));
                            float f12 = Math.abs(MathHelper.wrapDegrees(f2 - f11));
                            if (f12 < f5) {
                                f5 = f12;
                                f3 = f9;
                                f4 = f10;
                            }

                            if (f9 > 0.0F && f12 < f8) {
                                f8 = f12;
                                f6 = f9;
                                f7 = f10;
                            }
                        }
                    }
                }

                if (flag1 && f3 <= 0.0F && f8 <= 50.0F) {
                    f3 = f6;
                    f4 = f7;
                }

                float f13 = (float)Math.toDegrees(RotationMathUtil.direction(var2, f3, f4));
                this.floatValue = flag ? 0.0F : MathHelper.clamp(MathHelper.wrapDegrees(f2 - f13), -30.0F, 30.0F);
                var1.setForward(f3);
                var1.setStrafe(f4);
            } else {
                this.floatValue = 0.0F;
            }
        }
    }

    @Subscribe(
        priority = -500
    )
    public void onMoveInput(MoveInputEvent var1) {
        if (mc.player != null && this.global.getValue() && RotationComponent.isRotating()) {
            this.apply(var1, mc.player.getYaw(), mc.gameRenderer.getCamera().getYaw());
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.floatValue = 0.0F;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.floatValue = 0.0F;
    }
}
