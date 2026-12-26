package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.AttackEvent;
import zelesta.topka.other.utils.other.CooldownTimer;

@ModuleInfo(
    name = "Shield Breaker",
    category = Category.COMBAT,
    desc = "Breaks enemy shields"
)
@Environment(EnvType.CLIENT)
public class ShieldBreaker extends Module {
    private final BooleanSetting onlyWhileBlocking = new BooleanSetting(this, "Only while blocking", true);
    private final BooleanSetting searchInventory = new BooleanSetting(this, "Search inventory", true);
    private final BooleanSetting swapBack = new BooleanSetting(this, "Swap back", true);
    private final NumberSetting delay = new NumberSetting(this, "Delay", 300.0F, 0.0F, 1000.0F, 25.0F);
    private final CooldownTimer cooldownTimer = new CooldownTimer();
    private int intValue = -1;
    private int intValue2 = -1;
    private int intValue3 = -1;

    public static ShieldBreaker get() {
        return Modules.get(ShieldBreaker.class);
    }

    private void priv_vdu(AttackEvent var1, int var2, PlayerEntity var3, boolean var4) {
        this.cooldownTimer.reset();
        int i = mc.player.getInventory().getSelectedSlot();
        if (var4) {
            int j = var2 < 9 ? 36 + var2 : var2;
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, j, i, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
            this.intValue2 = j;
            this.intValue3 = i;
        } else {
            mc.player.getInventory().setSelectedSlot(var2);
            mc.interactionManager.syncSelectedSlot();
            this.intValue = i;
        }

        mc.interactionManager.attackEntity(mc.player, var3);
        mc.player.swingHand(Hand.MAIN_HAND);
        var1.cancel();
        if (this.swapBack.getValue()) {
            if (var4) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.intValue2, this.intValue3, SlotActionType.SWAP, mc.player);
                this.intValue2 = -1;
                this.intValue3 = -1;
            } else {
                mc.player.getInventory().setSelectedSlot(this.intValue);
                mc.interactionManager.syncSelectedSlot();
                this.intValue = -1;
            }
        }
    }

    private int priv_udu(int var1) {
        for (int i = 0; i < var1; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                return i;
            }
        }

        return -1;
    }

    @Subscribe
    public void onAttack(AttackEvent var1) {
        if (mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && this.cooldownTimer.finished((double)this.delay.getValue().longValue())
            && var1.getTarget() instanceof PlayerEntity playerentity
            && playerentity.isAlive()
            && (!this.onlyWhileBlocking.getValue() || playerentity.isBlocking())) {
            boolean flag1 = playerentity.getOffHandStack().isOf(Items.SHIELD);
            boolean flag = playerentity.getMainHandStack().isOf(Items.SHIELD);
            if ((flag1 || flag) && !(mc.player.getMainHandStack().getItem() instanceof AxeItem)) {
                int i = this.priv_udu(9);
                if (i != -1) {
                    this.priv_vdu(var1, i, playerentity, false);
                } else if (this.searchInventory.getValue()) {
                    int j = this.priv_udu(36);
                    if (j != -1) {
                        this.priv_vdu(var1, j, playerentity, true);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.intValue = -1;
        this.intValue2 = -1;
        this.intValue3 = -1;
    }
}
