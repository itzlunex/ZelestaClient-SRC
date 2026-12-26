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
    private ServerInfo serverInfo;
    private long longValue;
    private int intValue;

    public AutoReconnect() {
        ScreenEvents.AFTER_INIT.register((AfterInit)(var1, var2, var3, var4) -> {
            if (var2 instanceof DisconnectedScreen) {
                ScreenEvents.afterRender(var2).register((AfterRender)(var1x, var2x, var3x, var4x, var5) -> this.priv_pgg(var2x, var1x.width));
            }
        });
    }

    public static AutoReconnect get() {
        return Modules.get(AutoReconnect.class);
    }

    private void priv_pgg(DrawContext var1, int var2) {
        if (this.isEnabled() && this.showCountdown.getValue() && this.longValue != 0L) {
            long i = Math.max(0L, (this.longValue - System.currentTimeMillis() + 999L) / 1000L);
            var1.drawCenteredTextWithShadow(mc.textRenderer, "Reconnecting in " + i + "s", var2 / 2, 16, -1);
        }
    }

    private void priv_fgg() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ServerInfo serverinfo = minecraftclient.getCurrentServerEntry();
        if (serverinfo == null) {
            if (minecraftclient.currentScreen instanceof DisconnectedScreen && this.serverInfo != null) {
                if (this.intValue < Math.round(this.attempts.getValue())) {
                    long i = System.currentTimeMillis();
                    if (this.longValue == 0L) {
                        this.longValue = i + (long)(this.delay.getValue() * 1000.0F);
                    } else if (i >= this.longValue) {
                        this.longValue = 0L;
                        this.intValue++;
                        ServerInfo serverinfo1 = this.serverInfo;
                        this.serverInfo = null;
                        ConnectScreen.connect(
                            new MultiplayerScreen(new TitleScreen()), minecraftclient, ServerAddress.parse(serverinfo1.address), serverinfo1, false, null
                        );
                        this.serverInfo = serverinfo1;
                    }
                }
            } else {
                this.longValue = 0L;
            }
        } else {
            if (this.serverInfo == null || !serverinfo.address.equalsIgnoreCase(this.serverInfo.address)) {
                this.intValue = 0;
            }

            this.serverInfo = serverinfo;
            this.longValue = 0L;
        }
    }

    public static void tickGlobal() {
        if (Client.get() != null && Client.get().moduleManager() != null) {
            AutoReconnect autoreconnect = get();
            if (autoreconnect != null && autoreconnect.isEnabled()) {
                autoreconnect.priv_fgg();
            }
        }
    }

    private void priv_wgg() {
        this.longValue = 0L;
        this.intValue = 0;
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        this.priv_fgg();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_wgg();
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_wgg();
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        ServerInfo serverinfo = minecraftclient.getCurrentServerEntry();
        if (serverinfo != null && serverinfo.address != null) {
            this.serverInfo = serverinfo;
        }
    }
}
