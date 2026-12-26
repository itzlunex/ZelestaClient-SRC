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
    private static final int INT_VALUE = 30;
    private final HudBooleanSetting lite = this.add(new HudBooleanSetting("lite", false));
    private final HudBooleanSetting suggest = this.add(new HudBooleanSetting("suggest", true)).visibleWhen(() -> !this.lite.isOn());
    private final HudNumberSetting threshold = this.add(new HudNumberSetting("threshold", 40.0, 20.0, 90.0, 5.0, "zelesta.unit.fps"))
        .visibleWhen(() -> !this.lite.isOn() && this.suggest.isOn());
    private final HudBooleanSetting textBatching = this.add(new HudBooleanSetting("text_batching", true)).onChange(this::priv_lt);
    private final HudButtonSetting diagnostics = this.add(new HudButtonSetting("diagnostics", 57513, PerformanceModule::priv_mt));
    private final int[] intValues = new int[30];
    private int intValue;
    private int intValue2;
    private boolean flag;

    public PerformanceModule() {
        super("performance", Category.INTERFACE, true);
    }

    @Override
    public int icon() {
        return 57791;
    }

    public static boolean lite() {
        PerformanceModule performancemodule = HudModules.performance();
        return performancemodule != null && performancemodule.lite.isOn();
    }

    @Override
    public boolean isAlwaysOn() {
        return true;
    }

    @Override
    public void onTick() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        if (!this.lite.isOn()
            && this.suggest.isOn()
            && !this.flag
            && minecraftclient.world != null
            && minecraftclient.currentScreen == null
            && ZelestaHud.uiTest() == null) {
            if (++this.intValue2 % 20 == 0) {
                this.intValues[this.intValue % 30] = minecraftclient.getCurrentFps();
                this.intValue++;
                if (this.intValue >= 30) {
                    int i = 0;

                    for (int j : this.intValues) {
                        i += j;
                    }

                    int k = i / 30;
                    if (k < this.threshold.intValue()) {
                        this.flag = true;
                        ModuleToast.show(
                            ModuleToast.Kind.WARNING,
                            I18n.translate("zelesta.performance.suggest.title", new Object[]{k}),
                            I18n.translate("zelesta.performance.suggest.subtitle", new Object[0])
                        );
                    }
                }
            }
        } else {
            this.intValue = 0;
        }
    }

    private static void priv_mt() {
        MinecraftClient minecraftclient = MinecraftClient.getInstance();
        String s = FabricLoader.getInstance().getModContainer("fabricloader").map(var0x -> var0x.getMetadata().getVersion().getFriendlyString()).orElse("?");
        CharSequence[] acharsequence = new CharSequence[8];
        String s12 = ZelestaHud.fullVersion();
        String s3 = SharedConstants.getGameVersion().name();
        acharsequence[0] = "zelesta " + s12 + " · Minecraft " + s3 + " · Fabric Loader " + s;
        s12 = System.getProperty("os.name");
        String s13 = System.getProperty("os.version");
        String s6 = System.getProperty("java.version");
        acharsequence[1] = "OS: " + s12 + " " + s13 + " · Java " + s6;
        String s8 = RenderSystem.getDevice().getVendor();
        String s7 = RenderSystem.getDevice().getRenderer();
        acharsequence[2] = "GPU: " + s7 + " · " + s8;
        String s9 = RenderSystem.getDevice().getVersion();
        acharsequence[3] = "OpenGL: " + s9;
        String s10 = GLX._getCpuInfo();
        acharsequence[4] = "CPU: " + s10;
        acharsequence[5] = String.format(
            Locale.ROOT,
            "Window: %dx%d · GUI scale %.0f · %d FPS",
            minecraftclient.getWindow().getWidth(),
            minecraftclient.getWindow().getHeight(),
            minecraftclient.getWindow().getScaleFactor(),
            minecraftclient.getCurrentFps()
        );
        boolean flag7 = ModCompat.sodium();
        boolean flag9 = ModCompat.iris();
        String s14;
        if (ModCompat.iris()) {
            boolean flagx = ModCompat.shaderPackActive();
            s14 = " (shaderpack=" + flagx + ")";
        } else {
            s14 = "";
        }

        boolean flag10 = ModCompat.immediatelyFast();
        boolean flag4 = ModCompat.modMenu();
        acharsequence[6] = "Mods: sodium=" + flag7 + " iris=" + flag9 + s14 + " immediatelyfast=" + flag10 + " modmenu=" + flag4;
        boolean flag8 = lite();
        boolean flag6 = EventCollector.isEnabled;
        acharsequence[7] = "zelesta: lite=" + flag8 + " textBatching=" + flag6;
        String s1 = String.join("\n", acharsequence);
        minecraftclient.keyboard.setClipboard(s1);
        ModuleToast.show(
            ModuleToast.Kind.SUCCESS, I18n.translate("zelesta.performance.diagnostics.copied", new Object[0]), RenderSystem.getDevice().getRenderer()
        );
    }

    private void priv_lt() {
        EventCollector.isEnabled = this.textBatching.isOn() && !ModCompat.immediatelyFast();
    }

    @Override
    public void onConfigLoaded() {
        this.priv_lt();
    }
}
