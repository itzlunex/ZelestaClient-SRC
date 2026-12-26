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
    private final Deque<int[]> deque = new ArrayDeque<>();
    private int intValue = -1;

    public static InventoryTweaks get() {
        return Modules.get(InventoryTweaks.class);
    }

    public static void handleContainerKey(int var0) {
        InventoryTweaks inventorytweaks = get();
        if (inventorytweaks != null
            && inventorytweaks.isEnabled()
            && mc.player != null
            && mc.interactionManager != null
            && !(mc.currentScreen instanceof CreativeInventoryScreen)
            && !(mc.currentScreen instanceof AnvilScreen)) {
            if (inventorytweaks.containerDrop.getValue() != -1 && var0 == inventorytweaks.containerDrop.getValue()) {
                inventorytweaks.priv_fmv();
            } else if (inventorytweaks.containerTake.getValue() != -1 && var0 == inventorytweaks.containerTake.getValue()) {
                inventorytweaks.priv_pmv();
            } else if (inventorytweaks.containerSort.getValue() != -1 && var0 == inventorytweaks.containerSort.getValue()) {
                inventorytweaks.priv_wmv();
            }
        }
    }

    @Subscribe
    public void onTick(TickEvent var1) {
        if (!this.deque.isEmpty()) {
            if (mc.player != null && mc.interactionManager != null && this.priv_omv() && mc.player.currentScreenHandler.syncId == this.intValue) {
                int[] aint = this.deque.poll();
                if (aint != null) {
                    this.priv_mmv(mc.player.currentScreenHandler, aint[0], aint[1]);
                }
            } else {
                this.deque.clear();
                this.intValue = -1;
            }
        }
    }

    @Subscribe
    public void onWorldLoad(WorldLoadEvent var1) {
        this.deque.clear();
        this.intValue = -1;
    }

    private void priv_ymv() {
        int i = mc.player.playerScreenHandler.syncId;
        int j = this.excludeHotbar.getValue() ? 9 : 0;

        for (int k = j; k < 36; k++) {
            ItemStack itemstack = mc.player.getInventory().getStack(k);
            if (!itemstack.isEmpty()) {
                mc.interactionManager.clickSlot(i, k < 9 ? k + 36 : k, 1, SlotActionType.THROW, mc.player);
            }
        }
    }

    private void priv_nmv() {
        if (!this.priv_omv()) {
            int i = mc.player.playerScreenHandler.syncId;

            for (int j = 0; j < EQUIPMENT_SLOTS.length; j++) {
                ItemStack itemstack = mc.player.getEquippedStack(EQUIPMENT_SLOTS[j]);
                if (!itemstack.isEmpty()) {
                    int k = this.priv_aamv();
                    if (k == -1) {
                        return;
                    }

                    int l = 5 + j;
                    mc.interactionManager.clickSlot(i, l, 0, SlotActionType.PICKUP, mc.player);
                    mc.interactionManager.clickSlot(i, k, 0, SlotActionType.PICKUP, mc.player);
                    if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                        mc.interactionManager.clickSlot(i, l, 0, SlotActionType.PICKUP, mc.player);
                    }
                }
            }
        }
    }

    private static int priv_lmv(String var0, String var1) {
        if (var0 == null && var1 == null) {
            return 0;
        } else if (var0 == null) {
            return 1;
        } else {
            return var1 == null ? -1 : var0.compareToIgnoreCase(var1);
        }
    }

    private List<Integer> priv_gmv(ScreenHandler var1) {
        ArrayList arraylist = new ArrayList();
        int i = Math.max(0, var1.slots.size() - 36);

        for (int j = 0; j < i; j++) {
            arraylist.add(j);
        }

        return arraylist;
    }

    private void priv_wmv() {
        if (this.priv_omv()) {
            ScreenHandler screenhandler = mc.player.currentScreenHandler;
            List<Integer> list = this.priv_gmv(screenhandler);
            ArrayList arraylist = new ArrayList(list.size());

            for (int i : list) {
                ItemStack itemstack = screenhandler.getSlot(i).getStack();
                arraylist.add(itemstack.isEmpty() ? null : itemstack.getName().getString());
            }

            this.deque.clear();
            this.intValue = screenhandler.syncId;

            for (int j = 0; j < list.size(); j++) {
                int k = j;

                for (int l = j + 1; l < list.size(); l++) {
                    if (priv_lmv((String)arraylist.get(l), (String)arraylist.get(k)) < 0) {
                        k = l;
                    }
                }

                if (k != j) {
                    this.deque.add(new int[]{list.get(j), list.get(k)});
                    String s = (String)arraylist.get(j);
                    arraylist.set(j, (String)arraylist.get(k));
                    arraylist.set(k, s);
                }
            }
        }
    }

    private void priv_mmv(ScreenHandler var1, int var2, int var3) {
        int i = var1.syncId;
        mc.interactionManager.clickSlot(i, var2, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(i, var3, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(i, var2, 0, SlotActionType.PICKUP, mc.player);
    }

    private int priv_aamv() {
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

    private void priv_pmv() {
        if (this.priv_omv()) {
            ScreenHandler screenhandler = mc.player.currentScreenHandler;

            for (int i : this.priv_gmv(screenhandler)) {
                if (screenhandler.getSlot(i).hasStack()) {
                    mc.interactionManager.clickSlot(screenhandler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                }
            }
        }
    }

    private void priv_fmv() {
        if (this.priv_omv()) {
            ScreenHandler screenhandler = mc.player.currentScreenHandler;

            for (int i : this.priv_gmv(screenhandler)) {
                if (screenhandler.getSlot(i).hasStack()) {
                    mc.interactionManager.clickSlot(screenhandler.syncId, i, 1, SlotActionType.THROW, mc.player);
                }
            }
        }
    }

    private boolean priv_omv() {
        return mc.player.currentScreenHandler != mc.player.playerScreenHandler;
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (mc.player != null && mc.interactionManager != null) {
            if (this.armorSwap.getValue() != -1 && var1.getKey() == this.armorSwap.getValue()) {
                this.priv_nmv();
            } else if (this.dropAll.getValue() != -1 && var1.getKey() == this.dropAll.getValue()) {
                this.priv_ymv();
            } else if (this.containerDrop.getValue() != -1 && var1.getKey() == this.containerDrop.getValue()) {
                this.priv_fmv();
            } else if (this.containerTake.getValue() != -1 && var1.getKey() == this.containerTake.getValue()) {
                this.priv_pmv();
            } else if (this.containerSort.getValue() != -1 && var1.getKey() == this.containerSort.getValue()) {
                this.priv_wmv();
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.deque.clear();
        this.intValue = -1;
    }
}
