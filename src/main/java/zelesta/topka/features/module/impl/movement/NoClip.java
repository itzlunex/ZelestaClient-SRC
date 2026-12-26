package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.player.MovementUtil;

@ModuleInfo(
    name = "No Clip",
    desc = "Walk inside blocks",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class NoClip extends Module {
    private final BooleanSetting onlyInBlocks = new BooleanSetting(this, "Only in blocks", true);
    private final BooleanSetting customSpeed = new BooleanSetting(this, "Custom speed", false);
    private final NumberSetting speed = new NumberSetting(this, "Speed", 1.0F, 0.5F, 5.0F, 0.5F).setVisible(this.customSpeed::getValue);

    public static NoClip get() {
        return Modules.get(NoClip.class);
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            boolean hasNext = mc.world.getBlockCollisions(mc.player, mc.player.getBoundingBox()).iterator().hasNext();
            boolean noClip = !this.onlyInBlocks.getValue() || hasNext;
            mc.player.noClip = noClip;
            if (noClip && this.customSpeed.getValue() && hasNext && MovementUtil.isMoving()) {
                MovementUtil.setSpeed((double)this.speed.getValue().floatValue() / 10.0);
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null) {
            mc.player.noClip = false;
        }
    }
}
