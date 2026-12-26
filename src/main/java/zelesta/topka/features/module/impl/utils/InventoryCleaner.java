package zelesta.topka.features.module.impl.utils;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.ItemListSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.TickEvent;

@ModuleInfo(
    name = "Inventory Cleaner",
    desc = "Drops junk items slowly",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class InventoryCleaner extends Module {
    public final ItemListSetting junkItems = new ItemListSetting(this, "Junk Items");
    public final NumberSetting delay = new NumberSetting(this, "Delay", 150.0F, 50.0F, 500.0F, 10.0F);
    public final BooleanSetting dropStack = new BooleanSetting(this, "Drop Stack", false);
    public final BooleanSetting includeHotbar = new BooleanSetting(this, "Include Hotbar", true);
    private long longValue;

    public InventoryCleaner() {
        for (String s : new String[]{
            "minecraft:stone", "minecraft:cobblestone", "minecraft:granite", "minecraft:diorite", "minecraft:andesite", "minecraft:dirt"
        }) {
            this.junkItems.addId(s);
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && (mc.currentScreen == null || mc.player.currentScreenHandler == mc.player.playerScreenHandler)) {
            long i = System.currentTimeMillis();
            if (i >= this.longValue) {
                Set set = this.junkItems.resolveItems();
                if (!set.isEmpty()) {
                    for (int j = 0; j < mc.player.playerScreenHandler.slots.size(); j++) {
                        Slot slot = (Slot)mc.player.playerScreenHandler.slots.get(j);
                        if (j >= 9 && j != 45 && (this.includeHotbar.getValue() || j < 36 || j > 44)) {
                            ItemStack itemstack = slot.getStack();
                            if (!itemstack.isEmpty() && set.contains(itemstack.getItem())) {
                                mc.interactionManager
                                    .clickSlot(
                                        mc.player.playerScreenHandler.syncId, j, this.dropStack.getValue() ? 1 : 0, SlotActionType.THROW, mc.player
                                    );
                                this.longValue = i + this.delay.getValue().longValue();
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
}
