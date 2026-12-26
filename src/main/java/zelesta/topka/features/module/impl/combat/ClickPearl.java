package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BindSetting;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.KeyEvent;
import zelesta.topka.other.utils.player.InventoryUtil;

@ModuleInfo(
    name = "ClickPearl",
    desc = "Quick keybind pearl",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class ClickPearl extends Module {
    public final BindSetting throwBind = new BindSetting(this, "Throw key", -1);
    public final ModeSetting mode = new ModeSetting(this, "Mode", "HvH", "Legit");

    public static ClickPearl get() {
        return Modules.get(ClickPearl.class);
    }

    public void throwPearl() {
        if (mc.player != null && mc.world != null) {
            if (this.mode.is("Legit")) {
                this.priv_mdf();
            } else {
                InventoryUtil.inventorySwapClick(Items.ENDER_PEARL, true);
            }
        }
    }

    private void priv_mdf() {
        int i = InventoryUtil.getItemInHotBar(Items.ENDER_PEARL);
        if (i == -1) {
            int l = InventoryUtil.getItemIndex(Items.ENDER_PEARL);
            if (l != -1) {
                int i1 = mc.player.getInventory().getSelectedSlot();
                int k = l < 9 ? l + 36 : l;
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, k, i1, SlotActionType.SWAP, mc.player);
                mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                mc.player.swingHand(Hand.MAIN_HAND);
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, k, i1, SlotActionType.SWAP, mc.player);
                mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
            }
        } else {
            int j = mc.player.getInventory().getSelectedSlot();
            boolean flag = j != i;
            if (flag) {
                mc.player.getInventory().setSelectedSlot(i);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
            }

            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.player.swingHand(Hand.MAIN_HAND);
            if (flag) {
                mc.player.getInventory().setSelectedSlot(j);
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(j));
            }
        }
    }

    @Subscribe
    public void onKey(KeyEvent var1) {
        if (mc.player != null && mc.world != null && mc.currentScreen == null && this.throwBind.get() > 0 && var1.getKey() == this.throwBind.get()) {
            this.throwPearl();
        }
    }
}
