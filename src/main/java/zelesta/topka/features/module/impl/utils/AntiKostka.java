package zelesta.topka.features.module.impl.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import zelesta.mixins.HandledScreenAccessor;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.manager.event_impl.TickEvent;
import zelesta.topka.other.manager.event_impl.WorldLoadEvent;
import zelesta.topka.other.utils.other.ChatUtil;

@ModuleInfo(
    name = "Anti Kostka",
    desc = "Restores inventory layout",
    category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AntiKostka extends Module {
    private final BindSetting saveBind = new BindSetting(this, "Save bind", 73);
    private final BindSetting restoreBind = new BindSetting(this, "Restore bind", 79);
    private final ModeSetting auto = new ModeSetting(this, "Auto", "Off", "On Open", "Continuous");
    private static final int INT_VALUE_201 = 40;
    private static final int INT_VALUE_202 = 100;
    private static final int INT_VALUE_203 = 20;
    private static final int INT_VALUE_204 = 40;
    private static final int INT_VALUE_205 = 40;
    private final Map<Integer, ItemStack> map41 = new HashMap<>();
    private boolean flag148;
    private int intValue124;
    private int intValue125;
    private int intValue126;
    private boolean flag149;

    public static AntiKostka get() {
        return Modules.get(AntiKostka.class);
    }

    public static void handleContainerKey(int var0) {
        AntiKostka antiKostka = get();
        if (antiKostka != null && antiKostka.isEnabled() && mc.player != null && mc.world != null && var0 != -1) {
            if (var0 == antiKostka.saveBind.get()) {
                antiKostka.saveFocusedSlot();
            } else if (var0 == antiKostka.restoreBind.get()) {
                if (antiKostka.flag148) {
                    antiKostka.stopRestore(true);
                } else {
                    ChatUtil.addChatMessage("Restoring layout...");
                    antiKostka.startRestore();
                }
            }
        }
    }

    private void saveInventory() {
        this.map41.clear();

        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
                this.map41.put(i, stack.copy());
            }
        }

        ItemStack offHandStack = mc.player.getOffHandStack();
        if (!offHandStack.isEmpty()) {
            this.map41.put(40, offHandStack.copy());
        }
    }

    private void saveFocusedSlot() {
        if (mc.currentScreen instanceof HandledScreen handledScreen) {
            Slot focusedSlot = ((HandledScreenAccessor)handledScreen).getFocusedSlot();
            if (focusedSlot != null) {
                int i = this.inventoryIndex(focusedSlot);
                if (i != -1) {
                    this.saveSlot(i, focusedSlot.getStack());
                    ChatUtil.addChatMessage("Slot #" + i + " saved!");
                } else {
                    ChatUtil.addChatMessage("This slot cannot be saved.");
                }

                return;
            }
        }

        this.saveInventory();
        ChatUtil.addChatMessage("Full inventory layout saved!");
    }

    private void stopRestore(boolean var1) {
        if (this.flag148 && var1) {
            ChatUtil.addChatMessage("Restore stopped.");
        }

        this.flag148 = false;
    }

    private void startRestore() {
        if (!this.map41.isEmpty()) {
            this.flag148 = true;
            this.intValue124 = 0;
        }
    }

    private boolean isRestored() {
        if (this.map41.isEmpty()) {
            return false;
        } else {
            ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;

            for (Entry entry : this.map41.entrySet()) {
                int i = this.toScreenSlot((Integer)entry.getKey(), currentScreenHandler);
                if (i != -1 && !this.isSameItem(currentScreenHandler.getSlot(i).getStack(), (ItemStack)entry.getValue())) {
                    return true;
                }
            }

            return false;
        }
    }

    private int inventoryIndex(Slot slot) {
        if (!(slot.inventory instanceof PlayerInventory)) {
            return -1;
        } else {
            int index = slot.getIndex();
            if (index >= 0 && index <= 35) {
                return index;
            } else {
                return index == 40 ? 40 : -1;
            }
        }
    }

    private void saveSlot(int var1, ItemStack stack) {
        if (stack.isEmpty()) {
            this.map41.remove(var1);
        } else {
            this.map41.put(var1, stack.copy());
        }
    }

    private int findItem(ScreenHandler currentScreenHandler, ItemStack stack) {
        for (int i = 0; i < currentScreenHandler.slots.size(); i++) {
            Slot slot = currentScreenHandler.getSlot(i);
            if (slot.inventory instanceof PlayerInventory && slot.hasStack()) {
                int j = this.inventoryIndex(slot);
                int index = slot.getIndex();
                if ((index < 36 || index > 39) && this.isSameItem(slot.getStack(), stack)) {
                    if (j == -1) {
                        return i;
                    }

                    ItemStack stack2 = this.map41.get(j);
                    if (stack2 == null || !this.isSameItem(slot.getStack(), stack2)) {
                        return i;
                    }
                }
            }
        }

        return -1;
    }

    private void clickSlot(ScreenHandler currentScreenHandler, int item) {
        mc.interactionManager.clickSlot(currentScreenHandler.syncId, item, 0, SlotActionType.PICKUP, mc.player);
    }

    private int toScreenSlot(int var1, ScreenHandler currentScreenHandler) {
        if (currentScreenHandler instanceof PlayerScreenHandler) {
            if (var1 >= 0 && var1 <= 8) {
                return 36 + var1;
            }

            if (var1 >= 9 && var1 <= 35) {
                return var1;
            }

            if (var1 == 40) {
                return 45;
            }
        }

        int slotCount = currentScreenHandler.slots.size();
        if (slotCount >= 36) {
            int j = slotCount - 36;
            if (var1 >= 0 && var1 <= 8) {
                return j + 27 + var1;
            }

            if (var1 >= 9 && var1 <= 35) {
                return j + (var1 - 9);
            }
        }

        return -1;
    }

    private boolean isSameItem(ItemStack stack, ItemStack stack2) {
        if (stack.isEmpty() || stack2.isEmpty()) {
            return stack.isEmpty() == stack2.isEmpty();
        } else if (!ItemStack.areItemsEqual(stack, stack2)) {
            return false;
        } else if (stack.isDamageable() && stack2.isDamageable()) {
            ItemStack stack3 = stack.copy();
            ItemStack stack4 = stack2.copy();
            stack3.setDamage(0);
            stack4.setDamage(0);
            return ItemStack.areItemsAndComponentsEqual(stack3, stack4);
        } else {
            return ItemStack.areItemsAndComponentsEqual(stack, stack2);
        }
    }

    private int findEmptySlot(ScreenHandler currentScreenHandler) {
        for (int i = 0; i < currentScreenHandler.slots.size(); i++) {
            Slot slot = currentScreenHandler.getSlot(i);
            if (slot.inventory instanceof PlayerInventory) {
                int index = slot.getIndex();
                if (index < 36 || index > 39) {
                    int k = this.inventoryIndex(slot);
                    if (!slot.hasStack() && (k == -1 || !this.map41.containsKey(k))) {
                        return i;
                    }
                }
            }
        }

        for (int l = 0; l < currentScreenHandler.slots.size(); l++) {
            Slot slot = currentScreenHandler.getSlot(l);
            if (slot.inventory instanceof PlayerInventory) {
                int index = slot.getIndex();
                if (index < 36 || index > 39) {
                    int j1 = this.inventoryIndex(slot);
                    if (j1 != -1) {
                        ItemStack stack = this.map41.get(j1);
                        if (stack == null || !this.isSameItem(slot.getStack(), stack)) {
                            return l;
                        }
                    }
                }
            }
        }

        return -1;
    }

    private void tickRestore() {
        ScreenHandler currentScreenHandler = mc.player.currentScreenHandler;
        if (currentScreenHandler == null) {
            this.flag148 = false;
        } else {
            for (int i = 0; i < 40 && this.flag148; i++) {
                ItemStack cursorStack = currentScreenHandler.getCursorStack();
                boolean flagx = false;
                if (cursorStack.isEmpty()) {
                    for (Entry entry : this.map41.entrySet()) {
                        int j = this.toScreenSlot((Integer)entry.getKey(), currentScreenHandler);
                        if (j != -1 && !this.isSameItem(currentScreenHandler.getSlot(j).getStack(), (ItemStack)entry.getValue())) {
                            int item = this.findItem(currentScreenHandler, (ItemStack)entry.getValue());
                            if (item != -1) {
                                this.clickSlot(currentScreenHandler, item);
                                flagx = true;
                                break;
                            }
                        }
                    }

                    if (!flagx) {
                        this.flag148 = false;
                        this.intValue126 = 40;
                        ChatUtil.addChatMessage("Layout restored!");
                        return;
                    }
                } else {
                    int l = -1;

                    for (Entry entry : this.map41.entrySet()) {
                        if (this.isSameItem(cursorStack, (ItemStack)entry.getValue())) {
                            int j1 = this.toScreenSlot((Integer)entry.getKey(), currentScreenHandler);
                            if (j1 != -1 && !this.isSameItem(currentScreenHandler.getSlot(j1).getStack(), (ItemStack)entry.getValue())) {
                                l = (Integer)entry.getKey();
                                break;
                            }
                        }
                    }

                    if (l != -1) {
                        this.clickSlot(currentScreenHandler, this.toScreenSlot(l, currentScreenHandler));
                        flagx = true;
                    } else {
                        int emptySlot = this.findEmptySlot(currentScreenHandler);
                        if (emptySlot != -1) {
                            this.clickSlot(currentScreenHandler, emptySlot);
                            flagx = true;
                        } else {
                            mc.interactionManager.clickSlot(currentScreenHandler.syncId, -999, 0, SlotActionType.PICKUP, mc.player);
                            this.flag148 = false;
                        }
                    }
                }

                if (!flagx) {
                    break;
                }
            }

            if (++this.intValue124 > 100) {
                this.flag148 = false;
                this.intValue126 = 40;
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent tickEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            if (this.intValue126 > 0) {
                this.intValue126--;
            }

            if (this.intValue126 == 0 && !this.flag148 && !this.map41.isEmpty()) {
                if (this.auto.is("On Open")) {
                    boolean flagx = mc.currentScreen instanceof InventoryScreen;
                    if (flagx && !this.flag149 && this.isRestored()) {
                        ChatUtil.addChatMessage("Layout mismatch detected, restoring...");
                        this.startRestore();
                    }

                    this.flag149 = flagx;
                } else if (this.auto.is("Continuous") && ++this.intValue125 >= 20) {
                    this.intValue125 = 0;
                    if (this.isRestored()) {
                        this.startRestore();
                    }
                }
            } else if (this.auto.is("On Open")) {
                this.flag149 = mc.currentScreen instanceof InventoryScreen;
            }

            if (this.flag148) {
                this.tickRestore();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent worldLoadEvent) {
        this.stopRestore(false);
        this.flag149 = false;
        this.intValue126 = 0;
    }

    @Subscribe
    public void onKey(KeyEvent keyEvent) {
        if (mc.player != null && mc.world != null) {
            int i = keyEvent.getKey();
            if (i != -1) {
                if (i == this.saveBind.get()) {
                    this.saveFocusedSlot();
                } else if (i == this.restoreBind.get()) {
                    if (this.flag148) {
                        this.stopRestore(true);
                    } else {
                        ChatUtil.addChatMessage("Restoring layout...");
                        this.startRestore();
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.stopRestore(false);
        this.flag149 = false;
    }
}
