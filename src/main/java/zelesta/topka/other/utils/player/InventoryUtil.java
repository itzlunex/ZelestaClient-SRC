package zelesta.topka.other.utils.player;

import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.network.SequencedPacketCreator;
import zelesta.topka.other.utils.IMinecraft;

@Environment(EnvType.CLIENT)
public final class InventoryUtil implements IMinecraft {
    private InventoryUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static int find(Item item, boolean var1, boolean var2) {
        int i = -1;
        if (var2) {
            for (int j = 0; j < 36; j++) {
                ItemStack stack = mc.player.getInventory().getStack(j);
                if (!stack.isEmpty() && stack.getItem() == item && stack.hasEnchantments()) {
                    i = j;
                    break;
                }
            }
        } else {
            for (int k = 0; k < 36; k++) {
                ItemStack stack = mc.player.getInventory().getStack(k);
                if (!stack.isEmpty() && stack.getItem() == item && !stack.hasEnchantments()) {
                    i = k;
                    break;
                }
            }

            if (i == -1 && !var1) {
                for (int l = 0; l < 36; l++) {
                    ItemStack stack = mc.player.getInventory().getStack(l);
                    if (!stack.isEmpty() && stack.getItem() == item) {
                        i = l;
                        break;
                    }
                }
            }
        }

        if (i < 9 && i != -1) {
            i += 36;
        }

        return i;
    }

    public static int find(Item item, boolean var1) {
        return find(item, var1, false);
    }

    public static int find(Item windCharge) {
        int i = -1;

        for (int j = 0; j < 36; j++) {
            ItemStack stack = mc.player.getInventory().getStack(j);
            if (!stack.isEmpty() && stack.getItem() == windCharge) {
                i = j;
                break;
            }
        }

        if (i < 9 && i != -1) {
            i += 36;
        }

        return i;
    }

    public static int getItemInHotBar(Item item) {
        return IntStream.range(0, 9).filter(var1 -> mc.player.getInventory().getStack(var1).getItem().equals(item)).findFirst().orElse(-1);
    }

    private static void setMovementKeysActive(boolean movementKeysActive) {
        KeyBinding[] keyBindings = new KeyBinding[]{
            mc.options.forwardKey,
            mc.options.backKey,
            mc.options.leftKey,
            mc.options.rightKey,
            mc.options.jumpKey,
            mc.options.sprintKey
        };
        long handle = mc.getWindow().getHandle();

        for (KeyBinding keyBinding : keyBindings) {
            boolean flag = movementKeysActive && InputUtil.isKeyPressed(mc.getWindow(), keyBinding.getDefaultKey().getCode());
            keyBinding.setPressed(flag);
        }
    }

    public static boolean doesHotbarHaveItem(Item item) {
        if (mc.player == null) {
            return false;
        } else {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).getItem() == item) {
                    return true;
                }
            }

            return false;
        }
    }

    public static void addTaskWithLock(Runnable action, long var1) {
        if (mc.player != null) {
            setMovementKeysActive(false);
            new Thread(() -> {
                try {
                    Thread.sleep(30L);
                    mc.execute(() -> {
                        if (action != null) {
                            action.run();
                        }
                    });
                    Thread.sleep(var1);
                    mc.execute(() -> setMovementKeysActive(true));
                } catch (InterruptedException interruptedException) {
                    interruptedException.printStackTrace();
                    mc.execute(() -> setMovementKeysActive(true));
                }
            }).start();
        }
    }

    public static void inventorySwapClick(Item windCharge, boolean var1) {
        if (mc.player != null && mc.interactionManager != null) {
            int itemIndex = getItemIndex(windCharge);
            if (itemIndex != -1) {
                int selectedSlot = mc.player.getInventory().getSelectedSlot();
                if (itemIndex < 9) {
                    if (itemIndex != selectedSlot) {
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(itemIndex));
                    }

                    mc.player.networkHandler.sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, mc.player.getYaw(), mc.player.getPitch()));
                    if (itemIndex != selectedSlot) {
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
                    }
                } else {
                    mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, itemIndex, selectedSlot, SlotActionType.SWAP, mc.player);
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
                    mc.player.networkHandler.sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, mc.player.getYaw(), mc.player.getPitch()));
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(selectedSlot));
                    mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, itemIndex, selectedSlot, SlotActionType.SWAP, mc.player);
                }
            }
        }
    }

    public static int getItemIndex(Item windCharge) {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < mc.player.getInventory().size(); i++) {
                if (mc.player.getInventory().getStack(i).getItem() == windCharge) {
                    return i;
                }
            }

            return -1;
        }
    }

    public static void sendSequencedPacket(SequencedPacketCreator sequencedPacketCreator) {
        mc.interactionManager.sendSequencedPacket(mc.world, sequencedPacketCreator);
    }

    public static void interactItem(Hand mainHand) {
        mc.player.swingHand(Hand.MAIN_HAND);
        sendSequencedPacket(var1 -> new PlayerInteractItemC2SPacket(mainHand, var1, mc.player.getYaw(), mc.player.getPitch()));
    }
}
