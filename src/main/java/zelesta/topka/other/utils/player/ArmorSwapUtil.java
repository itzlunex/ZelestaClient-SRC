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

    public static boolean releaseChest(Item var0) {
        if (mc.player != null && mc.interactionManager != null) {
            if (!mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(var0)) {
                return true;
            } else {
                int i = priv_cre();
                if (i == -1) {
                    int j = priv_aard();
                    if (j != -1) {
                        int k = mc.player.playerScreenHandler.syncId;
                        mc.interactionManager.clickSlot(k, j, 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(k, 6, 0, SlotActionType.PICKUP, mc.player);
                        mc.interactionManager.clickSlot(k, j, 0, SlotActionType.PICKUP, mc.player);
                        return true;
                    }

                    i = findEmptyHotbarSlot();
                }

                if (i == -1) {
                    return false;
                } else {
                    priv_bbrd(i);
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    public static boolean isChestEquippedWith(Item var0) {
        return mc.player != null && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(var0);
    }

    public static boolean swapIntoArmorHandler(int var0, int var1) {
        if (mc.player == null || mc.interactionManager == null) {
            return false;
        } else if (var0 >= 36 && var0 <= 44) {
            priv_are(var1, var0 - 36);
            return true;
        } else {
            int i = findEmptyHotbarSlot();
            if (i == -1) {
                return false;
            } else {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, var0, i, SlotActionType.SWAP, mc.player);
                priv_are(var1, i);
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

    private static int priv_tre(Item var0) {
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(var0)) {
                return i;
            }
        }

        return -1;
    }

    public static boolean equipChest(Item var0) {
        if (mc.player != null && mc.interactionManager != null) {
            if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(var0)) {
                return true;
            } else {
                int i = priv_bre(var0);
                if (i != -1) {
                    priv_bbrd(i);
                    return true;
                } else {
                    int j = priv_tre(var0);
                    if (j == -1) {
                        return false;
                    } else {
                        int k = findEmptyHotbarSlot();
                        if (k == -1) {
                            return false;
                        } else {
                            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, j, k, SlotActionType.SWAP, mc.player);
                            priv_bbrd(k);
                            return true;
                        }
                    }
                }
            }
        } else {
            return false;
        }
    }

    private static int priv_bre(Item var0) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(var0)) {
                return i;
            }
        }

        return -1;
    }

    private static boolean priv_jre(ItemStack var0) {
        if (var0 != null && !var0.isEmpty() && !var0.isOf(Items.ELYTRA)) {
            EquippableComponent equippablecomponent = (EquippableComponent)var0.get(DataComponentTypes.EQUIPPABLE);
            return equippablecomponent != null && equippablecomponent.slot() == EquipmentSlot.CHEST;
        } else {
            return false;
        }
    }

    private static void priv_are(int var0, int var1) {
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, var0, var1, SlotActionType.SWAP, mc.player);
    }

    private static void priv_bbrd(int var0) {
        priv_are(6, var0);
    }

    private static int priv_cre() {
        for (int i = 0; i < 9; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (priv_jre(itemstack)) {
                return i;
            }
        }

        return -1;
    }

    private static int priv_aard() {
        for (int i = 9; i < 36; i++) {
            if (priv_jre(mc.player.getInventory().getStack(i))) {
                return i;
            }
        }

        return -1;
    }
}
