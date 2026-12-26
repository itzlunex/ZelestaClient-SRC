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

    public float scaleFactor(float var1, int var2, int var3, int var4) {
        float f = this.pop.floatValue() / 100.0F;
        float f1 = (float)(var2 + var3 + var4) - var1;
        if (var2 > 0 && f1 < (float)var2) {
            float f4 = Math.clamp(f1 / (float)var2, 0.0F, 1.0F);
            float f3 = 1.0F - (float)Math.pow((double)(1.0F - f4), 3.0);
            return 1.0F + f * (1.0F - f3);
        } else if (var4 > 0 && var1 < (float)var4) {
            float f2 = Math.clamp(var1 / (float)var4, 0.0F, 1.0F);
            return 1.0F - f * 0.35F * (1.0F - f2);
        } else {
            return 1.0F;
        }
    }

    @Override
    public int icon() {
        return 57752;
    }
}
