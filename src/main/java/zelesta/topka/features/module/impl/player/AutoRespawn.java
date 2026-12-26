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
    private final LegacyTimer legacyTimer = new LegacyTimer();
    private boolean flag;
    private boolean flag2;
    private boolean flag3;

    public static AutoRespawn get() {
        return Modules.get(AutoRespawn.class);
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null) {
            if (mc.player.isAlive()) {
                if (this.flag && this.flag2) {
                    this.flag = false;
                    this.flag2 = false;
                    String s = this.commandAfterRespawn.getValue().trim();
                    if (!s.isEmpty()) {
                        this.flag3 = true;
                    }

                    if (this.disableAttackAura.getValue()) {
                        AttackAura attackaura = AttackAura.get();
                        if (attackaura != null && attackaura.isEnabled()) {
                            attackaura.setEnabled(false);
                        }
                    }
                } else {
                    this.flag = false;
                    this.flag2 = false;
                }
            } else if (!this.flag) {
                this.flag = true;
                this.flag2 = false;
                this.legacyTimer.reset();
            } else if (!this.flag2 && this.legacyTimer.isReached(this.delay.getValue().longValue()) || this.flag2 && this.legacyTimer.isReached(1000L)) {
                mc.player.requestRespawn();
                this.flag2 = true;
                this.legacyTimer.reset();
            }

            if (this.flag3 && mc.player.isAlive() && mc.player.networkHandler != null) {
                this.flag3 = false;
                String s1 = this.commandAfterRespawn.getValue().trim();
                if (s1.startsWith("/")) {
                    mc.player.networkHandler.sendChatCommand(s1.substring(1));
                } else {
                    mc.player.networkHandler.sendChatMessage(s1);
                }
            }
        } else {
            this.flag = false;
            this.flag2 = false;
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.flag = false;
        this.flag2 = false;
        this.flag3 = false;
    }

    @Override
    public void onDisable() {
        this.flag = false;
        this.flag2 = false;
        this.flag3 = false;
    }
}
