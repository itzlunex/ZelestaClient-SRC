package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Avoid",
    desc = "Void fall protection",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class Avoid extends Module {
    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null
            && mc.world != null
            && !mc.player.isSpectator()
            && !(mc.player.getY() >= (double)mc.world.getBottomY())
            && !mc.player.hasVehicle()) {
            mc.player.setVelocity(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
            mc.player.fallDistance = 0.0;
        }
    }
}
