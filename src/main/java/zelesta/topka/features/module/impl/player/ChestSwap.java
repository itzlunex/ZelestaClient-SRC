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

    private boolean isChestplate(ItemStack stack) {
        EquippableComponent equippableComponent = (EquippableComponent)stack.get(DataComponentTypes.EQUIPPABLE);
        return equippableComponent != null && equippableComponent.slot() == EquipmentSlot.CHEST && !stack.isOf(Items.ELYTRA);
    }

    private int findBestChestplate() {
        int i = -1;
        float f = 0.0F;

        for (int j = 0; j < 36; j++) {
            ItemStack stack = mc.player.getInventory().getStack(j);
            if (this.isChestplate(stack)) {
                float f1 = (float)(stack.getMaxDamage() - stack.getDamage());
                if (f1 > f) {
                    f = f1;
                    i = j;
                }
            }
        }

        return i;
    }

    private void swapChest() {
        if (mc.player != null && mc.world != null && mc.interactionManager != null) {
            ItemStack equippedStack = mc.player.getEquippedStack(EquipmentSlot.CHEST);
            if (this.mode.is("Elytra")) {
                if (!equippedStack.isOf(Items.ELYTRA)) {
                    ArmorSwapUtil.equipChest(Items.ELYTRA);
                }
            } else if (!this.mode.is("Chestplate")) {
                if (equippedStack.isOf(Items.ELYTRA)) {
                    int bestChestplate = this.findBestChestplate();
                    if (bestChestplate != -1) {
                        ArmorSwapUtil.swapIntoArmorHandler(bestChestplate < 9 ? bestChestplate + 36 : bestChestplate, 6);
                    }
                } else {
                    ArmorSwapUtil.equipChest(Items.ELYTRA);
                }
            } else if (equippedStack.isOf(Items.ELYTRA) || equippedStack.isEmpty() || !this.isChestplate(equippedStack)) {
                int bestChestplate = this.findBestChestplate();
                if (bestChestplate != -1) {
                    ArmorSwapUtil.swapIntoArmorHandler(bestChestplate < 9 ? bestChestplate + 36 : bestChestplate, 6);
                }
            }
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.swapChest();
        this.setEnabled(false);
    }
}
