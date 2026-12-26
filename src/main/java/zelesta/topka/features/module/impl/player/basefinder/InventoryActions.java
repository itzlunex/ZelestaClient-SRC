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

    public static boolean drop(MinecraftClient client, ClientPlayerEntity player, int trident) {
        if (!ready(client, player)) {
            return false;
        } else {
            ItemStack stack = player.getInventory().getStack(trident);
            if (stack.isEmpty()) {
                return false;
            } else {
                client.interactionManager.clickSlot(player.playerScreenHandler.syncId, handlerSlot(trident), 1, SlotActionType.THROW, player);
                return true;
            }
        }
    }

    public static boolean ready(MinecraftClient client, ClientPlayerEntity player) {
        return client.interactionManager != null && client.currentScreen == null && player.currentScreenHandler == player.playerScreenHandler && player.playerScreenHandler.getCursorStack().isEmpty();
    }

    private InventoryActions() {
    }

    public static void select(ClientPlayerEntity player, int trident) {
        if (trident >= 0 && trident < 9 && player.getInventory().getSelectedSlot() != trident) {
            player.getInventory().setSelectedSlot(trident);
        }
    }

    public static boolean toOffhand(MinecraftClient client, ClientPlayerEntity player, int totemSlot) {
        if (!ready(client, player)) {
            return false;
        } else {
            client.interactionManager.clickSlot(player.playerScreenHandler.syncId, handlerSlot(totemSlot), 40, SlotActionType.SWAP, player);
            return true;
        }
    }

    public static int handlerSlot(int totemSlot) {
        if (totemSlot < 9) {
            return 36 + totemSlot;
        } else {
            return totemSlot == 40 ? 45 : totemSlot;
        }
    }

    public static boolean wear(MinecraftClient client, ClientPlayerEntity player, int spareElytra, int var3) {
        if (!ready(client, player) || spareElytra < 0) {
            return false;
        } else if (spareElytra >= 9) {
            return toHotbar(client, player, spareElytra, var3);
        } else {
            client.interactionManager.clickSlot(player.playerScreenHandler.syncId, 6, spareElytra, SlotActionType.SWAP, player);
            return true;
        }
    }

    public static boolean toHotbar(MinecraftClient client, ClientPlayerEntity player, int trident, int trident2) {
        if (ready(client, player) && trident >= 9 && trident < 36) {
            client.interactionManager.clickSlot(player.playerScreenHandler.syncId, handlerSlot(trident), trident2, SlotActionType.SWAP, player);
            return true;
        } else {
            return false;
        }
    }
}
