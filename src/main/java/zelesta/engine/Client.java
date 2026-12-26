package zelesta.engine;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.minecraft.client.network.AllowedAddressResolver;
import org.slf4j.LoggerFactory;
import zelesta.hud.ZelestaHud;
import zelesta.topka.features.command.CommandManager;
import zelesta.topka.features.cosmetic.CosmeticsManager;
import zelesta.topka.features.module.api.ModuleManager;
import zelesta.topka.features.module.impl.render.cars.CarEngineSound;
import zelesta.topka.features.module.impl.render.emotes.EmotePropRenderer;
import zelesta.topka.other.boot.FreezeWatchdog;
import zelesta.topka.other.config.ConfigImporter;
import zelesta.topka.other.config.ConfigManager;
import zelesta.topka.other.event.EventBus;
import zelesta.topka.other.inventorypreset.InventoryPresetManager;
import zelesta.topka.other.lang.Lang;
import zelesta.topka.other.manager.ComponentManager;
import zelesta.topka.other.manager.FriendManager;
import zelesta.topka.other.manager.PresenceManager;
import zelesta.topka.other.proxy.ProxyManager;
import zelesta.topka.other.screen.clickgui.ClickGuiScreen;
import zelesta.topka.other.screen.clickgui.GuiIcons;
import zelesta.topka.other.theme.CustomThemeManager;
import zelesta.topka.other.theme.GuiManager;
import zelesta.topka.other.utils.render.Render2D;
import zelesta.topka.other.utils.render.font.FontInitializer;

@Environment(EnvType.CLIENT)
public class Client implements ClientModInitializer {
    public static Client get;
    private static final EventBus EVENT_HANDLER = EventBus.threadSafe();
    private ModuleManager moduleManager;
    private Render2D render2D;
    private ClickGuiScreen clickGuiScreen;
    private ComponentManager componentManager;
    private CommandManager commandManager;
    private ConfigManager configManager;
    private FriendManager friendManager;
    private InventoryPresetManager inventoryPresetManager;
    private ProxyManager proxyManager;
    public static String build = "5.0";
    private GuiManager guiManager;
    private boolean unloaded;

    public static Client get() {
        return get;
    }

    public void start() {
        EVENT_HANDLER.registerLambdaFactory("", (method, type) -> (Lookup)method.invoke(null, type, MethodHandles.lookup()));
        FontInitializer.register();
    }

    private static void blockAllConnections() {
        AllowedAddressResolver allowedAddressResolver;
        try {
            allowedAddressResolver = AllowedAddressResolver.DEFAULT;
        } catch (Throwable throwable) {
            LoggerFactory.getLogger("zelesta").warn("Server block list warm-up failed", throwable);
            return;
        }

        if (allowedAddressResolver == null) {
            String s = "zelesta";

            try {
                LoggerFactory.getLogger(s).warn("AllowedAddressResolver.DEFAULT is null");
            } catch (Throwable throwable) {
                LoggerFactory.getLogger("zelesta").warn("Server block list warm-up failed", throwable);
            }
        }
    }

    public void onInitializeClient() {
        System.out.print("Starting");
        get = this;
        FreezeWatchdog.start();
        blockAllConnections();
        ConfigImporter.prepare();
        Lang.init();
        this.start();
        this.configManager = new ConfigManager();
        this.configManager.setup();
        this.friendManager = new FriendManager();
        this.friendManager.init();
        this.inventoryPresetManager = new InventoryPresetManager();
        this.inventoryPresetManager.init();
        this.proxyManager = new ProxyManager();
        this.proxyManager.init();
        this.moduleManager = new ModuleManager();
        this.moduleManager.init();
        this.componentManager = new ComponentManager();
        this.componentManager.init();
        CosmeticsManager.init();
        EmotePropRenderer.register();
        PresenceManager.register();
        this.commandManager = new CommandManager();
        this.commandManager.init();
        this.guiManager = new GuiManager();
        this.guiManager.init();
        this.configManager.init();
        this.render2D = new Render2D();
        this.clickGuiScreen = new ClickGuiScreen();
        GuiIcons.loadAsync();
        if (ClickGuiScreen.selectedTheme == null) {
            ClickGuiScreen.selectedTheme = this.guiManager.getCurrentTheme();
            ClickGuiScreen.preSelectedTheme = this.guiManager.getCurrentTheme();
        }

        CustomThemeManager.init();
        ZelestaHud.init();
        ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)client -> this.unload());
        ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
            CarEngineSound.tick(client);
            if (this.configManager != null) {
                this.configManager.tick();
            }
        });
        Runtime.getRuntime().addShutdownHook(new Thread(this::unload));
    }

    public synchronized void unload() {
        if (!this.unloaded) {
            if (this.configManager != null) {
                this.configManager.autoSave();
            }

            CustomThemeManager.save();
            this.unloaded = true;
        }
    }

    public ModuleManager moduleManager() {
        return this.moduleManager;
    }

    public Render2D render2D() {
        return this.render2D;
    }

    public ClickGuiScreen clickGuiScreen() {
        return this.clickGuiScreen;
    }

    public ComponentManager componentManager() {
        return this.componentManager;
    }

    public CommandManager commandManager() {
        return this.commandManager;
    }

    public ConfigManager configManager() {
        return this.configManager;
    }

    public FriendManager friendManager() {
        return this.friendManager;
    }

    public InventoryPresetManager inventoryPresetManager() {
        return this.inventoryPresetManager;
    }

    public ProxyManager proxyManager() {
        return this.proxyManager;
    }

    public GuiManager guiManager() {
        return this.guiManager;
    }

    public boolean unloaded() {
        return this.unloaded;
    }

    public static EventBus eventHandler() {
        return EVENT_HANDLER;
    }
}
