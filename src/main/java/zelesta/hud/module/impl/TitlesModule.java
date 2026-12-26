package zelesta.hud.module.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudNumberSetting;

@Environment(EnvType.CLIENT)
public final class TitlesModule extends HudModule {
    private final HudNumberSetting pop = this.add(new HudNumberSetting("pop", 25.0, 0.0, 60.0, 5.0, "zelesta.unit.percent"));

    public TitlesModule() {
        super("titles", Category.HUD, false);
    }

    public float scaleFactor(float var1, int titleFadeInTicks, int titleStayTicks, int titleFadeOutTicks) {
        float f = this.pop.floatValue() / 100.0F;
        float f1 = (float)(titleFadeInTicks + titleStayTicks + titleFadeOutTicks) - var1;
        if (titleFadeInTicks > 0 && f1 < (float)titleFadeInTicks) {
            float clamped = Math.clamp(f1 / (float)titleFadeInTicks, 0.0F, 1.0F);
            float f3 = 1.0F - (float)Math.pow((double)(1.0F - clamped), 3.0);
            return 1.0F + f * (1.0F - f3);
        } else if (titleFadeOutTicks > 0 && var1 < (float)titleFadeOutTicks) {
            float clamped = Math.clamp(var1 / (float)titleFadeOutTicks, 0.0F, 1.0F);
            return 1.0F - f * 0.35F * (1.0F - clamped);
        } else {
            return 1.0F;
        }
    }

    @Override
    public int icon() {
        return 57752;
    }
}
