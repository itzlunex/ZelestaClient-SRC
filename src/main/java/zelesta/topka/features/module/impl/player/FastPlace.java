package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.other.TimerUtil;

@ModuleInfo(
    name = "Fast Place",
    desc = "Fast block placing",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class FastPlace extends Module {
    public final NumberSetting delay = new NumberSetting(this, "Delay", 0.0F, 0.0F, 4.0F, 1.0F);
    private final TimerUtil timerUtil11 = new TimerUtil();

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            if (!mc.options.useKey.isPressed()) {
                this.timerUtil11.reset();
            } else if (this.timerUtil11.isReached(100L) && (float)mc.itemUseCooldown > this.delay.getValue()) {
                mc.itemUseCooldown = this.delay.getValue().intValue();
            }
        }
    }
}
