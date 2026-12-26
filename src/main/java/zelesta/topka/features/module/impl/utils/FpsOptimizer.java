package zelesta.topka.features.module.impl.utils;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.option.InactivityFpsLimit;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.other.TimerUtil;

@ModuleInfo(
    name = "Fps Optimizer",
    desc = "Lowers graphics to boost FPS",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class FpsOptimizer extends Module {
    public final BooleanSetting lowGraphics = new BooleanSetting(this, "Low graphics", true);
    public final BooleanSetting noSmoothLighting = new BooleanSetting(this, "No smooth lighting", true);
    public final BooleanSetting disableShadows = new BooleanSetting(this, "Disable shadows", true);
    public final BooleanSetting disableBiomeBlend = new BooleanSetting(this, "Disable biome blend", true);
    public final BooleanSetting lowerEntityRange = new BooleanSetting(this, "Lower entity range", true);
    public final BooleanSetting noParticles = new BooleanSetting(this, "Hide particles", false);
    public final BooleanSetting maxFps = new BooleanSetting(this, "Max FPS", true);
    public final BooleanSetting capViewDistance = new BooleanSetting(this, "Cap view distance", false);
    public final NumberSetting viewDistanceCap = new NumberSetting(this, "View distance", 8.0F, 2.0F, 16.0F, 1.0F).setVisible(this.capViewDistance::getValue);
    public final BooleanSetting freeMemory = new BooleanSetting(this, "Free memory", false);
    public final BooleanSetting autoRestore = new BooleanSetting(this, "Auto restore", true);
    private static final int INT_VALUE_211 = 260;
    private static final long LONG_VALUE_71 = 60000L;
    private static final double DOUBLE_VALUE_155 = 0.78;
    private final TimerUtil timerUtil15 = new TimerUtil();
    private boolean flag154;
    private CloudRenderMode cloudRenderMode;
    private Boolean cutoutLeaves;
    private Boolean improvedTransparency;
    private Boolean vignette;
    private Integer menuBackgroundBlurriness;
    private Integer weatherRadius;
    private ParticlesMode particles;
    private Boolean ao;
    private Boolean entityShadows;
    private Integer biomeBlendRadius;
    private Double entityDistanceScaling;
    private Boolean enableVsync;
    private Integer maxFps2;
    private InactivityFpsLimit inactivityFpsLimit;
    private Integer viewDistance;

    public static FpsOptimizer get() {
        return Client.get() != null && Client.get().moduleManager() != null ? Modules.get(FpsOptimizer.class) : null;
    }

    public static boolean shouldHideParticles() {
        FpsOptimizer fpsOptimizer = get();
        return fpsOptimizer != null && fpsOptimizer.isEnabled() && fpsOptimizer.noParticles.getValue();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.options != null) {
            if (!this.flag154) {
                this.saveOptions();
            }

            this.applyOptions();
            if (this.freeMemory.getValue() && this.timerUtil15.isReached(60000L)) {
                Runtime runtime = Runtime.getRuntime();
                long i = runtime.totalMemory() - runtime.freeMemory();
                if (runtime.maxMemory() > 0L && (double)i / (double)runtime.maxMemory() >= 0.78) {
                    System.gc();
                }

                this.timerUtil15.reset();
            }
        }
    }

    private void saveOptions() {
        this.cloudRenderMode = (CloudRenderMode)mc.options.getCloudRenderMode().getValue();
        this.cutoutLeaves = (Boolean)mc.options.getCutoutLeaves().getValue();
        this.improvedTransparency = (Boolean)mc.options.getImprovedTransparency().getValue();
        this.vignette = (Boolean)mc.options.getVignette().getValue();
        this.menuBackgroundBlurriness = (Integer)mc.options.getMenuBackgroundBlurriness().getValue();
        this.weatherRadius = (Integer)mc.options.getWeatherRadius().getValue();
        this.particles = (ParticlesMode)mc.options.getParticles().getValue();
        this.ao = (Boolean)mc.options.getAo().getValue();
        this.entityShadows = (Boolean)mc.options.getEntityShadows().getValue();
        this.biomeBlendRadius = (Integer)mc.options.getBiomeBlendRadius().getValue();
        this.entityDistanceScaling = (Double)mc.options.getEntityDistanceScaling().getValue();
        this.enableVsync = (Boolean)mc.options.getEnableVsync().getValue();
        this.maxFps2 = (Integer)mc.options.getMaxFps().getValue();
        this.inactivityFpsLimit = (InactivityFpsLimit)mc.options.getInactivityFpsLimit().getValue();
        this.viewDistance = (Integer)mc.options.getViewDistance().getValue();
        this.flag154 = true;
    }

    private void applyOptions() {
        if (mc.options != null) {
            boolean flagx = false;
            if (this.lowGraphics.getValue()) {
                restoreOption(mc.options.getCloudRenderMode(), CloudRenderMode.OFF);
                flagx |= restoreOption(mc.options.getCutoutLeaves(), false);
                restoreOption(mc.options.getImprovedTransparency(), false);
                restoreOption(mc.options.getVignette(), false);
                restoreOption(mc.options.getMenuBackgroundBlurriness(), 0);
                restoreOption(mc.options.getWeatherRadius(), 2);
                restoreOption(mc.options.getParticles(), ParticlesMode.MINIMAL);
            }

            if (this.noSmoothLighting.getValue()) {
                flagx |= restoreOption(mc.options.getAo(), false);
            }

            if (this.disableShadows.getValue()) {
                restoreOption(mc.options.getEntityShadows(), false);
            }

            if (this.disableBiomeBlend.getValue()) {
                flagx |= restoreOption(mc.options.getBiomeBlendRadius(), 0);
            }

            if (this.lowerEntityRange.getValue()) {
                restoreOption(mc.options.getEntityDistanceScaling(), 0.5);
            }

            if (this.maxFps.getValue()) {
                restoreOption(mc.options.getEnableVsync(), false);
                restoreOption(mc.options.getMaxFps(), 260);
                restoreOption(mc.options.getInactivityFpsLimit(), InactivityFpsLimit.MINIMIZED);
            }

            if (this.capViewDistance.getValue()) {
                int viewDistanceCap = Math.round(this.viewDistanceCap.getValue());
                if (this.viewDistance != null) {
                    int j = Math.min(this.viewDistance, viewDistanceCap);
                    restoreOption(mc.options.getViewDistance(), j);
                } else {
                    restoreOption(mc.options.getViewDistance(), viewDistanceCap);
                }
            }

            if (flagx && mc.worldRenderer != null) {
                mc.worldRenderer.reload();
            }
        }
    }

    private void restoreOptions() {
        boolean flagx = false;
        flagx |= setOption(mc.options.getCloudRenderMode(), this.cloudRenderMode);
        flagx |= setOption(mc.options.getCutoutLeaves(), this.cutoutLeaves);
        setOption(mc.options.getImprovedTransparency(), this.improvedTransparency);
        setOption(mc.options.getVignette(), this.vignette);
        setOption(mc.options.getMenuBackgroundBlurriness(), this.menuBackgroundBlurriness);
        setOption(mc.options.getWeatherRadius(), this.weatherRadius);
        setOption(mc.options.getParticles(), this.particles);
        flagx |= setOption(mc.options.getAo(), this.ao);
        setOption(mc.options.getEntityShadows(), this.entityShadows);
        flagx |= setOption(mc.options.getBiomeBlendRadius(), this.biomeBlendRadius);
        setOption(mc.options.getEntityDistanceScaling(), this.entityDistanceScaling);
        setOption(mc.options.getEnableVsync(), this.enableVsync);
        setOption(mc.options.getMaxFps(), this.maxFps2);
        setOption(mc.options.getInactivityFpsLimit(), this.inactivityFpsLimit);
        setOption(mc.options.getViewDistance(), this.viewDistance);
        if (flagx && mc.worldRenderer != null) {
            mc.worldRenderer.reload();
        }
    }

    private static <T> boolean setOption(SimpleOption<T> simpleOption, T var1) {
        if (simpleOption != null && var1 != null && !Objects.equals(simpleOption.getValue(), var1)) {
            simpleOption.setValue(var1);
            return true;
        } else {
            return false;
        }
    }

    private static <T> boolean restoreOption(SimpleOption<T> simpleOption, T var1) {
        if (simpleOption != null && !Objects.equals(simpleOption.getValue(), var1)) {
            simpleOption.setValue(var1);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.autoRestore.getValue() && this.flag154 && mc.options != null) {
            this.restoreOptions();
        }

        this.flag154 = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.options != null && !this.flag154) {
            this.saveOptions();
        }

        this.applyOptions();
        this.timerUtil15.reset();
    }
}
