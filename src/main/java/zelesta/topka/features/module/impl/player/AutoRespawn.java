package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.features.module.api.settings.impl.StringSetting;
import zelesta.topka.features.module.impl.combat.AttackAura;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.LegacyTimer;

@ModuleInfo(
    name = "Auto Respawn",
    category = Category.PLAYER,
    desc = "Auto respawns after death"
)
@Environment(EnvType.CLIENT)
public class AutoRespawn extends Module {
    private final NumberSetting delay = new NumberSetting(this, "Delay", 500.0F, 0.0F, 3000.0F, 50.0F);
    private final BooleanSetting disableAttackAura = new BooleanSetting(this, "Disable Attack Aura", false);
    private final StringSetting commandAfterRespawn = new StringSetting(this, "Command after respawn", "");
    private final LegacyTimer legacyTimer6 = new LegacyTimer();
    private boolean flag107;
    private boolean flag108;
    private boolean flag109;

    public static AutoRespawn get() {
        return Modules.get(AutoRespawn.class);
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null) {
            if (mc.player.isAlive()) {
                if (this.flag107 && this.flag108) {
                    this.flag107 = false;
                    this.flag108 = false;
                    String commandAfterRespawn = this.commandAfterRespawn.getValue().trim();
                    if (!commandAfterRespawn.isEmpty()) {
                        this.flag109 = true;
                    }

                    if (this.disableAttackAura.getValue()) {
                        AttackAura attackAura = AttackAura.get();
                        if (attackAura != null && attackAura.isEnabled()) {
                            attackAura.setEnabled(false);
                        }
                    }
                } else {
                    this.flag107 = false;
                    this.flag108 = false;
                }
            } else if (!this.flag107) {
                this.flag107 = true;
                this.flag108 = false;
                this.legacyTimer6.reset();
            } else if (!this.flag108 && this.legacyTimer6.isReached(this.delay.getValue().longValue()) || this.flag108 && this.legacyTimer6.isReached(1000L)) {
                mc.player.requestRespawn();
                this.flag108 = true;
                this.legacyTimer6.reset();
            }

            if (this.flag109 && mc.player.isAlive() && mc.player.networkHandler != null) {
                this.flag109 = false;
                String commandAfterRespawn = this.commandAfterRespawn.getValue().trim();
                if (commandAfterRespawn.startsWith("/")) {
                    mc.player.networkHandler.sendChatCommand(commandAfterRespawn.substring(1));
                } else {
                    mc.player.networkHandler.sendChatMessage(commandAfterRespawn);
                }
            }
        } else {
            this.flag107 = false;
            this.flag108 = false;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.flag107 = false;
        this.flag108 = false;
        this.flag109 = false;
    }

    @Override
    public void onDisable() {
        this.flag107 = false;
        this.flag108 = false;
        this.flag109 = false;
    }
}
