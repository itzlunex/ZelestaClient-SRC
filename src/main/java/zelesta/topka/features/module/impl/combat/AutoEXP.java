package zelesta.topka.features.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.BooleanSetting;
import zelesta.topka.features.module.api.settings.impl.NumberSetting;
import zelesta.topka.other.event.Subscribe;
import zelesta.topka.other.manager.event_impl.UpdateEvent;
import zelesta.topka.other.manager.rotation.Rotation;
import zelesta.topka.other.manager.rotation.RotationComponent;

@ModuleInfo(
    name = "Auto EXP",
    desc = "Auto-repairs armor XP",
    category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AutoEXP extends Module {
    public final NumberSetting durabilityThreshold = new NumberSetting(this, "Durability %", 80.0F, 10.0F, 100.0F, 1.0F);
    public final NumberSetting delay = new NumberSetting(this, "Delay ticks", 1.0F, 0.0F, 5.0F, 1.0F);
    public final BooleanSetting onlyGround = new BooleanSetting(this, "Only on ground", false);
    public final BooleanSetting silentRotate = new BooleanSetting(this, "Rotate", true);
    private int delay2;

    public static AutoEXP get() {
        return Modules.get(AutoEXP.class);
    }

    private boolean needsRepair() {
        EquipmentSlot[] equipmentSlots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

        for (EquipmentSlot equipmentSlot : equipmentSlots) {
            ItemStack equippedStack = mc.player.getEquippedStack(equipmentSlot);
            if (equippedStack != null && !equippedStack.isEmpty() && equippedStack.isDamageable()) {
                float f = (1.0F - (float)equippedStack.getDamage() / (float)equippedStack.getMaxDamage()) * 100.0F;
                if (f < this.durabilityThreshold.getValue()) {
                    return true;
                }
            }
        }

        return false;
    }

    private void throwBottle(int bottleSlot) {
        Hand hand = bottleSlot == 40 ? Hand.OFF_HAND : Hand.MAIN_HAND;
        int selectedSlot = mc.player.getInventory().getSelectedSlot();
        boolean flag = hand == Hand.MAIN_HAND && selectedSlot != bottleSlot;
        if (flag) {
            mc.player.getInventory().setSelectedSlot(bottleSlot);
            mc.interactionManager.syncSelectedSlot();
        }

        mc.interactionManager.interactItem(mc.player, hand);
        if (flag) {
            mc.player.getInventory().setSelectedSlot(selectedSlot);
            mc.interactionManager.syncSelectedSlot();
        }
    }

    private int findBottleSlot() {
        if (mc.player.getOffHandStack().isOf(Items.EXPERIENCE_BOTTLE)) {
            return 40;
        } else {
            for (int i = 0; i < 9; i++) {
                if (mc.player.getInventory().getStack(i).isOf(Items.EXPERIENCE_BOTTLE)) {
                    return i;
                }
            }

            for (int j = 9; j < 36; j++) {
                if (mc.player.getInventory().getStack(j).isOf(Items.EXPERIENCE_BOTTLE)) {
                    return j;
                }
            }

            return -1;
        }
    }

    @Subscribe
    public void onUpdate(UpdateEvent updateEvent) {
        if (mc.player != null && mc.world != null && mc.interactionManager != null && (!this.onlyGround.getValue() || mc.player.isOnGround())) {
            if (this.delay2 > 0) {
                this.delay2--;
            } else if (this.needsRepair()) {
                int bottleSlot = this.findBottleSlot();
                if (bottleSlot != -1) {
                    if (bottleSlot >= 9 && bottleSlot < 36) {
                        int selectedSlot = mc.player.getInventory().getSelectedSlot();
                        int syncId = mc.player.playerScreenHandler.syncId;
                        mc.interactionManager.clickSlot(syncId, bottleSlot, selectedSlot, SlotActionType.SWAP, mc.player);
                        bottleSlot = selectedSlot;
                    }

                    if (this.silentRotate.getValue()) {
                        RotationComponent.update(new Rotation(mc.player.getYaw(), 90.0F), 360.0F, 360.0F, 5, 4);
                    }

                    this.throwBottle(bottleSlot);
                    this.delay2 = this.delay.getValue().intValue();
                }
            }
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.delay2 = 0;
    }
}
