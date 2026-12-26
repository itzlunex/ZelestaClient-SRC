package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;

@ModuleInfo(
    name = "Auto Reconnect",
    desc = "Rejoins after disconnect",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AutoReconnect extends Module {
    private final NumberSetting delay = new NumberSetting(this, "Delay", 5.0F, 1.0F, 60.0F, 1.0F);
    private final NumberSetting attempts = new NumberSetting(this, "Attempts", 10.0F, 1.0F, 50.0F, 1.0F);
    private final BooleanSetting showCountdown = new BooleanSetting(this, "Show countdown", true);
    private ServerInfo currentServerEntry;
    private long longValue14;
    private int intValue92;

    public AutoReconnect() {
        ScreenEvents.AFTER_INIT.register((AfterInit)(client, screen, var3, var4) -> {
            if (screen instanceof DisconnectedScreen) {
                ScreenEvents.afterRender(screen).register((AfterRender)(screen2, context, var3x, var4x, var5) -> this.drawCountdown(context, screen2.width));
            }
        });
    }

    public static AutoReconnect get() {
        return Modules.get(AutoReconnect.class);
    }

    private void drawCountdown(DrawContext context, int width) {
        if (this.isEnabled() && this.showCountdown.getValue() && this.longValue14 != 0L) {
            long i = Math.max(0L, (this.longValue14 - System.currentTimeMillis() + 999L) / 1000L);
            context.drawCenteredTextWithShadow(mc.textRenderer, "Reconnecting in " + i + "s", width / 2, 16, -1);
        }
    }

    private void reconnect() {
        MinecraftClient client = MinecraftClient.getInstance();
        ServerInfo currentServerEntry = client.getCurrentServerEntry();
        if (currentServerEntry == null) {
            if (client.currentScreen instanceof DisconnectedScreen && this.currentServerEntry != null) {
                if (this.intValue92 < Math.round(this.attempts.getValue())) {
                    long now = System.currentTimeMillis();
                    if (this.longValue14 == 0L) {
                        this.longValue14 = now + (long)(this.delay.getValue() * 1000.0F);
                    } else if (now >= this.longValue14) {
                        this.longValue14 = 0L;
                        this.intValue92++;
                        ServerInfo currentServerEntry2 = this.currentServerEntry;
                        this.currentServerEntry = null;
                        ConnectScreen.connect(
                            new MultiplayerScreen(new TitleScreen()), client, ServerAddress.parse(currentServerEntry2.address), currentServerEntry2, false, null
                        );
                        this.currentServerEntry = currentServerEntry2;
                    }
                }
            } else {
                this.longValue14 = 0L;
            }
        } else {
            if (this.currentServerEntry == null || !currentServerEntry.address.equalsIgnoreCase(this.currentServerEntry.address)) {
                this.intValue92 = 0;
            }

            this.currentServerEntry = currentServerEntry;
            this.longValue14 = 0L;
        }
    }

    public static void tickGlobal() {
        if (Client.get() != null && Client.get().moduleManager() != null) {
            AutoReconnect autoReconnect = get();
            if (autoReconnect != null && autoReconnect.isEnabled()) {
                autoReconnect.reconnect();
            }
        }
    }

    private void resetState() {
        this.longValue14 = 0L;
        this.intValue92 = 0;
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        this.reconnect();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.resetState();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.resetState();
        MinecraftClient client = MinecraftClient.getInstance();
        ServerInfo currentServerEntry = client.getCurrentServerEntry();
        if (currentServerEntry != null && currentServerEntry.address != null) {
            this.currentServerEntry = currentServerEntry;
        }
    }
}
