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
    private static final Pattern PATTERN_6 = Pattern.compile("\\b(?:in combat|combat[ -]tagged|combat tag|tagged for combat|out of combat)\\b", 2);
    private static final Pattern PATTERN_7 = Pattern.compile(
        "\\b(?:entered (?:a |the )?(?:claim|region)|left (?:a |the )?(?:claim|region)|(?:cannot|can't|may not) build|(?:land|area|region) is protected|claim alert)\\b",
        2
    );
    private final BooleanSetting donutSMPOnly = new BooleanSetting(this, "DonutSMP only", false);
    private final BooleanSetting combatTagMonitor = new BooleanSetting(this, "Combat Tag Monitor", true);
    private final BooleanSetting claimAlerts = new BooleanSetting(this, "Claim Alerts", true);
    private String text;
    private long lastTime71;

    private void handleMessage(String text) {
        long now = System.currentTimeMillis();
        if (!text.equals(this.text) || now - this.lastTime71 >= 8000L) {
            if (this.combatTagMonitor.getValue() && PATTERN_6.matcher(text).find()) {
                ModuleToast.show(ModuleToast.Kind.WARNING, "Combat status", text);
            } else {
                if (!this.claimAlerts.getValue() || !PATTERN_7.matcher(text).find()) {
                    return;
                }

                ModuleToast.show(ModuleToast.Kind.INFO, "Claim status", text);
            }

            this.lastTime71 = now;
            this.text = text;
        }
    }

    @Subscribe
    public void onPacket(PacketEvent packetEvent) {
        if (!packetEvent.isSend() && packetEvent.getPacket() instanceof GameMessageS2CPacket gameMessageS2CPacket) {
            String text = gameMessageS2CPacket.content().getString().strip();
            ClientWorld world = mc.world;
            if (world != null && !text.isBlank()) {
                mc.execute(() -> {
                    if (this.isEnabled() && mc.world == world && (!this.donutSMPOnly.getValue() || FinderReport.onDonut())) {
                        this.handleMessage(text);
                    }
                });
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.text = null;
        this.lastTime71 = 0L;
    }

    @Override
    public void onDisable() {
        this.text = null;
        this.lastTime71 = 0L;
    }
}
