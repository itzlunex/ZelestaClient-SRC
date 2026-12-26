package zelesta.topka.features.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import zelesta.engine.PreLaunch;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Disabler",
    desc = "Riptide trident disabler for Grim, works in water or rain",
    category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Disabler extends Module {
    private static volatile boolean nativeModuleGate = true;

    public static Disabler get() {
        return Modules.get(Disabler.class);
    }

    private int priv_jfc(ItemStack var1) {
        int i;
        if (var1.contains(DataComponentTypes.ENCHANTMENTS)) {
            i = mc.world
                .getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT)
                .getEntry(Enchantments.RIPTIDE.getValue())
                .map(var1xx -> EnchantmentHelper.getLevel(var1xx, var1))
                .orElse(0);
        } else {
            i = 0;
        }

        return i;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (nativeModuleGate
            && mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && !mc.player.isUsingItem()
            && !mc.interactionManager.isBreakingBlock()
            && mc.player.isTouchingWaterOrRain()) {
            int i = 0;

            int j;
            while (true) {
                if (i >= 9) {
                    j = -1;
                    break;
                }

                ItemStack itemstack = mc.player.getInventory().getStack(i);
                if (itemstack.getItem() instanceof TridentItem && this.priv_jfc(itemstack) > 0) {
                    j = i;
                    break;
                }

                i++;
            }

            if (j != -1) {
                int k = mc.player.getInventory().getSelectedSlot();
                boolean flag;
                if (k == j) {
                    flag = false;
                } else {
                    flag = true;
                }

                if (flag) {
                    mc.player.getInventory().setSelectedSlot(j);
                    mc.interactionManager.syncSelectedSlot();
                }

                InventoryUtil.sendSequencedPacket(
                    var0 -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var0, mc.player.getYaw(), mc.player.getPitch())
                );
                mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
                if (flag) {
                    mc.player.getInventory().setSelectedSlot(k);
                    mc.interactionManager.syncSelectedSlot();
                }
            }
        }
    }

    static {
        PreLaunch.confirmNativeTrust(Disabler.class);
    }
}
