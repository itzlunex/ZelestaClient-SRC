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
        return FabricLoader.getInstance().getModContainer("zelesta").map(var0 -> var0.getMetadata().getVersion().getFriendlyString()).orElse("dev");
    }

    public static void init() {
        if (!flag) {
            flag = true;
            HudPipelines.register();
            Fonts.preload();
            HudModules.init();
            ClientLifecycleEvents.CLIENT_STARTED.register((ClientStarted)var0 -> {
                GpuInfo.logOnce();
                ConfigStorage.load();
                HudModules.onConfigLoaded();
            });
            ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)var0 -> {
                try {
                    ConfigStorage.save();
                    ConfigStorage.flush();
                } finally {
                    GaussianBlur.close();
                }
            });
            ClientTickEvents.END_CLIENT_TICK.register((EndTick)var0 -> {
                HudModules.onTick();
                ConfigStorage.tick();
            });
            HudRenderCallback.EVENT.register((HudRenderCallback)(var0, var1) -> {
                HudModules.onHud(var0, var1);
                GaussianBlur.flush();
                if (MinecraftClient.getInstance().currentScreen == null) {
                    ModuleToast.render(var0);
                }
            });
            ScreenEvents.AFTER_INIT
                .register(
                    (AfterInit)(var0, var1, var2, var3) -> ScreenEvents.afterRender(var1)
                            .register((AfterRender)(var0x, var1x, var2x, var3x, var4) -> ModuleToast.render(var1x))
                );
            ClientPlayConnectionEvents.JOIN.register((Join)(var0, var1, var2) -> var2.execute(() -> ClickCounter.sessionStarted()));
            ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(var0, var1) -> var1.execute(ClickCounter::sessionEnded));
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
