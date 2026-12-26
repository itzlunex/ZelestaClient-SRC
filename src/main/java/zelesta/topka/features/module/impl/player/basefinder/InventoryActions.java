package zelesta.topka.features.module.impl.player.basefinder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public final class InventoryActions {
    private static final int INT_VALUE = 6;
    private static final int INT_VALUE_2 = 40;

    public static boolean drop(MinecraftClient var0, ClientPlayerEntity var1, int var2) {
        if (!ready(var0, var1)) {
            return false;
        } else {
            ItemStack itemstack = var1.getInventory().getStack(var2);
            if (itemstack.isEmpty()) {
                return false;
            } else {
                var0.interactionManager.clickSlot(var1.playerScreenHandler.syncId, handlerSlot(var2), 1, SlotActionType.THROW, var1);
                return true;
            }
        }
    }

    public static boolean ready(MinecraftClient var0, ClientPlayerEntity var1) {
        return var0.interactionManager != null && var0.currentScreen == null && var1.currentScreenHandler == var1.playerScreenHandler && var1.playerScreenHandler.getCursorStack().isEmpty();
    }

    private InventoryActions() {
    }

    public static void select(ClientPlayerEntity var0, int var1) {
        if (var1 >= 0 && var1 < 9 && var0.getInventory().getSelectedSlot() != var1) {
            var0.getInventory().setSelectedSlot(var1);
        }
    }

    public static boolean toOffhand(MinecraftClient var0, ClientPlayerEntity var1, int var2) {
        if (!ready(var0, var1)) {
            return false;
        } else {
            var0.interactionManager.clickSlot(var1.playerScreenHandler.syncId, handlerSlot(var2), 40, SlotActionType.SWAP, var1);
            return true;
        }
    }

    public static int handlerSlot(int var0) {
        if (var0 < 9) {
            return 36 + var0;
        } else {
            return var0 == 40 ? 45 : var0;
        }
    }

    public static boolean wear(MinecraftClient var0, ClientPlayerEntity var1, int var2, int var3) {
        if (!ready(var0, var1) || var2 < 0) {
            return false;
        } else if (var2 >= 9) {
            return toHotbar(var0, var1, var2, var3);
        } else {
            var0.interactionManager.clickSlot(var1.playerScreenHandler.syncId, 6, var2, SlotActionType.SWAP, var1);
            return true;
        }
    }

    public static boolean toHotbar(MinecraftClient var0, ClientPlayerEntity var1, int var2, int var3) {
        if (ready(var0, var1) && var2 >= 9 && var2 < 36) {
            var0.interactionManager.clickSlot(var1.playerScreenHandler.syncId, handlerSlot(var2), var3, SlotActionType.SWAP, var1);
            return true;
        } else {
            return false;
        }
    }
}
