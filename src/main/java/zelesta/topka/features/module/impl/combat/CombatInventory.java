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

    public static void jump(MoveInputEvent moveInputEvent) {
        PlayerInput input = moveInputEvent.getInput();
        moveInputEvent.setInput(
            new PlayerInput(
                input.forward(),
                input.backward(),
                input.left(),
                input.right(),
                true,
                input.sneak(),
                input.sprint()
            )
        );
        moveInputEvent.setJumpManaged(true);
    }

    public static boolean canClickInventory() {
        return mc.player != null
            && mc.interactionManager != null
            && mc.player.currentScreenHandler == mc.player.playerScreenHandler
            && mc.player.playerScreenHandler.getCursorStack().isEmpty();
    }

    public static int glideRetryTicks(int elytraDelay) {
        return Math.max(mc.player.getAbilities().allowFlying ? 8 : 2, elytraDelay);
    }

    public static boolean consumingItem() {
        if (!mc.player.isUsingItem()) {
            return false;
        } else {
            ItemStack activeItem = mc.player.getActiveItem();
            return activeItem.contains(DataComponentTypes.FOOD) || activeItem.contains(DataComponentTypes.POTION_CONTENTS);
        }
    }

    private static boolean isUsableElytra(ItemStack stack) {
        return stack.isOf(Items.ELYTRA) && LivingEntity.canGlideWith(stack, EquipmentSlot.CHEST);
    }

    public static int findItem(Item mace) {
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(mace)) {
                return i;
            }
        }

        return -1;
    }

    private static void clickSlot(int elytra, int selectedSlot, SlotActionType pickup) {
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, elytra, selectedSlot, pickup, mc.player);
    }

    public static boolean equipMace() {
        if (mc.player.getMainHandStack().isOf(Items.MACE)) {
            return true;
        } else {
            int item = findItem(Items.MACE);
            if (item >= 0 && canClickInventory()) {
                if (item < 9) {
                    mc.player.getInventory().setSelectedSlot(item);
                } else {
                    clickSlot(item, mc.player.getInventory().getSelectedSlot(), SlotActionType.SWAP);
                }

                return mc.player.getMainHandStack().isOf(Items.MACE);
            } else {
                return false;
            }
        }
    }

    public static int findElytra() {
        for (int i = 0; i < 36; i++) {
            if (isUsableElytra(mc.player.getInventory().getStack(i))) {
                return i;
            }
        }

        return -1;
    }

    public static boolean hasElytra() {
        return isUsableElytra(mc.player.getEquippedStack(EquipmentSlot.CHEST));
    }

    public static boolean swapChest(int item) {
        if (!canClickInventory()) {
            return false;
        } else {
            byte item2 = 6;
            if (item < 9) {
                clickSlot(item2, item, SlotActionType.SWAP);
            } else {
                clickSlot(item, 0, SlotActionType.PICKUP);
                clickSlot(item2, 0, SlotActionType.PICKUP);
                clickSlot(item, 0, SlotActionType.PICKUP);
            }

            return true;
        }
    }

    public static boolean hasRockets() {
        return mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET) || findItem(Items.FIREWORK_ROCKET) >= 0;
    }

    public static boolean useRocket(boolean offhandFirework, boolean altFireworkSwap) {
        if (mc.player.isGliding() && hasElytra() && canClickInventory()) {
            if (offhandFirework && mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)) {
                return mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND).isAccepted();
            } else if (mc.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
                return mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND).isAccepted();
            } else {
                int item = findItem(Items.FIREWORK_ROCKET);
                if (item < 0) {
                    return mc.player.getOffHandStack().isOf(Items.FIREWORK_ROCKET)
                        && mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND).isAccepted();
                } else {
                    PlayerInventory inventory = mc.player.getInventory();
                    int selectedSlot = inventory.getSelectedSlot();
                    if (!offhandFirework && item < 9) {
                        inventory.setSelectedSlot(item);

                        boolean isAccepted;
                        try {
                            isAccepted = mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND).isAccepted();
                        } finally {
                            inventory.setSelectedSlot(selectedSlot);
                            mc.interactionManager.syncSelectedSlot();
                        }

                        return isAccepted;
                    } else {
                        int item2 = item < 9 ? item + 36 : item;
                        int selectedSlot2 = offhandFirework ? 40 : selectedSlot;
                        if (offhandFirework && altFireworkSwap) {
                            clickSlot(item2, 0, SlotActionType.PICKUP);
                            clickSlot(45, 0, SlotActionType.PICKUP);
                            clickSlot(item2, 0, SlotActionType.PICKUP);
                        } else {
                            clickSlot(item2, selectedSlot2, SlotActionType.SWAP);
                        }

                        boolean isAccepted;
                        try {
                            isAccepted = mc.interactionManager.interactItem(mc.player, offhandFirework ? Hand.OFF_HAND : Hand.MAIN_HAND).isAccepted();
                        } finally {
                            clickSlot(item2, selectedSlot2, SlotActionType.SWAP);
                        }

                        return isAccepted;
                    }
                }
            }
        } else {
            return false;
        }
    }

    public static boolean useRocket(boolean offhandFirework) {
        return useRocket(offhandFirework, false);
    }
}
