package zelesta.topka.features.module.impl.utils;

import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import zelesta.hud.gui.ModuleToast;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.impl.player.basefinder.FinderReport;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Server Alerts",
    desc = "Combat-tag and claim alerts",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public final class ServerAlerts extends Module {
    private static final Pattern PATTERN = Pattern.compile("\\b(?:in combat|combat[ -]tagged|combat tag|tagged for combat|out of combat)\\b", 2);
    private static final Pattern PATTERN_2 = Pattern.compile(
        "\\b(?:entered (?:a |the )?(?:claim|region)|left (?:a |the )?(?:claim|region)|(?:cannot|can't|may not) build|(?:land|area|region) is protected|claim alert)\\b",
        2
    );
    private final BooleanSetting donutSMPOnly = new BooleanSetting(this, "DonutSMP only", false);
    private final BooleanSetting combatTagMonitor = new BooleanSetting(this, "Combat Tag Monitor", true);
    private final BooleanSetting claimAlerts = new BooleanSetting(this, "Claim Alerts", true);
    private String text;
    private long longValue;

    private void priv_zmx(String var1) {
        long i = System.currentTimeMillis();
        if (!var1.equals(this.text) || i - this.longValue >= 8000L) {
            if (this.combatTagMonitor.getValue() && PATTERN.matcher(var1).find()) {
                ModuleToast.show(ModuleToast.Kind.WARNING, "Combat status", var1);
            } else {
                if (!this.claimAlerts.getValue() || !PATTERN_2.matcher(var1).find()) {
                    return;
                }

                ModuleToast.show(ModuleToast.Kind.INFO, "Claim status", var1);
            }

            this.longValue = i;
            this.text = var1;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent var1) {
        if (!var1.isSend() && var1.getPacket() instanceof GameMessageS2CPacket gamemessages2cpacket) {
            String s = gamemessages2cpacket.content().getString().strip();
            ClientWorld clientworld = mc.world;
            if (clientworld != null && !s.isBlank()) {
                mc.execute(() -> {
                    if (this.isEnabled() && mc.world == clientworld && (!this.donutSMPOnly.getValue() || FinderReport.onDonut())) {
                        this.priv_zmx(s);
                    }
                });
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.text = null;
        this.longValue = 0L;
    }

    @Override
    public void onDisable() {
        this.text = null;
        this.longValue = 0L;
    }
}
