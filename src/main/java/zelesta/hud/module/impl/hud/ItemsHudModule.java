package zelesta.hud.module.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import zelesta.hud.hud.Dockable;
import zelesta.hud.hud.HudAnchor;
import zelesta.hud.hud.HudContext;
import zelesta.hud.hud.HudElement;
import zelesta.hud.hud.Measure;

@Environment(EnvType.CLIENT)
public final class ItemsHudModule extends HudElement implements Dockable {
    private final WatermarkModule watermarkModule;
    private final String itemKey;

    public ItemsHudModule(WatermarkModule var1, String var2) {
        super(idFor(var2), false, HudAnchor.TOP_LEFT, 8.0F, 38.0F);
        this.watermarkModule = var1;
        this.itemKey = var2;
    }

    @Override
    public int icon() {
        return WatermarkModule.builtInIcon(this.itemKey);
    }

    @Override
    public void render(HudContext var1, float var2, float var3) {
        this.watermarkModule.drawChip(var1, this.itemKey, var2);
    }

    @Override
    public Measure measure(HudContext var1) {
        return new Measure(this.watermarkModule.chipWidth(var1, this.itemKey), 22.0F);
    }

    @Override
    public int dockIcon() {
        return this.icon();
    }

    @Override
    public String dockText(HudContext var1) {
        return this.watermarkModule.itemText(var1, this.itemKey);
    }

    public String itemKey() {
        return this.itemKey;
    }

    public static String idFor(String var0) {
        return "watermark_" + var0;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }
}
