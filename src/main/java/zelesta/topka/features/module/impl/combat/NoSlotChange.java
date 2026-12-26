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

    private boolean isProtectedItem(ItemStack cursorStack) {
        if (this.dropProtection.getValue("Elytra") && cursorStack.isOf(Items.ELYTRA)) {
            return true;
        } else if (this.dropProtection.getValue("Chestplate") && this.isArmor(cursorStack)) {
            return true;
        } else {
            return this.dropProtection.getValue("Orb") && cursorStack.getItem() instanceof PlayerHeadItem
                ? true
                : this.dropProtection.getValue("Shards") && cursorStack.contains(DataComponentTypes.CUSTOM_MODEL_DATA);
        }
    }

    private boolean hasItem(Item item) {
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            if (mc.player.getInventory().getStack(i).getItem() == item) {
                return true;
            }
        }

        return false;
    }

    private boolean isArmor(ItemStack cursorStack) {
        EquippableComponent equippableComponent = (EquippableComponent)cursorStack.get(DataComponentTypes.EQUIPPABLE);
        return equippableComponent != null && equippableComponent.slot() == EquipmentSlot.CHEST;
    }

    private int findEmptySlot() {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) {
                return i < 9 ? i + 36 : i;
            }
        }

        return -1;
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && (mc.currentScreen == null || mc.currentScreen instanceof InventoryScreen)) {
            ItemStack cursorStack = mc.player.currentScreenHandler.getCursorStack();
            if (!cursorStack.isEmpty() && this.isProtectedItem(cursorStack) && !this.hasItem(cursorStack.getItem())) {
                int emptySlot = this.findEmptySlot();
                if (emptySlot != -1) {
                    mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, emptySlot, 0, SlotActionType.PICKUP, mc.player);
                }
            }
        }
    }

    @Subscribe
    public void onEvent(PacketEvent packetEvent) {
        if (packetEvent.getPacket() instanceof UpdateSelectedSlotS2CPacket) {
            packetEvent.setCancelled(true);
        }
    }
}
