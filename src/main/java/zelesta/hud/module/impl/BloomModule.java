package zelesta.hud.module.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.module.Category;
import zelesta.hud.module.HudModule;
import zelesta.hud.module.setting.HudNumberSetting;

@Environment(EnvType.CLIENT)
public final class BloomModule extends HudModule {
    private final HudNumberSetting strength = this.add(new HudNumberSetting("strength", 100.0, 0.0, 250.0, 5.0, "zelesta.unit.percent"));
    private final HudNumberSetting halo = this.add(new HudNumberSetting("halo", 100.0, 0.0, 250.0, 5.0, "zelesta.unit.percent"));
    private final HudNumberSetting spread = this.add(new HudNumberSetting("spread", 100.0, 50.0, 200.0, 5.0, "zelesta.unit.percent"));
    private final HudNumberSetting saturation = this.add(new HudNumberSetting("saturation", 115.0, 0.0, 200.0, 5.0, "zelesta.unit.percent"));

    public BloomModule() {
        super("bloom", Category.VISUALS, true);
    }

    public float strength() {
        return this.strength.floatValue() / 100.0F;
    }

    public float saturation() {
        return this.saturation.floatValue() / 100.0F;
    }

    @Override
    public int icon() {
        return 57720;
    }

    public float halo() {
        return this.halo.floatValue() / 100.0F;
    }

    public float getSpread() {
        return 1.15F * this.spread.floatValue() / 100.0F;
    }
}
