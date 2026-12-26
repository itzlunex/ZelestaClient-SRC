package zelesta.topka.features.module.impl.utils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;

@ModuleInfo(
    name = "Inventory Tweaks",
    desc = "Extra inventory hotkeys",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class InventoryTweaks extends Module {
    private final BindSetting armorSwap = new BindSetting(this, "Armor swap", -1);
    private final BindSetting dropAll = new BindSetting(this, "Drop all", -1);
    private final BooleanSetting excludeHotbar = new BooleanSetting(this, "Exclude hotbar", true);
    private final BindSetting containerDrop = new BindSetting(this, "Container drop", -1);
    private final BindSetting containerTake = new BindSetting(this, "Container take", -1);
    private final BindSetting containerSort = new BindSetting(this, "Container sort", -1);
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private final Deque<int[]> deque3 = new ArrayDeque<>();
    private int syncId = -1;

    public static InventoryTweaks get() {
        return Modules.get(InventoryTweaks.class);
    }

    public static void handleContainerKey(int var0) {
        InventoryTweaks inventoryTweaks = get();
        if (inventoryTweaks != null
            && inventoryTweaks.isEnabled()
            && mc.player != null
            && mc.interactionManager != null
            && !(mc.currentScreen instanceof CreativeInventoryScreen)
            && !(mc.currentScreen instanceof AnvilScreen)) {
            if (inventoryTweaks.containerDrop.getValue() != -1 && var0 == inventoryTweaks.containerDrop.getValue()) {
                inventoryTweaks.storeAll();
            } else if (inventoryTweaks.containerTake.getValue() != -1 && var0 == inventoryTweaks.containerTake.getValue()) {
                inventoryTweaks.takeAll();
            } else if (inventoryTweaks.containerSort.getValue() != -1 && var0 == inventoryTweaks.containerSort.getValue()) {
                inventoryTweaks.sortContainer();
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (!this.deque3.isEmpty()) {
            if (mc.player != null && mc.interactionManager != null && this.isContainerOpen() && mc.player.currentScreenHandler.syncId == this.syncId) {
                int[] aint = this.deque3.poll();
                if (aint != null) {
                    this.swapSlots(mc.player.currentScreenHandler, aint[0], aint[1]);
                }
            } else {
                this.deque3.clear();
                this.syncId = -1;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.deque3.clear();
        this.syncId = -1;
    }

    private void dropInventory() {
        int syncId = mc.player.playerScreenHandler.syncId;
        int j = this.excludeHotbar.getValue() ? 9 : 0;

        for (int k = j; k < 36; k++) {
            ItemStack stack = mc.player.getInventory().getStack(k);
            if (!stack.isEmpty()) {
                mc.interactionManager.clickSlot(syncId, k < 9 ? k + 36 : k, 1, SlotActionType.THROW, mc.player);
            }
        }
    }

    private void unequipArmor() {
        if (!this.isContainerOpen()) {
            int syncId = mc.player.playerScreenHandler.syncId;

            for (int j = 0; j < EQUIPMENT_SLOTS.length; j++) {
                ItemStack equippedStack = mc.player.getEquippedStack(EQUIPMENT_SLOTS[j]);
                if (!equippedStack.isEmpty()) {
                    int firstEmptySlot = this.firstEmptySlot();
                    if (firstEmptySlot == -1) {
                        return;
                    }

                    int l = 5 + j;
                    mc.interactionManager.clickSlot(syncId, l, 0, SlotActionType.PICKUP, mc.player);
                    mc.interactionManager.clickSlot(syncId, firstEmptySlot, 0, SlotActionType.PICKUP, mc.player);
                    if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                        mc.interactionManager.clickSlot(syncId, l, 0, SlotActionType.PICKUP, mc.player);
                    }
                }
            }
        }
    }

    private static int compareNames(String text, String text2) {
        if (text == null && text2 == null) {
            return 0;
        } else if (text == null) {
            return 1;
        } else {
            return text2 == null ? -1 : text.compareToIgnoreCase(text2);
        }
    }

    private List<Integer> containerSlots(ScreenHandler currentScreenHandler) {
        ArrayList list = new ArrayList();
        int i = Math.max(0, currentScreenHandler.slots.size() - 36);

        for (int j = 0; j < i; j++) {
            list.add(j);
        }

        return list;
    }

    private void sortContainer() {
        if (this.isContainerOpen()) {
            ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;
            List<Integer> list = this.containerSlots(currentScreenHandler);
            ArrayList list2 = new ArrayList(list.size());

            for (int i : list) {
                ItemStack stack = currentScreenHandler.getSlot(i).getStack();
                list2.add(stack.isEmpty() ? null : stack.getName().getString());
            }

            this.deque3.clear();
            this.syncId = currentScreenHandler.syncId;

            for (int j = 0; j < list.size(); j++) {
                int k = j;

                for (int l = j + 1; l < list.size(); l++) {
                    if (compareNames((String)list2.get(l), (String)list2.get(k)) < 0) {
                        k = l;
                    }
                }

                if (k != j) {
                    this.deque3.add(new int[]{list.get(j), list.get(k)});
                    String s = (String)list2.get(j);
                    list2.set(j, (String)list2.get(k));
                    list2.set(k, s);
                }
            }
        }
    }

    private void swapSlots(ScreenHandler currentScreenHandler, int var2, int var3) {
        int syncId = currentScreenHandler.syncId;
        mc.interactionManager.clickSlot(syncId, var2, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(syncId, var3, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(syncId, var2, 0, SlotActionType.PICKUP, mc.player);
    }

    private int firstEmptySlot() {
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isEmpty()) {
                return i;
            }
        }

        for (int j = 0; j < 9; j++) {
            if (mc.player.getInventory().getStack(j).isEmpty()) {
                return j + 36;
            }
        }

        return -1;
    }

    private void takeAll() {
        if (this.isContainerOpen()) {
            ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;

            for (int i : this.containerSlots(currentScreenHandler)) {
                if (currentScreenHandler.getSlot(i).hasStack()) {
                    mc.interactionManager.clickSlot(currentScreenHandler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                }
            }
        }
    }

    private void storeAll() {
        if (this.isContainerOpen()) {
            ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;

            for (int i : this.containerSlots(currentScreenHandler)) {
                if (currentScreenHandler.getSlot(i).hasStack()) {
                    mc.interactionManager.clickSlot(currentScreenHandler.syncId, i, 1, SlotActionType.THROW, mc.player);
                }
            }
        }
    }

    private boolean isContainerOpen() {
        return mc.player.currentScreenHandler != mc.player.playerScreenHandler;
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (mc.player != null && mc.interactionManager != null) {
            if (this.armorSwap.getValue() != -1 && keyEvent.getKey() == this.armorSwap.getValue()) {
                this.unequipArmor();
            } else if (this.dropAll.getValue() != -1 && keyEvent.getKey() == this.dropAll.getValue()) {
                this.dropInventory();
            } else if (this.containerDrop.getValue() != -1 && keyEvent.getKey() == this.containerDrop.getValue()) {
                this.storeAll();
            } else if (this.containerTake.getValue() != -1 && keyEvent.getKey() == this.containerTake.getValue()) {
                this.takeAll();
            } else if (this.containerSort.getValue() != -1 && keyEvent.getKey() == this.containerSort.getValue()) {
                this.sortContainer();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.deque3.clear();
        this.syncId = -1;
    }
}
