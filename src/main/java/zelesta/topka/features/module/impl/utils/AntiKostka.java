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
    private static final int INT_VALUE = 40;
    private static final int INT_VALUE_2 = 100;
    private static final int INT_VALUE_3 = 20;
    private static final int INT_VALUE_4 = 40;
    private static final int INT_VALUE_5 = 40;
    private final Map<Integer, ItemStack> map = new HashMap<>();
    private boolean flag;
    private int intValue;
    private int intValue2;
    private int intValue3;
    private boolean flag2;

    public static AntiKostka get() {
        return Modules.get(AntiKostka.class);
    }

    public static void handleContainerKey(int var0) {
        AntiKostka antikostka = get();
        if (antikostka != null && antikostka.isEnabled() && mc.player != null && mc.world != null && var0 != -1) {
            if (var0 == antikostka.saveBind.get()) {
                antikostka.priv_amn();
            } else if (var0 == antikostka.restoreBind.get()) {
                if (antikostka.flag) {
                    antikostka.priv_jmn(true);
                } else {
                    ChatUtil.addChatMessage("Restoring layout...");
                    antikostka.priv_cmn();
                }
            }
        }
    }

    private void priv_tmn() {
        this.map.clear();

        for (int i = 0; i < 36; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (!itemstack.isEmpty()) {
                this.map.put(i, itemstack.copy());
            }
        }

        ItemStack itemstack1 = mc.player.getOffHandStack();
        if (!itemstack1.isEmpty()) {
            this.map.put(40, itemstack1.copy());
        }
    }

    private void priv_amn() {
        if (mc.currentScreen instanceof HandledScreen handledscreen) {
            Slot slot = ((HandledScreenAccessor)handledscreen).getFocusedSlot();
            if (slot != null) {
                int i = this.priv_rmn(slot);
                if (i != -1) {
                    this.priv_bmn(i, slot.getStack());
                    ChatUtil.addChatMessage("Slot #" + i + " saved!");
                } else {
                    ChatUtil.addChatMessage("This slot cannot be saved.");
                }

                return;
            }
        }

        this.priv_tmn();
        ChatUtil.addChatMessage("Full inventory layout saved!");
    }

    private void priv_jmn(boolean var1) {
        if (this.flag && var1) {
            ChatUtil.addChatMessage("Restore stopped.");
        }

        this.flag = false;
    }

    private void priv_cmn() {
        if (!this.map.isEmpty()) {
            this.flag = true;
            this.intValue = 0;
        }
    }

    private boolean priv_kmn() {
        if (this.map.isEmpty()) {
            return false;
        } else {
            ScreenHandler screenhandler = mc.player.currentScreenHandler;

            for (Entry entry : this.map.entrySet()) {
                int i = this.priv_qmn((Integer)entry.getKey(), screenhandler);
                if (i != -1 && !this.priv_dmn(screenhandler.getSlot(i).getStack(), (ItemStack)entry.getValue())) {
                    return true;
                }
            }

            return false;
        }
    }

    private int priv_rmn(Slot var1) {
        if (!(var1.inventory instanceof PlayerInventory)) {
            return -1;
        } else {
            int i = var1.getIndex();
            if (i >= 0 && i <= 35) {
                return i;
            } else {
                return i == 40 ? 40 : -1;
            }
        }
    }

    private void priv_bmn(int var1, ItemStack var2) {
        if (var2.isEmpty()) {
            this.map.remove(var1);
        } else {
            this.map.put(var1, var2.copy());
        }
    }

    private int priv_zmn(ScreenHandler var1, ItemStack var2) {
        for (int i = 0; i < var1.slots.size(); i++) {
            Slot slot = var1.getSlot(i);
            if (slot.inventory instanceof PlayerInventory && slot.hasStack()) {
                int j = this.priv_rmn(slot);
                int k = slot.getIndex();
                if ((k < 36 || k > 39) && this.priv_dmn(slot.getStack(), var2)) {
                    if (j == -1) {
                        return i;
                    }

                    ItemStack itemstack = this.map.get(j);
                    if (itemstack == null || !this.priv_dmn(slot.getStack(), itemstack)) {
                        return i;
                    }
                }
            }
        }

        return -1;
    }

    private void priv_xmn(ScreenHandler var1, int var2) {
        mc.interactionManager.clickSlot(var1.syncId, var2, 0, SlotActionType.PICKUP, mc.player);
    }

    private int priv_qmn(int var1, ScreenHandler var2) {
        if (var2 instanceof PlayerScreenHandler) {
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

        int i = var2.slots.size();
        if (i >= 36) {
            int j = i - 36;
            if (var1 >= 0 && var1 <= 8) {
                return j + 27 + var1;
            }

            if (var1 >= 9 && var1 <= 35) {
                return j + (var1 - 9);
            }
        }

        return -1;
    }

    private boolean priv_dmn(ItemStack var1, ItemStack var2) {
        if (var1.isEmpty() || var2.isEmpty()) {
            return var1.isEmpty() == var2.isEmpty();
        } else if (!ItemStack.areItemsEqual(var1, var2)) {
            return false;
        } else if (var1.isDamageable() && var2.isDamageable()) {
            ItemStack itemstack = var1.copy();
            ItemStack itemstack1 = var2.copy();
            itemstack.setDamage(0);
            itemstack1.setDamage(0);
            return ItemStack.areItemsAndComponentsEqual(itemstack, itemstack1);
        } else {
            return ItemStack.areItemsAndComponentsEqual(var1, var2);
        }
    }

    private int priv_smn(ScreenHandler var1) {
        for (int i = 0; i < var1.slots.size(); i++) {
            Slot slot = var1.getSlot(i);
            if (slot.inventory instanceof PlayerInventory) {
                int j = slot.getIndex();
                if (j < 36 || j > 39) {
                    int k = this.priv_rmn(slot);
                    if (!slot.hasStack() && (k == -1 || !this.map.containsKey(k))) {
                        return i;
                    }
                }
            }
        }

        for (int l = 0; l < var1.slots.size(); l++) {
            Slot slot1 = var1.getSlot(l);
            if (slot1.inventory instanceof PlayerInventory) {
                int i1 = slot1.getIndex();
                if (i1 < 36 || i1 > 39) {
                    int j1 = this.priv_rmn(slot1);
                    if (j1 != -1) {
                        ItemStack itemstack = this.map.get(j1);
                        if (itemstack == null || !this.priv_dmn(slot1.getStack(), itemstack)) {
                            return l;
                        }
                    }
                }
            }
        }

        return -1;
    }

    private void priv_hmn() {
        ScreenHandler screenhandler = mc.player.currentScreenHandler;
        if (screenhandler == null) {
            this.flag = false;
        } else {
            for (int i = 0; i < 40 && this.flag; i++) {
                ItemStack itemstack = screenhandler.getCursorStack();
                boolean flagx = false;
                if (itemstack.isEmpty()) {
                    for (Entry entry : this.map.entrySet()) {
                        int j = this.priv_qmn((Integer)entry.getKey(), screenhandler);
                        if (j != -1 && !this.priv_dmn(screenhandler.getSlot(j).getStack(), (ItemStack)entry.getValue())) {
                            int k = this.priv_zmn(screenhandler, (ItemStack)entry.getValue());
                            if (k != -1) {
                                this.priv_xmn(screenhandler, k);
                                flagx = true;
                                break;
                            }
                        }
                    }

                    if (!flagx) {
                        this.flag = false;
                        this.intValue3 = 40;
                        ChatUtil.addChatMessage("Layout restored!");
                        return;
                    }
                } else {
                    int l = -1;

                    for (Entry entry1 : this.map.entrySet()) {
                        if (this.priv_dmn(itemstack, (ItemStack)entry1.getValue())) {
                            int j1 = this.priv_qmn((Integer)entry1.getKey(), screenhandler);
                            if (j1 != -1 && !this.priv_dmn(screenhandler.getSlot(j1).getStack(), (ItemStack)entry1.getValue())) {
                                l = (Integer)entry1.getKey();
                                break;
                            }
                        }
                    }

                    if (l != -1) {
                        this.priv_xmn(screenhandler, this.priv_qmn(l, screenhandler));
                        flagx = true;
                    } else {
                        int i1 = this.priv_smn(screenhandler);
                        if (i1 != -1) {
                            this.priv_xmn(screenhandler, i1);
                            flagx = true;
                        } else {
                            mc.interactionManager.clickSlot(screenhandler.syncId, -999, 0, SlotActionType.PICKUP, mc.player);
                            this.flag = false;
                        }
                    }
                }

                if (!flagx) {
                    break;
                }
            }

            if (++this.intValue > 100) {
                this.flag = false;
                this.intValue3 = 40;
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            if (this.intValue3 > 0) {
                this.intValue3--;
            }

            if (this.intValue3 == 0 && !this.flag && !this.map.isEmpty()) {
                if (this.auto.is("On Open")) {
                    boolean flagx = mc.currentScreen instanceof InventoryScreen;
                    if (flagx && !this.flag2 && this.priv_kmn()) {
                        ChatUtil.addChatMessage("Layout mismatch detected, restoring...");
                        this.priv_cmn();
                    }

                    this.flag2 = flagx;
                } else if (this.auto.is("Continuous") && ++this.intValue2 >= 20) {
                    this.intValue2 = 0;
                    if (this.priv_kmn()) {
                        this.priv_cmn();
                    }
                }
            } else if (this.auto.is("On Open")) {
                this.flag2 = mc.currentScreen instanceof InventoryScreen;
            }

            if (this.flag) {
                this.priv_hmn();
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.priv_jmn(false);
        this.flag2 = false;
        this.intValue3 = 0;
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (mc.player != null && mc.world != null) {
            int i = var1.getKey();
            if (i != -1) {
                if (i == this.saveBind.get()) {
                    this.priv_amn();
                } else if (i == this.restoreBind.get()) {
                    if (this.flag) {
                        this.priv_jmn(true);
                    } else {
                        ChatUtil.addChatMessage("Restoring layout...");
                        this.priv_cmn();
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.priv_jmn(false);
        this.flag2 = false;
    }
}
