package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Air Jump",
    desc = "Jump in mid-air",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class AirJump extends Module {
    private final BooleanSetting maintainLevel = new BooleanSetting(this, "Maintain level", true);
    private int blockY;

    public static AirJump get() {
        return Modules.get(AirJump.class);
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null
            && !mc.player.isOnGround()
            && mc.options.jumpKey.isPressed()
            && (!this.maintainLevel.getValue() || mc.player.getBlockY() == this.blockY)) {
            mc.player.jump();
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.blockY = mc.player != null ? mc.player.getBlockY() : 0;
    }
}
