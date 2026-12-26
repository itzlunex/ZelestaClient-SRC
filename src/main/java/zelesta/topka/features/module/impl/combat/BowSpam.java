package zelesta.topka.features.module.impl.combat;

import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;

@ModuleInfo(
    name = "Bow Spam",
    desc = "Fast bow & crossbow",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class BowSpam extends Module {
    private final NumberSetting charge = new NumberSetting(this, "Charge", 5.0F, 4.0F, 20.0F, 1.0F);
    private final NumberSetting jitter = new NumberSetting(this, "Jitter", 0.0F, 0.0F, 5.0F, 1.0F);
    private final BooleanSetting packetShoot = new BooleanSetting(this, "Packet shoot", false);
    private final BooleanSetting whenHoldingRightClick = new BooleanSetting(this, "When holding right click", false);
    private final BooleanSetting spamCrossbows = new BooleanSetting(this, "Spam crossbows", true);
    private final NumberSetting crossbowDelay = new NumberSetting(this, "Crossbow delay", 10.0F, 0.0F, 20.0F, 1.0F).setVisible(this.spamCrossbows::getValue);
    private final BooleanSetting searchInventory = new BooleanSetting(this, "Search inventory", true).setVisible(this.spamCrossbows::getValue);
    private boolean flag;
    private boolean flag2;
    private int intValue;

    public static BowSpam get() {
        return Modules.get(BowSpam.class);
    }

    private void priv_wdf(int var1, int var2) {
        int i = mc.player.playerScreenHandler.syncId;
        mc.interactionManager.clickSlot(i, var1 < 9 ? var1 + 36 : var1, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(i, var2 + 36, 0, SlotActionType.PICKUP, mc.player);
        if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
            mc.interactionManager.clickSlot(i, var1 < 9 ? var1 + 36 : var1, 0, SlotActionType.PICKUP, mc.player);
        }
    }

    private int priv_gdf() {
        for (int i = 0; i < 9; i++) {
            if (this.priv_fdf(mc.player.getInventory().getStack(i))) {
                return i;
            }
        }

        if (this.priv_fdf(mc.player.getOffHandStack())) {
            return 40;
        } else if (!this.searchInventory.getValue()) {
            return -1;
        } else {
            for (int k = 9; k < 36; k++) {
                if (this.priv_fdf(mc.player.getInventory().getStack(k))) {
                    int j = this.priv_pdf();
                    if (j == -1) {
                        return -1;
                    }

                    this.priv_wdf(k, j);
                    return j;
                }
            }

            return -1;
        }
    }

    private boolean priv_ldf() {
        for (int i = 0; i < 41; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof ArrowItem) {
                return true;
            }
        }

        return false;
    }

    private boolean priv_fdf(ItemStack var1) {
        return var1.isOf(Items.CROSSBOW) && CrossbowItem.isCharged(var1);
    }

    private int priv_pdf() {
        for (int i = 0; i < 9; i++) {
            ItemStack itemstack = mc.player.getInventory().getStack(i);
            if (itemstack.isEmpty() || itemstack.isOf(Items.CROSSBOW) || itemstack.getItem() instanceof ArrowItem) {
                return i;
            }
        }

        return -1;
    }

    @Subscribe
    public void onUpdate(UpdateEvent var1) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            if (this.spamCrossbows.getValue()) {
                int i = this.priv_gdf();
                if (i != -1) {
                    if ((float)this.intValue >= this.crossbowDelay.getValue()) {
                        int l = mc.player.getInventory().getSelectedSlot();
                        boolean flag1 = l != i;
                        if (flag1) {
                            mc.player.getInventory().setSelectedSlot(i);
                            mc.interactionManager.syncSelectedSlot();
                        }

                        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                        if (flag1) {
                            mc.player.getInventory().setSelectedSlot(l);
                            mc.interactionManager.syncSelectedSlot();
                        }

                        this.intValue = 0;
                    } else {
                        this.intValue++;
                    }

                    return;
                }
            }

            if (mc.player.isCreative() || this.priv_ldf()) {
                if (!this.whenHoldingRightClick.getValue() || mc.options.useKey.isPressed()) {
                    boolean flagx = mc.player.getMainHandStack().isOf(Items.BOW)
                        || mc.player.getOffHandStack().isOf(Items.BOW);
                    if (!flagx && this.flag) {
                        mc.options.useKey.setPressed(false);
                    }

                    this.flag = flagx;
                    if (!flagx) {
                        return;
                    }

                    int j = this.jitter.getValue().intValue();
                    int k = this.charge.getValue().intValue() + ThreadLocalRandom.current().nextInt(-j, j + 1);
                    if (this.packetShoot.getValue()) {
                        if (mc.player.isUsingItem() && mc.player.getItemUseTime() >= k) {
                            mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, Direction.DOWN));
                            mc.player
                                .networkHandler
                                .sendPacket(new PlayerInteractItemC2SPacket(Hand.MAIN_HAND, 0, mc.player.getYaw(), mc.player.getPitch()));
                            mc.player.stopUsingItem();
                        }
                    } else if (mc.player.getItemUseTime() >= k) {
                        mc.options.useKey.setPressed(false);
                        mc.interactionManager.stopUsingItem(mc.player);
                    } else {
                        mc.options.useKey.setPressed(true);
                    }

                    this.flag2 = mc.options.useKey.isPressed();
                } else if (this.flag2) {
                    mc.options.useKey.setPressed(false);
                    this.flag2 = false;
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        if (mc.player != null) {
            mc.options.useKey.setPressed(false);
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.flag = false;
        this.flag2 = false;
        this.intValue = 0;
    }
}
