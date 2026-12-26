package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PlayerHeadItem;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.component.DataComponentTypes;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.MultiModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.PacketEvent;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "No Slot Change",
    desc = "Prevents server hotbar swaps",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class NoSlotChange extends Module {
    private final MultiModeSetting dropProtection = new MultiModeSetting(
        this,
        "Drop protection",
        BooleanSetting.of("Elytra", false),
        BooleanSetting.of("Chestplate", false),
        BooleanSetting.of("Orb", false),
        BooleanSetting.of("Shards", false)
    );

    private boolean priv_cdt(ItemStack var1) {
        if (this.dropProtection.getValue("Elytra") && var1.isOf(Items.ELYTRA)) {
            return true;
        } else if (this.dropProtection.getValue("Chestplate") && this.priv_jdt(var1)) {
            return true;
        } else {
            return this.dropProtection.getValue("Orb") && var1.getItem() instanceof PlayerHeadItem
                ? true
                : this.dropProtection.getValue("Shards") && var1.contains(DataComponentTypes.CUSTOM_MODEL_DATA);
        }
    }

    private boolean priv_hdt(Item var1) {
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            if (mc.player.getInventory().getStack(i).getItem() == var1) {
                return true;
            }
        }

        return false;
    }

    private boolean priv_jdt(ItemStack var1) {
        EquippableComponent equippablecomponent = (EquippableComponent)var1.get(DataComponentTypes.EQUIPPABLE);
        return equippablecomponent != null && equippablecomponent.slot() == EquipmentSlot.CHEST;
    }

    private int priv_kdt() {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) {
                return i < 9 ? i + 36 : i;
            }
        }

        return -1;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && (mc.currentScreen == null || mc.currentScreen instanceof InventoryScreen)) {
            ItemStack itemstack = mc.player.currentScreenHandler.getCursorStack();
            if (!itemstack.isEmpty() && this.priv_cdt(itemstack) && !this.priv_hdt(itemstack.getItem())) {
                int i = this.priv_kdt();
                if (i != -1) {
                    mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                }
            }
        }
    }

    @Subscribe
    public void onEvent(PacketEvent var1) {
        if (var1.getPacket() instanceof UpdateSelectedSlotS2CPacket) {
            var1.setCancelled(true);
        }
    }
}
