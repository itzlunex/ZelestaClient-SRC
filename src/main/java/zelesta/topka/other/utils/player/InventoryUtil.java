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

    public static int find(Item var0, boolean var1, boolean var2) {
        int i = -1;
        if (var2) {
            for (int j = 0; j < 36; j++) {
                ItemStack itemstack = mc.player.getInventory().getStack(j);
                if (!itemstack.isEmpty() && itemstack.getItem() == var0 && itemstack.hasEnchantments()) {
                    i = j;
                    break;
                }
            }
        } else {
            for (int k = 0; k < 36; k++) {
                ItemStack itemstack1 = mc.player.getInventory().getStack(k);
                if (!itemstack1.isEmpty() && itemstack1.getItem() == var0 && !itemstack1.hasEnchantments()) {
                    i = k;
                    break;
                }
            }

            if (i == -1 && !var1) {
                for (int l = 0; l < 36; l++) {
                    ItemStack itemstack2 = mc.player.getInventory().getStack(l);
                    if (!itemstack2.isEmpty() && itemstack2.getItem() == var0) {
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

    public static int find(Item var0, boolean var1) {
        return find(var0, var1, false);
    }

    public static int find(Item var0) {
        int i = -1;

        for (int j = 0; j < 36; j++) {
            ItemStack itemstack = mc.player.getInventory().getStack(j);
            if (!itemstack.isEmpty() && itemstack.getItem() == var0) {
                i = j;
                break;
            }
        }

        if (i < 9 && i != -1) {
            i += 36;
        }

        return i;
    }

    public static int getItemInHotBar(Item var0) {
        return IntStream.range(0, 9).filter(var1 -> mc.player.getInventory().getStack(var1).getItem().equals(var0)).findFirst().orElse(-1);
    }

    private static void priv_brb(boolean var0) {
        KeyBinding[] akeybinding = new KeyBinding[]{
            mc.options.forwardKey,
            mc.options.backKey,
            mc.options.leftKey,
            mc.options.rightKey,
            mc.options.jumpKey,
            mc.options.sprintKey
        };
        long i = mc.getWindow().getHandle();

        for (KeyBinding keybinding : akeybinding) {
            boolean flag = var0 && InputUtil.isKeyPressed(mc.getWindow(), keybinding.getDefaultKey().getCode());
            keybinding.setPressed(flag);
        }
    }

    public static boolean doesHotbarHaveItem(Item var0) {
        if (mc.player == null) {
            return false;
        } else {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).getItem() == var0) {
                    return true;
                }
            }

            return false;
        }
    }

    public static void addTaskWithLock(Runnable var0, long var1) {
        if (mc.player != null) {
            priv_brb(false);
            new Thread(() -> {
                try {
                    Thread.sleep(30L);
                    mc.execute(() -> {
                        if (var0 != null) {
                            var0.run();
                        }
                    });
                    Thread.sleep(var1);
                    mc.execute(() -> priv_brb(true));
                } catch (InterruptedException var4) {
                    var4.printStackTrace();
                    mc.execute(() -> priv_brb(true));
                }
            }).start();
        }
    }

    public static void inventorySwapClick(Item var0, boolean var1) {
        if (mc.player != null && mc.interactionManager != null) {
            int i = getItemIndex(var0);
            if (i != -1) {
                int j = mc.player.getInventory().getSelectedSlot();
                if (i < 9) {
                    if (i != j) {
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                    }

                    mc.player.networkHandler.sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, mc.player.getYaw(), mc.player.getPitch()));
                    if (i != j) {
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(j));
                    }
                } else {
                    mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i, j, SlotActionType.SWAP, mc.player);
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(j));
                    mc.player.networkHandler.sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, mc.player.getYaw(), mc.player.getPitch()));
                    mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(j));
                    mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i, j, SlotActionType.SWAP, mc.player);
                }
            }
        }
    }

    public static int getItemIndex(Item var0) {
        if (mc.player == null) {
            return -1;
        } else {
            for (int i = 0; i < mc.player.getInventory().size(); i++) {
                if (mc.player.getInventory().getStack(i).getItem() == var0) {
                    return i;
                }
            }

            return -1;
        }
    }

    public static void sendSequencedPacket(SequencedPacketCreator var0) {
        mc.interactionManager.sendSequencedPacket(mc.world, var0);
    }

    public static void interactItem(Hand var0) {
        mc.player.swingHand(Hand.MAIN_HAND);
        sendSequencedPacket(var1 -> new PlayerInteractItemC2SPacket(var0, var1, mc.player.getYaw(), mc.player.getPitch()));
    }
}
