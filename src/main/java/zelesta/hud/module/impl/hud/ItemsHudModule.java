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

    public ItemsHudModule(WatermarkModule watermarkModule, String itemKey) {
        super(idFor(itemKey), false, HudAnchor.TOP_LEFT, 8.0F, 38.0F);
        this.watermarkModule = watermarkModule;
        this.itemKey = itemKey;
    }

    @Override
    public int icon() {
        return WatermarkModule.builtInIcon(this.itemKey);
    }

    @Override
    public void render(HudContext context, float innerWidth, float contentHeight) {
        this.watermarkModule.drawChip(context, this.itemKey, innerWidth);
    }

    @Override
    public Measure measure(HudContext context) {
        return new Measure(this.watermarkModule.chipWidth(context, this.itemKey), 22.0F);
    }

    @Override
    public int dockIcon() {
        return this.icon();
    }

    @Override
    public String dockText(HudContext hud) {
        return this.watermarkModule.itemText(hud, this.itemKey);
    }

    public String itemKey() {
        return this.itemKey;
    }

    public static String idFor(String itemKey) {
        return "watermark_" + itemKey;
    }

    @Override
    public boolean drawsBackground() {
        return false;
    }
}
