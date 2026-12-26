package zelesta.topka.features.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.util.math.MathHelper;
import zelesta.engine.Client;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ColorSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.OverlayDisplayEvent;
import zelesta.topka.other.utils.render.font.FontRegistry;

@ModuleInfo(
    name = "Trident HUD",
    category = Category.RENDER,
    desc = "Trident charge HUD"
)
@Environment(EnvType.CLIENT)
public class TridentHUD extends Module {
    private final ColorSetting readyColor = new ColorSetting(this, "Ready color", -12779716);
    private final ColorSetting chargingColor = new ColorSetting(this, "Charging color", -196);
    private final NumberSetting offsetY = new NumberSetting(this, "Offset Y", 20.0F, -300.0F, 300.0F, 1.0F);
    private final NumberSetting fontSize = new NumberSetting(this, "Font size", 10.0F, 5.0F, 20.0F, 0.5F);
    private static final int INT_VALUE_188 = 15;

    public static TridentHUD get() {
        return Modules.get(TridentHUD.class);
    }

    @Subscribe
    public void onDisplay(OverlayDisplayEvent overlayDisplayEvent) {
        if (mc.player != null && mc.world != null) {
            ItemStack mainHandStack = mc.player.getMainHandStack();
            if (mainHandStack.getItem() instanceof TridentItem && mc.player.isUsingItem()) {
                float clamped = MathHelper.clamp((float)mc.player.getItemUseTime() / 15.0F, 0.0F, 1.0F);
                float f1 = clamped * 100.0F;
                boolean flag = f1 >= 100.0F;
                String text = String.format("Trident [%.0f%%]", f1);
                int color = flag ? this.readyColor.getValue() : this.chargingColor.getValue();
                float fontSize = this.fontSize.getValue();
                float width = FontRegistry.sf_bold.getWidth(text, fontSize);
                float x = (float)mc.getWindow().getScaledWidth() / 2.0F - width / 2.0F;
                float y = (float)mc.getWindow().getScaledHeight() / 2.0F - this.offsetY.getValue();
                Client.get().render2D().flushAll();
                FontRegistry.sf_bold.draw(text, x, y, fontSize, color);
            }
        }
    }
}
