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

    public void stop(MinecraftClient client) {
        if (this.holding) {
            this.holding = false;
            client.options.useKey.setPressed(false);
        }
    }

    public boolean tick(MinecraftClient client, ClientPlayerEntity player, Supplies supplies, boolean var4) {
        this.intValue++;
        if (!this.holding) {
            if (!var4 || this.intValue < this.intValue3 || !this.can(player, supplies) || client.currentScreen != null) {
                return false;
            } else if (supplies.trident >= 9) {
                InventoryActions.toHotbar(client, player, supplies.trident, supplies.hotbarRoom(player));
                this.intValue3 = this.intValue + 6;
                return false;
            } else if (player.getInventory().getSelectedSlot() != supplies.trident) {
                InventoryActions.select(player, supplies.trident);
                return true;
            } else {
                this.holding = true;
                this.intValue2 = 0;
                client.options.useKey.setPressed(true);
                return true;
            }
        } else {
            this.intValue2++;
            boolean flag = player.isUsingItem() && player.getActiveItem().isOf(Items.TRIDENT);
            if (!flag && this.intValue2 > 4) {
                this.stop(client);
                this.intValue3 = this.intValue + 24;
                return true;
            } else if (this.intValue2 >= 13 && player.isTouchingWaterOrRain()) {
                this.stop(client);
                this.intValue3 = this.intValue + 24;
                return true;
            } else if (this.intValue2 > 80) {
                this.stop(client);
                this.intValue3 = this.intValue + 80;
                return false;
            } else {
                client.options.useKey.setPressed(true);
                return true;
            }
        }
    }

    public boolean holding() {
        return this.holding;
    }

    public boolean can(ClientPlayerEntity player, Supplies supplies) {
        return supplies.trident != -1 && supplies.riptide > 0 && player.isTouchingWaterOrRain() && !player.hasVehicle();
    }
}
