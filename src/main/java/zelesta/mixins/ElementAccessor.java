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
    default void zelesta$dialogMouseScrolled(double var1, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
        if (InputOverlay.isActive()) {
            var9.setReturnValue(true);
        }
    }

    @Inject(
        method = {"keyPressed"},
        at = {@At("HEAD")},
        cancellable = true
    )
    default void zelesta$dialogKeyPressed(KeyInput var1, CallbackInfoReturnable<Boolean> var2) {
        if (InputOverlay.isActive()) {
            if (var1.key() == 256) {
                InputOverlay.onEsc();
            }

            var2.setReturnValue(true);
        }
    }

    @Inject(
        method = {"mouseReleased"},
        at = {@At("HEAD")},
        cancellable = true
    )
    default void zelesta$dropAllMouseReleased(Click var1, CallbackInfoReturnable<Boolean> var2) {
        if ((Object)this instanceof InventoryScreen && var1.button() == 0) {
            MinecraftClient minecraftclient = MinecraftClient.getInstance();
            if (minecraftclient.player != null && minecraftclient.interactionManager != null) {
                HandledScreenAccessor HandledScreenAccessor = (HandledScreenAccessor)(Object)this;
                int i = HandledScreenAccessor.getScreenX() + 3;
                int j = HandledScreenAccessor.getScreenY() - 15;
                if (!(var1.x() < (double)i)
                    && !(var1.x() > (double)(i + 52))
                    && !(var1.y() < (double)j)
                    && !(var1.y() > (double)(j + 12))) {
                    int k = minecraftclient.player.currentScreenHandler.syncId;
                    int l = minecraftclient.player.currentScreenHandler.slots.size();

                    for (int i1 = 0; i1 < l; i1++) {
                        if (((Slot)minecraftclient.player.currentScreenHandler.slots.get(i1)).hasStack()) {
                            minecraftclient.interactionManager.clickSlot(k, i1, 1, SlotActionType.THROW, minecraftclient.player);
                        }
                    }

                    var2.setReturnValue(true);
                }
            }
        }
    }

    @Inject(
        method = {"mouseClicked"},
        at = {@At("HEAD")},
        cancellable = true
    )
    default void zelesta$clickPresetUi(Click var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
        if ((Object)this instanceof InventoryScreen && MinecraftClient.getInstance() != null && var1.button() == 0 && Client.get() != null) {
            InventoryPresetManager inventorypresetmanager = Client.get().inventoryPresetManager();
            if (inventorypresetmanager != null && !inventorypresetmanager.activePreset().isEmpty()) {
                HandledScreenAccessor HandledScreenAccessor = (HandledScreenAccessor)(Object)this;
                int i = HandledScreenAccessor.getScreenX();
                int j = HandledScreenAccessor.getScreenY();
                double d0 = var1.x();
                double d1 = var1.y();
                java.util.Map map = inventorypresetmanager.missingItems();
                ArrayList arraylist = new ArrayList(map.values());
                int k = Math.min(8, Math.max(1, arraylist.size()));
                int l = inventorypresetmanager.missingScroll(arraylist.size(), k);
                int i1 = i + 182;
                int j1 = j + 8;
                byte b0 = 118;
                byte b1 = 21;
                int k1 = j1 + 25;

                for (int l1 = l; l1 < Math.min(arraylist.size(), l + k); l1++) {
                    InventoryPresetManager.MissingItem inventorypresetmanager$missingitem = (InventoryPresetManager.MissingItem)arraylist.get(l1);
                    if (zelesta$inside(d0, d1, i1 + 4, k1, b0 - 8, b1 - 2)) {
                        inventorypresetmanager.searchAuction(inventorypresetmanager$missingitem);
                        var3.setReturnValue(true);
                        return;
                    }

                    k1 += b1;
                }

                if (map.isEmpty()) {
                    k1 += b1;
                }

                int i2 = 31 + k * b1 + 27;
                int j2 = j1 + i2 - 23;
                if (zelesta$inside(d0, d1, i1 + 5, j2, b0 - 10, 18)) {
                    if (inventorypresetmanager.isArranging()) {
                        inventorypresetmanager.cancelArrange(true);
                    } else {
                        inventorypresetmanager.startArrange();
                    }

                    var3.setReturnValue(true);
                }
            }
        }
    }

    @Inject(
        method = {"mouseScrolled"},
        at = {@At("HEAD")},
        cancellable = true
    )
    default void zelesta$scrollPresetMissing(double var1, double var3, double var5, double var7, CallbackInfoReturnable<Boolean> var9) {
        if ((Object)this instanceof InventoryScreen && Client.get() != null) {
            InventoryPresetManager inventorypresetmanager = Client.get().inventoryPresetManager();
            if (inventorypresetmanager != null && !inventorypresetmanager.activePreset().isEmpty()) {
                int i = inventorypresetmanager.missingItems().size();
                if (i > 8) {
                    HandledScreenAccessor HandledScreenAccessor = (HandledScreenAccessor)(Object)this;
                    int j = HandledScreenAccessor.getScreenX() + 182;
                    int k = HandledScreenAccessor.getScreenY() + 8;
                    short short1 = 226;
                    if (zelesta$inside(var1, var3, j, k, 118, short1)) {
                        inventorypresetmanager.scrollMissing(var7 < 0.0 ? 1 : -1, i, 8);
                        var9.setReturnValue(true);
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
