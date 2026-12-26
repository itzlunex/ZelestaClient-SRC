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
    private static final int INT_VALUE = 260;
    private static final long LONG_VALUE = 60000L;
    private static final double DOUBLE_VALUE = 0.78;
    private final TimerUtil timerUtil = new TimerUtil();
    private boolean flag;
    private CloudRenderMode cloudRenderMode;
    private Boolean booleanValue;
    private Boolean booleanValue2;
    private Boolean booleanValue3;
    private Integer integer;
    private Integer integer2;
    private ParticlesMode particlesMode;
    private Boolean booleanValue4;
    private Boolean booleanValue5;
    private Integer integer3;
    private Double doubleValue;
    private Boolean booleanValue6;
    private Integer integer4;
    private InactivityFpsLimit inactivityFpsLimit;
    private Integer integer5;

    public static FpsOptimizer get() {
        return Client.get() != null && Client.get().moduleManager() != null ? Modules.get(FpsOptimizer.class) : null;
    }

    public static boolean shouldHideParticles() {
        FpsOptimizer fpsoptimizer = get();
        return fpsoptimizer != null && fpsoptimizer.isEnabled() && fpsoptimizer.noParticles.getValue();
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.options != null) {
            if (!this.flag) {
                this.priv_tmv();
            }

            this.priv_cmv();
            if (this.freeMemory.getValue() && this.timerUtil.isReached(60000L)) {
                Runtime runtime = Runtime.getRuntime();
                long i = runtime.totalMemory() - runtime.freeMemory();
                if (runtime.maxMemory() > 0L && (double)i / (double)runtime.maxMemory() >= 0.78) {
                    System.gc();
                }

                this.timerUtil.reset();
            }
        }
    }

    private void priv_tmv() {
        this.cloudRenderMode = (CloudRenderMode)mc.options.getCloudRenderMode().getValue();
        this.booleanValue = (Boolean)mc.options.getCutoutLeaves().getValue();
        this.booleanValue2 = (Boolean)mc.options.getImprovedTransparency().getValue();
        this.booleanValue3 = (Boolean)mc.options.getVignette().getValue();
        this.integer = (Integer)mc.options.getMenuBackgroundBlurriness().getValue();
        this.integer2 = (Integer)mc.options.getWeatherRadius().getValue();
        this.particlesMode = (ParticlesMode)mc.options.getParticles().getValue();
        this.booleanValue4 = (Boolean)mc.options.getAo().getValue();
        this.booleanValue5 = (Boolean)mc.options.getEntityShadows().getValue();
        this.integer3 = (Integer)mc.options.getBiomeBlendRadius().getValue();
        this.doubleValue = (Double)mc.options.getEntityDistanceScaling().getValue();
        this.booleanValue6 = (Boolean)mc.options.getEnableVsync().getValue();
        this.integer4 = (Integer)mc.options.getMaxFps().getValue();
        this.inactivityFpsLimit = (InactivityFpsLimit)mc.options.getInactivityFpsLimit().getValue();
        this.integer5 = (Integer)mc.options.getViewDistance().getValue();
        this.flag = true;
    }

    private void priv_cmv() {
        if (mc.options != null) {
            boolean flagx = false;
            if (this.lowGraphics.getValue()) {
                priv_hmv(mc.options.getCloudRenderMode(), CloudRenderMode.OFF);
                flagx |= priv_hmv(mc.options.getCutoutLeaves(), false);
                priv_hmv(mc.options.getImprovedTransparency(), false);
                priv_hmv(mc.options.getVignette(), false);
                priv_hmv(mc.options.getMenuBackgroundBlurriness(), 0);
                priv_hmv(mc.options.getWeatherRadius(), 2);
                priv_hmv(mc.options.getParticles(), ParticlesMode.MINIMAL);
            }

            if (this.noSmoothLighting.getValue()) {
                flagx |= priv_hmv(mc.options.getAo(), false);
            }

            if (this.disableShadows.getValue()) {
                priv_hmv(mc.options.getEntityShadows(), false);
            }

            if (this.disableBiomeBlend.getValue()) {
                flagx |= priv_hmv(mc.options.getBiomeBlendRadius(), 0);
            }

            if (this.lowerEntityRange.getValue()) {
                priv_hmv(mc.options.getEntityDistanceScaling(), 0.5);
            }

            if (this.maxFps.getValue()) {
                priv_hmv(mc.options.getEnableVsync(), false);
                priv_hmv(mc.options.getMaxFps(), 260);
                priv_hmv(mc.options.getInactivityFpsLimit(), InactivityFpsLimit.MINIMIZED);
            }

            if (this.capViewDistance.getValue()) {
                int i = Math.round(this.viewDistanceCap.getValue());
                if (this.integer5 != null) {
                    int j = Math.min(this.integer5, i);
                    priv_hmv(mc.options.getViewDistance(), j);
                } else {
                    priv_hmv(mc.options.getViewDistance(), i);
                }
            }

            if (flagx && mc.worldRenderer != null) {
                mc.worldRenderer.reload();
            }
        }
    }

    private void priv_jmv() {
        boolean flagx = false;
        flagx |= priv_kmv(mc.options.getCloudRenderMode(), this.cloudRenderMode);
        flagx |= priv_kmv(mc.options.getCutoutLeaves(), this.booleanValue);
        priv_kmv(mc.options.getImprovedTransparency(), this.booleanValue2);
        priv_kmv(mc.options.getVignette(), this.booleanValue3);
        priv_kmv(mc.options.getMenuBackgroundBlurriness(), this.integer);
        priv_kmv(mc.options.getWeatherRadius(), this.integer2);
        priv_kmv(mc.options.getParticles(), this.particlesMode);
        flagx |= priv_kmv(mc.options.getAo(), this.booleanValue4);
        priv_kmv(mc.options.getEntityShadows(), this.booleanValue5);
        flagx |= priv_kmv(mc.options.getBiomeBlendRadius(), this.integer3);
        priv_kmv(mc.options.getEntityDistanceScaling(), this.doubleValue);
        priv_kmv(mc.options.getEnableVsync(), this.booleanValue6);
        priv_kmv(mc.options.getMaxFps(), this.integer4);
        priv_kmv(mc.options.getInactivityFpsLimit(), this.inactivityFpsLimit);
        priv_kmv(mc.options.getViewDistance(), this.integer5);
        if (flagx && mc.worldRenderer != null) {
            mc.worldRenderer.reload();
        }
    }

    private static <T> boolean priv_kmv(SimpleOption<T> var0, T var1) {
        if (var0 != null && var1 != null && !Objects.equals(var0.getValue(), var1)) {
            var0.setValue(var1);
            return true;
        } else {
            return false;
        }
    }

    private static <T> boolean priv_hmv(SimpleOption<T> var0, T var1) {
        if (var0 != null && !Objects.equals(var0.getValue(), var1)) {
            var0.setValue(var1);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (this.autoRestore.getValue() && this.flag && mc.options != null) {
            this.priv_jmv();
        }

        this.flag = false;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        if (mc.options != null && !this.flag) {
            this.priv_tmv();
        }

        this.priv_cmv();
        this.timerUtil.reset();
    }
}
