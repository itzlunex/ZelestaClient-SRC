package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.impl.combat.AutoTotem;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.player.KeyUtil;

@ModuleInfo(
    name = "Sprint",
    desc = "Automatic sprint",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Sprint extends Module {
    public int tick;

    public static Sprint get() {
        return Modules.get(Sprint.class);
    }

    @Subscribe
    public void onEvent(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null) {
            if (!mc.player.isAlive()) {
                this.tick += 2;
            }

            if (this.tick == 0 && !AutoTotem.get().holdsSprint()) {
                boolean flag = mc.player.horizontalCollision && !mc.player.collidedSoftly;
                boolean flag1 = mc.player.isSneaking() && !mc.player.isSwimming();
                if (!flag && mc.player.forwardSpeed > 0.0F) {
                    boolean var5 = true;
                } else {
                    boolean var4 = false;
                }

                if (!flag1) {
                    mc.options.sprintKey.setPressed(true);
                }
            } else {
                mc.player.setSprinting(false);
                mc.options.sprintKey.setPressed(false);
                if (this.tick != 0) {
                    this.tick--;
                }
            }
        }
    }

    @Subscribe
    public void onEvent(WorldLoadEvent worldLoadEvent) {
        this.tick += 4;
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null) {
            mc.player.setSprinting(false);
            KeyUtil.restore(mc.options.sprintKey);
        }
    }
}
