package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.utils.other.TimerUtil;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "Auto Soup",
    desc = "Auto mushroom stew",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AutoSoup extends Module {
    private static final int INT_VALUE_20 = 45;
    private final NumberSetting health = new NumberSetting(this, "Health", 19.0F, 1.0F, 20.0F, 0.5F);
    private final NumberSetting delay = new NumberSetting(this, "Delay", 1200.0F, 200.0F, 4000.0F, 50.0F);
    private final TimerUtil timerUtil = new TimerUtil();
    private int selectedSlot4 = -1;

    public static AutoSoup get() {
        return Modules.get(AutoSoup.class);
    }

    private void restoreSlot() {
        if (this.selectedSlot4 != -1 && mc.player != null) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.selectedSlot4));
            this.selectedSlot4 = -1;
        }
    }

    private void moveSoupToHotbar(int soupSlot) {
        int syncId = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(syncId, soupSlot, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(syncId, 45, 0, SlotActionType.PICKUP, mc.player);
        if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
            mc.interactionManager.clickSlot(syncId, soupSlot, 0, SlotActionType.PICKUP, mc.player);
        }

        this.timerUtil.reset();
    }

    private int findSoupSlot() {
        if (mc.player.getOffHandStack().isOf(Items.MUSHROOM_STEW)) {
            return 45;
        } else {
            for (int i = 0; i < 36; i++) {
                ItemStack stack = mc.player.getInventory().getStack(i);
                if (stack.isOf(Items.MUSHROOM_STEW)) {
                    return i < 9 ? i + 36 : i;
                }
            }

            return -1;
        }
    }

    private void eatSoup(int var1) {
        if (this.selectedSlot4 == -1) {
            this.selectedSlot4 = mc.player.getInventory().getSelectedSlot();
        }

        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(var1));
        InventoryUtil.sendSequencedPacket(var0 -> new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, var0, mc.player.getYaw(), mc.player.getPitch()));
        mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.DROP_ITEM, BlockPos.ORIGIN, Direction.DOWN));
        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.selectedSlot4));
        mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
        this.selectedSlot4 = -1;
        this.timerUtil.reset();
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null
            && mc.world != null
            && mc.player.isAlive()
            && !(mc.player.getHealth() + mc.player.getAbsorptionAmount() > this.health.getValue())
            && this.timerUtil.isReached(this.delay.getValue().longValue())) {
            int soupSlot = this.findSoupSlot();
            if (soupSlot != -1) {
                if (soupSlot == 45) {
                    mc.interactionManager.interactItem(mc.player, Hand.OFF_HAND);
                    mc.player.swingHand(Hand.OFF_HAND);
                    this.timerUtil.reset();
                } else if (soupSlot >= 36) {
                    this.eatSoup(soupSlot - 36);
                } else {
                    this.moveSoupToHotbar(soupSlot);
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.restoreSlot();
    }
}
