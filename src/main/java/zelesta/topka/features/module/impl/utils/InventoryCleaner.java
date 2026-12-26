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
    private long longValue42;

    public InventoryCleaner() {
        for (String id : new String[]{
            "minecraft:stone", "minecraft:cobblestone", "minecraft:granite", "minecraft:diorite", "minecraft:andesite", "minecraft:dirt"
        }) {
            this.junkItems.addId(id);
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && (mc.currentScreen == null || mc.player.currentScreenHandler == mc.player.playerScreenHandler)) {
            long now = System.currentTimeMillis();
            if (now >= this.longValue42) {
                Set items = this.junkItems.resolveItems();
                if (!items.isEmpty()) {
                    for (int j = 0; j < mc.player.playerScreenHandler.slots.size(); j++) {
                        Slot slot = (Slot)mc.player.playerScreenHandler.slots.get(j);
                        if (j >= 9 && j != 45 && (this.includeHotbar.getValue() || j < 36 || j > 44)) {
                            ItemStack stack = slot.getStack();
                            if (!stack.isEmpty() && items.contains(stack.getItem())) {
                                mc.interactionManager
                                    .clickSlot(
                                        mc.player.playerScreenHandler.syncId, j, this.dropStack.getValue() ? 1 : 0, SlotActionType.THROW, mc.player
                                    );
                                this.longValue42 = now + this.delay.getValue().longValue();
                                return;
                            }
                        }
                    }
                }
            }
        }
    }
}
