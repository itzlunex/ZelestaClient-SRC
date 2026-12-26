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
    private static final int INT_VALUE = 240;
    private static final float FLOAT_VALUE = 1.2F;
    private static final float FLOAT_VALUE_2 = 12.0F;
    private static final float FLOAT_VALUE_3 = 0.3F;
    private float floatValue = -1.0F;
    private float floatValue2 = -1.0F;

    public static FullBright get() {
        return Modules.get(FullBright.class);
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null) {
            if (this.visionMode.is("Night Vision")) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 240, 1, false, false, false));
            } else {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }

            boolean flag = this.visionMode.is("Gamma") && this.adaptiveBrightness.getValue();
            if (flag) {
                if (this.floatValue < 0.0F) {
                    this.floatValue = this.gammaLevel.getValue();
                }

                BlockPos blockpos = mc.player.getBlockPos();
                int i = mc.world.getLightLevel(LightType.BLOCK, blockpos);
                int j = mc.world.getLightLevel(LightType.SKY, blockpos);
                int k = Math.max(i, j);
                float f = 1.2F + (float)Math.pow((double)(1.0F - (float)k / 15.0F), 2.0) * 10.8F;
                if (this.floatValue2 < 0.0F) {
                    this.floatValue2 = this.floatValue;
                }

                this.floatValue2 = this.floatValue2 + (MathHelper.clamp(f, 1.2F, 12.0F) - this.floatValue2) * 0.3F;
                this.gammaLevel.set(this.floatValue2);
            } else {
                this.priv_nih();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }

        this.priv_nih();
    }

    private void priv_nih() {
        if (!(this.floatValue < 0.0F)) {
            this.gammaLevel.set(this.floatValue);
            this.floatValue = -1.0F;
            this.floatValue2 = -1.0F;
        }
    }
}
