package zelesta.hud.module.impl;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import zelesta.hud.ZelestaHud;
import zelesta.hud.gui.ModuleToast;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.HudModules;
import zelesta.hud.module.setting.HudBooleanSetting;
import zelesta.hud.module.setting.HudButtonSetting;
import zelesta.hud.module.setting.HudNumberSetting;
import zelesta.topka.other.compat.ModCompat;
import zelesta.topka.other.manager.EventCollector;

@Environment(EnvType.CLIENT)
public final class PerformanceModule extends HudModule {
    private static final int INT_VALUE_15 = 30;
    private final HudBooleanSetting lite = this.add(new HudBooleanSetting("lite", false));
    private final HudBooleanSetting suggest = this.add(new HudBooleanSetting("suggest", true)).visibleWhen(() -> !this.lite.isOn());
    private final HudNumberSetting threshold = this.add(new HudNumberSetting("threshold", 40.0, 20.0, 90.0, 5.0, "zelesta.unit.fps"))
        .visibleWhen(() -> !this.lite.isOn() && this.suggest.isOn());
    private final HudBooleanSetting textBatching = this.add(new HudBooleanSetting("text_batching", true)).onChange(this::updateTextBatching);
    private final HudButtonSetting diagnostics = this.add(new HudButtonSetting("diagnostics", 57513, PerformanceModule::logDiagnostics));
    private final int[] intValues = new int[30];
    private int intValue7;
    private int intValue8;
    private boolean flag8;

    public PerformanceModule() {
        super("performance", Category.INTERFACE, true);
    }

    @Override
    public int icon() {
        return 57791;
    }

    public static boolean lite() {
        PerformanceModule performance = HudModules.performance();
        return performance != null && performance.lite.isOn();
    }

    @Override
    public boolean isAlwaysOn() {
        return true;
    }

    @Override
    public void onTick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!this.lite.isOn()
            && this.suggest.isOn()
            && !this.flag8
            && client.world != null
            && client.currentScreen == null
            && ZelestaHud.uiTest() == null) {
            if (++this.intValue8 % 20 == 0) {
                this.intValues[this.intValue7 % 30] = client.getCurrentFps();
                this.intValue7++;
                if (this.intValue7 >= 30) {
                    int i = 0;

                    for (int j : this.intValues) {
                        i += j;
                    }

                    int k = i / 30;
                    if (k < this.threshold.intValue()) {
                        this.flag8 = true;
                        ModuleToast.show(
                            ModuleToast.Kind.WARNING,
                            I18n.translate("zelesta.performance.suggest.title", new Object[]{k}),
                            I18n.translate("zelesta.performance.suggest.subtitle", new Object[0])
                        );
                    }
                }
            }
        } else {
            this.intValue7 = 0;
        }
    }

    private static void logDiagnostics() {
        MinecraftClient client = MinecraftClient.getInstance();
        String s = FabricLoader.getInstance().getModContainer("fabricloader").map(modContainer -> modContainer.getMetadata().getVersion().getFriendlyString()).orElse("?");
        CharSequence[] charSequences = new CharSequence[8];
        String fullVersion = ZelestaHud.fullVersion();
        String s3 = SharedConstants.getGameVersion().name();
        charSequences[0] = "zelesta " + fullVersion + " · Minecraft " + s3 + " · Fabric Loader " + s;
        fullVersion = System.getProperty("os.name");
        String property = System.getProperty("os.version");
        String property2 = System.getProperty("java.version");
        charSequences[1] = "OS: " + fullVersion + " " + property + " · Java " + property2;
        String vendor = RenderSystem.getDevice().getVendor();
        String renderer = RenderSystem.getDevice().getRenderer();
        charSequences[2] = "GPU: " + renderer + " · " + vendor;
        String version = RenderSystem.getDevice().getVersion();
        charSequences[3] = "OpenGL: " + version;
        String s10 = GLX._getCpuInfo();
        charSequences[4] = "CPU: " + s10;
        charSequences[5] = String.format(
            Locale.ROOT,
            "Window: %dx%d · GUI scale %.0f · %d FPS",
            client.getWindow().getWidth(),
            client.getWindow().getHeight(),
            client.getWindow().getScaleFactor(),
            client.getCurrentFps()
        );
        boolean sodium = ModCompat.sodium();
        boolean iris = ModCompat.iris();
        String s14;
        if (ModCompat.iris()) {
            boolean shaderPackActive = ModCompat.shaderPackActive();
            s14 = " (shaderpack=" + shaderPackActive + ")";
        } else {
            s14 = "";
        }

        boolean immediatelyFast = ModCompat.immediatelyFast();
        boolean modMenu = ModCompat.modMenu();
        charSequences[6] = "Mods: sodium=" + sodium + " iris=" + iris + s14 + " immediatelyfast=" + immediatelyFast + " modmenu=" + modMenu;
        boolean lite = lite();
        boolean isEnabled = EventCollector.isEnabled;
        charSequences[7] = "zelesta: lite=" + lite + " textBatching=" + isEnabled;
        String s1 = String.join("\n", charSequences);
        client.keyboard.setClipboard(s1);
        ModuleToast.show(
            ModuleToast.Kind.SUCCESS, I18n.translate("zelesta.performance.diagnostics.copied", new Object[0]), RenderSystem.getDevice().getRenderer()
        );
    }

    private void updateTextBatching() {
        EventCollector.isEnabled = this.textBatching.isOn() && !ModCompat.immediatelyFast();
    }

    @Override
    public void onConfigLoaded() {
        this.updateTextBatching();
    }
}
