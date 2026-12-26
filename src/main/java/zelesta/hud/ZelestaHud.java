package zelesta.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterRender;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zelesta.hud.gui.ModuleToast;
import zelesta.hud.hud.ClickCounter;
import zelesta.hud.hud.TargetTracker;
import zelesta.hud.module.HudModules;
import zelesta.hud.render.font.Fonts;
import zelesta.hud.render.gpu.GaussianBlur;
import zelesta.hud.render.gpu.HudPipelines;
import zelesta.topka.other.config.ConfigStorage;
import zelesta.topka.other.utils.render.GpuInfo;

@Environment(EnvType.CLIENT)
public class ZelestaHud {
    public static final String MOD_ID = "minee";
    public static final Logger LOGGER = LoggerFactory.getLogger("zelesta-HUD");
    private static boolean flag;

    public static String version() {
        return FabricLoader.getInstance().getModContainer("zelesta").map(modContainer -> modContainer.getMetadata().getVersion().getFriendlyString()).orElse("dev");
    }

    public static void init() {
        if (!flag) {
            flag = true;
            HudPipelines.register();
            Fonts.preload();
            HudModules.init();
            ClientLifecycleEvents.CLIENT_STARTED.register((ClientStarted)client -> {
                GpuInfo.logOnce();
                ConfigStorage.load();
                HudModules.onConfigLoaded();
            });
            ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client -> {
                try {
                    ConfigStorage.save();
                    ConfigStorage.flush();
                } finally {
                    GaussianBlur.close();
                }
            });
            ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
                HudModules.onTick();
                ConfigStorage.tick();
            });
            HudRenderCallback.EVENT.register((HudRenderCallback)(penalizedPathLength, renderTickCounter) -> {
                HudModules.onHud(penalizedPathLength, renderTickCounter);
                GaussianBlur.flush();
                if (MinecraftClient.getInstance().currentScreen == null) {
                    ModuleToast.render(penalizedPathLength);
                }
            });
            ScreenEvents.AFTER_INIT
                .register(
                    (AfterInit)(client, screen, var2, var3) -> ScreenEvents.afterRender(screen)
                            .register((AfterRender)(screen2, penalizedPathLength, var2x, var3x, var4) -> ModuleToast.render(penalizedPathLength))
                );
            ClientPlayConnectionEvents.JOIN.register((Join)(networkHandler, packetSender, client) -> client.execute(() -> ClickCounter.sessionStarted()));
            ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(networkHandler, client) -> client.execute(ClickCounter::sessionEnded));
            TargetTracker.register();
            LOGGER.info("[zelesta] HUD stack initialized, {} modules", HudModules.all().size());
        }
    }

    public static String fullVersion() {
        return version();
    }

    public static String uiTest() {
        return null;
    }
}
