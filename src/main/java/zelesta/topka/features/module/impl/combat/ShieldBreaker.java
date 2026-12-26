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
    private final CooldownTimer cooldownTimer8 = new CooldownTimer();
    private int selectedSlot8 = -1;
    private int intValue28 = -1;
    private int selectedSlot9 = -1;

    public static ShieldBreaker get() {
        return Modules.get(ShieldBreaker.class);
    }

    private void breakShield(AttackEvent attackEvent, int axeSlot, PlayerEntity player, boolean var4) {
        this.cooldownTimer8.reset();
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        if (var4) {
            int j = axeSlot < 9 ? 36 + axeSlot : axeSlot;
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, j, selectedSlot, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
            this.intValue28 = j;
            this.selectedSlot9 = selectedSlot;
        } else {
            mc.player.getInventory().setSelectedSlot(axeSlot);
            mc.interactionManager.syncSelectedSlot();
            this.selectedSlot8 = selectedSlot;
        }

        mc.interactionManager.attackEntity(mc.player, player);
        mc.player.swingHand(Hand.MAIN_HAND);
        attackEvent.cancel();
        if (this.swapBack.getValue()) {
            if (var4) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.intValue28, this.selectedSlot9, SlotActionType.SWAP, mc.player);
                this.intValue28 = -1;
                this.selectedSlot9 = -1;
            } else {
                mc.player.getInventory().setSelectedSlot(this.selectedSlot8);
                mc.interactionManager.syncSelectedSlot();
                this.selectedSlot8 = -1;
            }
        }
    }

    private int findAxeSlot(int var1) {
        for (int i = 0; i < var1; i++) {
            if (mc.player.getInventory().getStack(i).getItem() instanceof AxeItem) {
                return i;
            }
        }

        return -1;
    }

    @Subscribe
    public void onAttack(AttackEvent attackEvent) {
        if (mc.player != null
            && mc.world != null
            && mc.interactionManager != null
            && this.cooldownTimer8.finished((double)this.delay.getValue().longValue())
            && attackEvent.getTarget() instanceof PlayerEntity player
            && player.isAlive()
            && (!this.onlyWhileBlocking.getValue() || player.isBlocking())) {
            boolean isOf = player.getOffHandStack().isOf(Items.SHIELD);
            boolean isOf2 = player.getMainHandStack().isOf(Items.SHIELD);
            if ((isOf || isOf2) && !(mc.player.getMainHandStack().getItem() instanceof AxeItem)) {
                int axeSlot = this.findAxeSlot(9);
                if (axeSlot != -1) {
                    this.breakShield(attackEvent, axeSlot, player, false);
                } else if (this.searchInventory.getValue()) {
                    int axeSlot2 = this.findAxeSlot(36);
                    if (axeSlot2 != -1) {
                        this.breakShield(attackEvent, axeSlot2, player, true);
                    }
                }
            }
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.selectedSlot8 = -1;
        this.intValue28 = -1;
        this.selectedSlot9 = -1;
    }
}
