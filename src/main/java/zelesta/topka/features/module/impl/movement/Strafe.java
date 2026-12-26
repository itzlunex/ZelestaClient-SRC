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
    private boolean flag;
    private float floatValue;

    public static Strafe get() {
        return Modules.get(Strafe.class);
    }

    @Subscribe(
        priority = 250
    )
    public void onMoveInput(MoveInputEvent var1) {
        if (this.flag && mc.player != null && this.mode.is("Legit")) {
            this.flag = false;
            MoveFix.get().apply(var1, mc.player.getYaw(), this.floatValue);
        }
    }

    private static float priv_mfu(boolean var0, boolean var1) {
        return var0 == var1 ? 0.0F : (var0 ? 1.0F : -1.0F);
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (!this.mode.is("Matrix")) {
                this.flag = false;
                if (AttackAura.target == null && !mc.player.isGliding()) {
                    float f1 = priv_mfu(mc.options.forwardKey.isPressed(), mc.options.backKey.isPressed());
                    float f2 = priv_mfu(mc.options.leftKey.isPressed(), mc.options.rightKey.isPressed());
                    if ((f1 != 0.0F || f2 != 0.0F) && (!(f1 > 0.0F) || f2 != 0.0F)) {
                        this.floatValue = Rotation.cameraYaw();
                        float f = MovementUtil.calcMoveYaw(this.floatValue, f1, f2);
                        RotationComponent.update(new Rotation(f, Rotation.cameraPitch()), 180.0F, 45.0F, 0, 15);
                        this.flag = true;
                    }
                }
            } else {
                boolean flagx = this.damageBoost.getValue() && mc.player.hurtTime > 0;
                if (MovementUtil.isMoving()) {
                    MovementUtil.setSpeed((double)(this.speed.getValue() * 1.5F * (flagx ? 1.0F + this.boostPower.getValue() * 0.5F : 1.0F)));
                } else {
                    Vec3d vec3d = mc.player.getVelocity();
                    mc.player.setVelocity(0.0, vec3d.y, 0.0);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.flag = false;
    }
}
