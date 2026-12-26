package zelesta.mixins;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.engine.Client;
import zelesta.topka.other.inventorypreset.InventoryPresetManager;
import zelesta.topka.other.screen.InputOverlay;

@Environment(EnvType.CLIENT)
@Mixin({Element.class})
public interface ElementAccessor {
    @Inject(
        method = {"mouseScrolled"},
        at = {@At("HEAD")},
        cancellable = true
    )
    default void zelesta$dialogMouseScrolled(double var1, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> cir) {
        if (InputOverlay.isActive()) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
        method = {"keyPressed"},
        at = {@At("HEAD")},
        cancellable = true
    )
    default void zelesta$dialogKeyPressed(KeyInput keyInput, CallbackInfoReturnable<Boolean> cir) {
        if (InputOverlay.isActive()) {
            if (keyInput.key() == 256) {
                InputOverlay.onEsc();
            }

            cir.setReturnValue(true);
        }
    }

    @Inject(
        method = {"mouseReleased"},
        at = {@At("HEAD")},
        cancellable = true
    )
    default void zelesta$dropAllMouseReleased(Click click, CallbackInfoReturnable<Boolean> cir) {
        if ((Object)this instanceof InventoryScreen && click.button() == 0) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null && client.interactionManager != null) {
                HandledScreenAccessor handledScreenAccessor = (HandledScreenAccessor)(Object)this;
                int i = handledScreenAccessor.getScreenX() + 3;
                int j = handledScreenAccessor.getScreenY() - 15;
                if (!(click.x() < (double)i)
                    && !(click.x() > (double)(i + 52))
                    && !(click.y() < (double)j)
                    && !(click.y() > (double)(j + 12))) {
                    int syncId = client.player.currentScreenHandler.syncId;
                    int slotCount = client.player.currentScreenHandler.slots.size();

                    for (int i1 = 0; i1 < slotCount; i1++) {
                        if (((Slot)client.player.currentScreenHandler.slots.get(i1)).hasStack()) {
                            client.interactionManager.clickSlot(syncId, i1, 1, SlotActionType.THROW, client.player);
                        }
                    }

                    cir.setReturnValue(true);
                }
            }
        }
    }

    @Inject(
        method = {"mouseClicked"},
        at = {@At("HEAD")},
        cancellable = true
    )
    default void zelesta$clickPresetUi(Click click, boolean var2, CallbackInfoReturnable<Boolean> cir) {
        if ((Object)this instanceof InventoryScreen && MinecraftClient.getInstance() != null && click.button() == 0 && Client.get() != null) {
            InventoryPresetManager inventoryPresetManager = Client.get().inventoryPresetManager();
            if (inventoryPresetManager != null && !inventoryPresetManager.activePreset().isEmpty()) {
                HandledScreenAccessor handledScreenAccessor = (HandledScreenAccessor)(Object)this;
                int screenX = handledScreenAccessor.getScreenX();
                int screenY = handledScreenAccessor.getScreenY();
                double d0 = click.x();
                double d1 = click.y();
                java.util.Map missingItems = inventoryPresetManager.missingItems();
                ArrayList list = new ArrayList(missingItems.values());
                int k = Math.min(8, Math.max(1, list.size()));
                int l = inventoryPresetManager.missingScroll(list.size(), k);
                int i1 = screenX + 182;
                int j1 = screenY + 8;
                byte b0 = 118;
                byte b1 = 21;
                int k1 = j1 + 25;

                for (int l1 = l; l1 < Math.min(list.size(), l + k); l1++) {
                    InventoryPresetManager.MissingItem missingItem = (InventoryPresetManager.MissingItem)list.get(l1);
                    if (zelesta$inside(d0, d1, i1 + 4, k1, b0 - 8, b1 - 2)) {
                        inventoryPresetManager.searchAuction(missingItem);
                        cir.setReturnValue(true);
                        return;
                    }

                    k1 += b1;
                }

                if (missingItems.isEmpty()) {
                    k1 += b1;
                }

                int i2 = 31 + k * b1 + 27;
                int j2 = j1 + i2 - 23;
                if (zelesta$inside(d0, d1, i1 + 5, j2, b0 - 10, 18)) {
                    if (inventoryPresetManager.isArranging()) {
                        inventoryPresetManager.cancelArrange(true);
                    } else {
                        inventoryPresetManager.startArrange();
                    }

                    cir.setReturnValue(true);
                }
            }
        }
    }

    @Inject(
        method = {"mouseScrolled"},
        at = {@At("HEAD")},
        cancellable = true
    )
    default void zelesta$scrollPresetMissing(double var1, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> cir) {
        if ((Object)this instanceof InventoryScreen && Client.get() != null) {
            InventoryPresetManager inventoryPresetManager = Client.get().inventoryPresetManager();
            if (inventoryPresetManager != null && !inventoryPresetManager.activePreset().isEmpty()) {
                int missingItemCount = inventoryPresetManager.missingItems().size();
                if (missingItemCount > 8) {
                    HandledScreenAccessor handledScreenAccessor = (HandledScreenAccessor)(Object)this;
                    int j = handledScreenAccessor.getScreenX() + 182;
                    int k = handledScreenAccessor.getScreenY() + 8;
                    short short1 = 226;
                    if (zelesta$inside(var1, var3, j, k, 118, short1)) {
                        inventoryPresetManager.scrollMissing(var7 < 0.0 ? 1 : -1, missingItemCount, 8);
                        cir.setReturnValue(true);
                    }
                }
            }
        }
    }

    @Unique
    private static boolean zelesta$inside(double var0, double var2, int var4, int var5, int var6, int var7) {
        return var0 >= (double)var4 && var0 < (double)(var4 + var6) && var2 >= (double)var5 && var2 < (double)(var5 + var7);
    }
}
