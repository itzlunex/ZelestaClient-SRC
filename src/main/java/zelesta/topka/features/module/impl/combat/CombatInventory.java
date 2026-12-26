package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.DataComponentTypes;
import zelesta.topka.other.manager.event_impl.MoveInputEvent;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class CombatInventory implements IMinecraft {
    public static boolean ready() {
        return mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && mc.currentScreen == null
            && !mc.player.isTouchingWater()
            && !mc.player.isInLava()
            && !mc.player.hasVehicle()
            && !mc.player.getAbilities().flying
            && !mc.player.isSpectator();
    }

    private CombatInventory() {
    }

    public static void jump(MoveInputEvent var0) {
        PlayerInput playerinput = var0.getInput();
        var0.setInput(
            new PlayerInput(
                playerinput.forward(),
                playerinput.backward(),
                playerinput.left(),
                playerinput.right(),
                true,
                playerinput.sneak(),
                playerinput.sprint()
            )
        );
        var0.setJumpManaged(true);
    }

    public static boolean canClickInventory() {
        return mc.player != null
            && mc.interactionManager != null
            && mc.player.currentScreenHandler == mc.player.playerScreenHandler
            && mc.player.playerScreenHandler.getCursorStack().isEmpty();
    }

    public static int glideRetryTicks(int var0) {
        return Math.max(mc.player.getAbilities().allowFlying ? 8 : 2, var0);
    }

    public static boolean consumingItem() {
        if (!mc.player.isUsingItem()) {
            return false;
        } else {
            ItemStack itemstack = mc.player.getActiveItem();
            return itemstack.contains(DataComponentTypes.FOOD) || itemstack.contains(DataComponentTypes.POTION_CONTENTS);
        }
    }

    private static boolean priv_zdn(ItemStack var0) {
        return var0.isOf(Items.ELYTRA) && LivingEntity.canGlideWith(var0, EquipmentSlot.CHEST);
    }

    public static int findItem(Item var0) {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(var0)) {
                return i;
            }
        }

        return -1;
    }

    private static void priv_sdn(int var0, int var1, SlotActionType var2) {
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, var0, var1, var2, mc.player);
    }

    public static boolean equipMace() {
        if (mc.player.getMainHandStack().isOf(Items.MACE)) {
            return true;
        } else {
            int i = findItem(Items.MACE);
            if (i >= 0 && canClickInventory()) {
                if (i < 9) {
                    mc.player.getInventory().setSelectedSlot(i);
                } else {
                    priv_sdn(i, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP);
                }

                return mc.player.getMainHandStack().isOf(Items.MACE);
            } else {
                return false;
            }
        }
    }

    public static int findElytra() {
        for (int i = 0; i < 36; i++) {
            if (priv_zdn(mc.player.getInventory().getStack(i))) {
                return i;
            }
        }

        return -1;
    }

    public static boolean hasElytra() {
        return priv_zdn(mc.player.getEquippedStack(EquipmentSlot.CHEST));
    }

    public static boolean swapChest(int var0) {
        if (!canClickInventory()) {
            return false;
        } else {
            byte b0 = 6;
            if (var0 < 9) {
                priv_sdn(b0, var0, SlotActionType.SWAP);
            } else {
                priv_sdn(var0, 0, SlotActionType.PICKUP);
                priv_sdn(b0, 0, SlotActionType.PICKUP);
                priv_sdn(var0, 0, SlotActionType.PICKUP);
            }

            return true;
        }
    }

    public static boolean hasRockets() {
        return mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET) || findItem(Items.FIREWORK_ROCKET) >= 0;
    }

    public static boolean useRocket(boolean var0, boolean var1) {
        if (mc.player.isGliding() && hasElytra() && canClickInventory()) {
            if (var0 && mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) {
                return mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND).isAccepted();
            } else if (mc.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
                return mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND).isAccepted();
            } else {
                int i = findItem(Items.FIREWORK_ROCKET);
                if (i < 0) {
                    return mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)
                        && mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND).isAccepted();
                } else {
                    PlayerInventory playerinventory = mc.player.getInventory();
                    int j = playerinventory.getSelectedSlot();
                    if (!var0 && i < 9) {
                        playerinventory.setSelectedSlot(i);

                        boolean flag1;
                        try {
                            flag1 = mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND).isAccepted();
                        } finally {
                            playerinventory.setSelectedSlot(j);
                            mc.interactionManager.syncSelectedSlot();
                        }

                        return flag1;
                    } else {
                        int k = i < 9 ? i + 36 : i;
                        int l = var0 ? 40 : j;
                        if (var0 && var1) {
                            priv_sdn(k, 0, SlotActionType.PICKUP);
                            priv_sdn(45, 0, SlotActionType.PICKUP);
                            priv_sdn(k, 0, SlotActionType.PICKUP);
                        } else {
                            priv_sdn(k, l, SlotActionType.SWAP);
                        }

                        boolean flag;
                        try {
                            flag = mc.interactionManager.interactItem(mc.player, var0 ? Hand.OFF_HAND : Hand.MAIN_HAND).isAccepted();
                        } finally {
                            priv_sdn(k, l, SlotActionType.SWAP);
                        }

                        return flag;
                    }
                }
            }
        } else {
            return false;
        }
    }

    public static boolean useRocket(boolean var0) {
        return useRocket(var0, false);
    }
}
