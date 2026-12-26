package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "Strafe",
    desc = "Omnidirectional sprint",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Strafe extends Module {
    public final ModeSetting mode = new ModeSetting(this, "Mode", "Legit", "Matrix");
    public final NumberSetting speed = new NumberSetting(this, "Speed", 0.42F, 0.0F, 1.0F, 0.01F).setVisible(() -> this.mode.is("Matrix"));
    public final BooleanSetting damageBoost = new BooleanSetting(this, "Damage boost", true).setVisible(() -> this.mode.is("Matrix"));
    public final NumberSetting boostPower = new NumberSetting(this, "Boost power", 0.7F, 0.1F, 3.0F, 0.1F)
        .setVisible(() -> this.mode.is("Matrix") && this.damageBoost.getValue());
    private boolean flag87;
    private float floatValue8;

    public static Strafe get() {
        return Modules.get(Strafe.class);
    }

    @Subscribe(
        priority = 250
    )
    public void onMoveInput(MoveInputEvent moveInputEvent) {
        if (this.flag87 && mc.player != null && this.mode.is("Legit")) {
            this.flag87 = false;
            MoveFix.get().apply(moveInputEvent, mc.player.getYaw(), this.floatValue8);
        }
    }

    private static float axisInput(boolean isPressed, boolean isPressed2) {
        return isPressed == isPressed2 ? 0.0F : (isPressed ? 1.0F : -1.0F);
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            if (!this.mode.is("Matrix")) {
                this.flag87 = false;
                if (AttackAura.target == null && !mc.player.isGliding()) {
                    float forward = axisInput(mc.options.forwardKey.isPressed(), mc.options.backKey.isPressed());
                    float strafe = axisInput(mc.options.leftKey.isPressed(), mc.options.rightKey.isPressed());
                    if ((forward != 0.0F || strafe != 0.0F) && (!(forward > 0.0F) || strafe != 0.0F)) {
                        this.floatValue8 = Rotation.cameraYaw();
                        float yaw = MovementUtil.calcMoveYaw(this.floatValue8, forward, strafe);
                        RotationComponent.update(new Rotation(yaw, Rotation.cameraPitch()), 180.0F, 45.0F, 0, 15);
                        this.flag87 = true;
                    }
                }
            } else {
                boolean flagx = this.damageBoost.getValue() && mc.player.hurtTime > 0;
                if (MovementUtil.isMoving()) {
                    MovementUtil.setSpeed((double)(this.speed.getValue() * 1.5F * (flagx ? 1.0F + this.boostPower.getValue() * 0.5F : 1.0F)));
                } else {
                    Vec3d velocity = mc.player.getVelocity();
                    mc.player.setVelocity(0.0, velocity.y, 0.0);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag87 = false;
    }
}
