package zelesta.topka.other.utils.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.DataComponentTypes;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class ArmorSwapUtil implements IMinecraft {
    public static final int HEAD_HANDLER_SLOT = 5;
    public static final int CHEST_HANDLER_SLOT = 6;
    public static final int LEGS_HANDLER_SLOT = 7;
    public static final int FEET_HANDLER_SLOT = 8;

    private ArmorSwapUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static boolean releaseChest(Item elytra) {
        if (mc.player != null && mc.interactionManager != null) {
            if (!mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(elytra)) {
                return true;
            } else {
                int chestplateInHotbar = findChestplateInHotbar();
                if (chestplateInHotbar == -1) {
                    int chestplateInInventory = findChestplateInInventory();
                    if (chestplateInInventory != -1) {
                        int syncId = mc.player.playerScreenHandler.syncId;
                        mc.interactionManager.clickSlot(syncId, chestplateInInventory, 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(syncId, 6, 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(syncId, chestplateInInventory, 0, SlotActionType.PICKUP, mc.player);
                        return true;
                    }

                    chestplateInHotbar = findEmptyHotbarSlot();
                }

                if (chestplateInHotbar == -1) {
                    return false;
                } else {
                    swapChestSlot(chestplateInHotbar);
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    public static boolean isChestEquippedWith(Item elytra) {
        return mc.player != null && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(elytra);
    }

    public static boolean swapIntoArmorHandler(int var0, int var1) {
        if (mc.player == null || mc.interactionManager == null) {
            return false;
        } else if (var0 >= 36 && var0 <= 44) {
            swapSlots(var1, var0 - 36);
            return true;
        } else {
            int emptyHotbarSlot = findEmptyHotbarSlot();
            if (emptyHotbarSlot == -1) {
                return false;
            } else {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, var0, emptyHotbarSlot, SlotActionType.SWAP, mc.player);
                swapSlots(var1, emptyHotbarSlot);
                return true;
            }
        }
    }

    public static int findEmptyHotbarSlot() {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).isEmpty()) {
                    return i;
                }
            }

            return -1;
        }
    }

    private static int findInInventory(Item elytra) {
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(elytra)) {
                return i;
            }
        }

        return -1;
    }

    public static boolean equipChest(Item elytra) {
        if (mc.player != null && mc.interactionManager != null) {
            if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(elytra)) {
                return true;
            } else {
                int inHotbar = findInHotbar(elytra);
                if (inHotbar != -1) {
                    swapChestSlot(inHotbar);
                    return true;
                } else {
                    int inInventory = findInInventory(elytra);
                    if (inInventory == -1) {
                        return false;
                    } else {
                        int emptyHotbarSlot = findEmptyHotbarSlot();
                        if (emptyHotbarSlot == -1) {
                            return false;
                        } else {
                            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, inInventory, emptyHotbarSlot, SlotActionType.SWAP, mc.player);
                            swapChestSlot(emptyHotbarSlot);
                            return true;
                        }
                    }
                }
            }
        } else {
            return false;
        }
    }

    private static int findInHotbar(Item elytra) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(elytra)) {
                return i;
            }
        }

        return -1;
    }

    private static boolean isChestArmor(ItemStack stack) {
        if (stack != null && !stack.isEmpty() && !stack.isOf(Items.ELYTRA)) {
            EquippableComponent equippableComponent = (EquippableComponent)stack.get(DataComponentTypes.EQUIPPABLE);
            return equippableComponent != null && equippableComponent.slot() == EquipmentSlot.CHEST;
        } else {
            return false;
        }
    }

    private static void swapSlots(int var0, int emptyHotbarSlot) {
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, var0, emptyHotbarSlot, SlotActionType.SWAP, mc.player);
    }

    private static void swapChestSlot(int emptyHotbarSlot) {
        swapSlots(6, emptyHotbarSlot);
    }

    private static int findChestplateInHotbar() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (isChestArmor(stack)) {
                return i;
            }
        }

        return -1;
    }

    private static int findChestplateInInventory() {
        for (int i = 9; i < 36; i++) {
            if (isChestArmor(mc.player.getInventory().getStack(i))) {
                return i;
            }
        }

        return -1;
    }
}
