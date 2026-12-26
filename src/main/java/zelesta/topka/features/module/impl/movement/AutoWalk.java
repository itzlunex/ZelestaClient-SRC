package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Auto Walk",
    desc = "Auto walks forward",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class AutoWalk extends Module {
    private final ModeSetting direction = new ModeSetting(this, "Direction", "Forward", "Backward", "Left", "Right");
    private final BooleanSetting disableOnInput = new BooleanSetting(this, "Disable on input", true);

    public static AutoWalk get() {
        return Modules.get(AutoWalk.class);
    }

    private boolean priv_ffb() {
        PlayerInput playerinput = mc.player.input.playerInput;
        String s = this.direction.getValue();
        switch (s) {
            case "Forward":
                if (playerinput.backward() || playerinput.left() || playerinput.right()) {
                    return true;
                }
                break;
            case "Backward":
                if (playerinput.forward() || playerinput.left() || playerinput.right()) {
                    return true;
                }
                break;
            case "Left":
                if (playerinput.forward() || playerinput.backward() || playerinput.right()) {
                    return true;
                }
                break;
            case "Right":
                if (playerinput.forward() || playerinput.backward() || playerinput.left()) {
                    return true;
                }
        }

        return false;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (this.disableOnInput.getValue() && this.priv_ffb()) {
                this.setEnabled(false);
            } else {
                mc.options.forwardKey.setPressed(this.direction.is("Forward"));
                mc.options.backKey.setPressed(this.direction.is("Backward"));
                mc.options.leftKey.setPressed(this.direction.is("Left"));
                mc.options.rightKey.setPressed(this.direction.is("Right"));
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null) {
            mc.options.forwardKey.setPressed(false);
            mc.options.backKey.setPressed(false);
            mc.options.leftKey.setPressed(false);
            mc.options.rightKey.setPressed(false);
        }
    }
}
