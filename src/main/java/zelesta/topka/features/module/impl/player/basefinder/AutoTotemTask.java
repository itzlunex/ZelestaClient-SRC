package zelesta.topka.features.module.impl.player.basefinder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

@Environment(EnvType.CLIENT)
public final class AutoTotemTask {
    private static final int INT_VALUE = 13;
    private static final int INT_VALUE_2 = 24;
    private static final int INT_VALUE_3 = 80;
    private static final int INT_VALUE_4 = 4;
    private boolean holding;
    private int intValue;
    private int intValue2;
    private int intValue3;

    public void stop(MinecraftClient var1) {
        if (this.holding) {
            this.holding = false;
            var1.options.useKey.setPressed(false);
        }
    }

    public boolean tick(MinecraftClient var1, ClientPlayerEntity var2, Supplies var3, boolean var4) {
        this.intValue++;
        if (!this.holding) {
            if (!var4 || this.intValue < this.intValue3 || !this.can(var2, var3) || var1.currentScreen != null) {
                return false;
            } else if (var3.trident >= 9) {
                InventoryActions.toHotbar(var1, var2, var3.trident, var3.hotbarRoom(var2));
                this.intValue3 = this.intValue + 6;
                return false;
            } else if (var2.getInventory().getSelectedSlot() != var3.trident) {
                InventoryActions.select(var2, var3.trident);
                return true;
            } else {
                this.holding = true;
                this.intValue2 = 0;
                var1.options.useKey.setPressed(true);
                return true;
            }
        } else {
            this.intValue2++;
            boolean flag = var2.isUsingItem() && var2.getActiveItem().isOf(Items.TRIDENT);
            if (!flag && this.intValue2 > 4) {
                this.stop(var1);
                this.intValue3 = this.intValue + 24;
                return true;
            } else if (this.intValue2 >= 13 && var2.isTouchingWaterOrRain()) {
                this.stop(var1);
                this.intValue3 = this.intValue + 24;
                return true;
            } else if (this.intValue2 > 80) {
                this.stop(var1);
                this.intValue3 = this.intValue + 80;
                return false;
            } else {
                var1.options.useKey.setPressed(true);
                return true;
            }
        }
    }

    public boolean holding() {
        return this.holding;
    }

    public boolean can(ClientPlayerEntity var1, Supplies var2) {
        return var2.trident != -1 && var2.riptide > 0 && var1.isTouchingWaterOrRain() && !var1.hasVehicle();
    }
}
