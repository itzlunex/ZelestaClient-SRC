package zelesta.topka.features.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.DataComponentTypes;
import zelesta.topka.features.module.api.Category;
import zelesta.topka.features.module.api.Module;
import zelesta.topka.features.module.api.ModuleInfo;
import zelesta.topka.features.module.api.Modules;
import zelesta.topka.features.module.api.settings.impl.ModeSetting;
import zelesta.topka.other.utils.player.ArmorSwapUtil;

@ModuleInfo(
    name = "Chest Swap",
    desc = "Swaps elytra and chestplate",
    category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class ChestSwap extends Module {
    private final ModeSetting mode = new ModeSetting(this, "Mode", "Swap", "Elytra", "Chestplate");

    public static ChestSwap get() {
        return Modules.get(ChestSwap.class);
    }

    private boolean priv_sgk(ItemStack var1) {
        EquippableComponent equippablecomponent = (EquippableComponent)var1.get(DataComponentTypes.EQUIPPABLE);
        return equippablecomponent != null && equippablecomponent.slot() == EquipmentSlot.CHEST && !var1.isOf(Items.ELYTRA);
    }

    private int priv_xgk() {
        int i = -1;
        float f = 0.0F;

        for (int j = 0; j < 36; j++) {
            ItemStack itemstack = mc.player.getInventory().getStack(j);
            if (this.priv_sgk(itemstack)) {
                float f1 = (float)(itemstack.getMaxDamage() - itemstack.getDamage());
                if (f1 > f) {
                    f = f1;
                    i = j;
                }
            }
        }

        return i;
    }

    private void priv_zgk() {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            ItemStack itemstack = mc.player.getEquippedStack(EquipmentSlot.CHEST);
            if (this.mode.is("Elytra")) {
                if (!itemstack.isOf(Items.ELYTRA)) {
                    ArmorSwapUtil.equipChest(Items.ELYTRA);
                }
            } else if (!this.mode.is("Chestplate")) {
                if (itemstack.isOf(Items.ELYTRA)) {
                    int j = this.priv_xgk();
                    if (j != -1) {
                        ArmorSwapUtil.swapIntoArmorHandler(j < 9 ? j + 36 : j, 6);
                    }
                } else {
                    ArmorSwapUtil.equipChest(Items.ELYTRA);
                }
            } else if (itemstack.isOf(Items.ELYTRA) || itemstack.isEmpty() || !this.priv_sgk(itemstack)) {
                int i = this.priv_xgk();
                if (i != -1) {
                    ArmorSwapUtil.swapIntoArmorHandler(i < 9 ? i + 36 : i, 6);
                }
            }
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.priv_zgk();
        this.setEnabled(false);
    }
}
