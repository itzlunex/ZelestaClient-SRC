package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.world.LightType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Full Bright",
    desc = "Full world brightness",
    category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class FullBright extends Module {
    public ModeSetting visionMode = new ModeSetting(this, "Vision mode", "Gamma", "Boost", "Night Vision");
    public NumberSetting gammaLevel = new NumberSetting(this, "Gamma level", 4.0F, 1.0F, 8.0F, 0.5F).setVisible(() -> this.visionMode.is("Gamma"));
    public NumberSetting boostLevel = new NumberSetting(this, "Boost level", 1.0F, 0.0F, 1.0F, 0.05F).setVisible(() -> this.visionMode.is("Boost"));
    public BooleanSetting adaptiveBrightness = new BooleanSetting(this, "Adaptive brightness", false).setVisible(() -> this.visionMode.is("Gamma"));
    private static final int INT_VALUE_119 = 240;
    private static final float FLOAT_VALUE_65 = 1.2F;
    private static final float FLOAT_VALUE_66 = 12.0F;
    private static final float FLOAT_VALUE_67 = 0.3F;
    private float increment = -1.0F;
    private float red = -1.0F;

    public static FullBright get() {
        return Modules.get(FullBright.class);
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null) {
            if (this.visionMode.is("Night Vision")) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 240, 1, false, false, false));
            } else {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }

            boolean flag = this.visionMode.is("Gamma") && this.adaptiveBrightness.getValue();
            if (flag) {
                if (this.increment < 0.0F) {
                    this.increment = this.gammaLevel.getValue();
                }

                BlockPos blockPos = mc.player.getBlockPos();
                int lightLevel = mc.world.getLightLevel(LightType.BLOCK, blockPos);
                int lightLevel2 = mc.world.getLightLevel(LightType.SKY, blockPos);
                int lightLevel3 = Math.max(lightLevel, lightLevel2);
                float f = 1.2F + (float)Math.pow((double)(1.0F - (float)lightLevel3 / 15.0F), 2.0) * 10.8F;
                if (this.red < 0.0F) {
                    this.red = this.increment;
                }

                this.red = this.red + (MathHelper.clamp(f, 1.2F, 12.0F) - this.red) * 0.3F;
                this.gammaLevel.set(this.red);
            } else {
                this.restoreGamma();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }

        this.restoreGamma();
    }

    private void restoreGamma() {
        if (!(this.increment < 0.0F)) {
            this.gammaLevel.set(this.increment);
            this.increment = -1.0F;
            this.red = -1.0F;
        }
    }
}
