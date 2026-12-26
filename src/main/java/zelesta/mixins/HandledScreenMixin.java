package zelesta.mixins;

import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.engine.Client;
import zelesta.topka.features.module.impl.render.Animations;
import zelesta.topka.other.inventorypreset.InventoryPreset;
import zelesta.topka.other.inventorypreset.InventoryPresetManager;

@Environment(EnvType.CLIENT)
@Mixin({HandledScreen.class})
public abstract class HandledScreenMixin {
    @Shadow
    @Final
    protected ScreenHandler handler;
    @Shadow
    protected Slot focusedSlot;
    @Unique
    private final java.util.Map<Slot, Float> zelesta$slotScale = new HashMap<>();

    @Shadow
    public abstract ScreenHandler getScreenHandler();

    @Inject(
        method = {"drawSlot"},
        at = {@At("HEAD")},
        require = 0
    )
    private void zelesta$itemScaleHead(DrawContext var1, Slot var2, int var3, int var4, CallbackInfo var5) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.items.getValue()) {
            boolean flag = var2 == this.focusedSlot && var2.hasStack();
            float f = this.zelesta$slotScale.getOrDefault(var2, 1.0F);
            float f1 = flag ? 1.25F : 1.0F;
            f = MathHelper.lerp(MathHelper.clamp(animations.itemSpeed(), 0.0F, 1.0F), f, f1);
            this.zelesta$slotScale.put(var2, f);
            var1.getMatrices().pushMatrix();
            var1.getMatrices().translate((float)(var2.x + 8), (float)(var2.y + 8));
            var1.getMatrices().scale(f, f);
            var1.getMatrices().translate((float)(-(var2.x + 8)), (float)(-(var2.y + 8)));
        }
    }

    @Inject(
        method = {"drawSlot"},
        at = {@At("TAIL")},
        require = 0
    )
    private void zelesta$itemScaleTail(DrawContext var1, Slot var2, int var3, int var4, CallbackInfo var5) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.items.getValue()) {
            var1.getMatrices().popMatrix();
        }
    }

    @Inject(
        method = {"drawSlot"},
        at = {@At("TAIL")}
    )
    private void onDrawPresetSlot(DrawContext var1, Slot var2, int var3, int var4, CallbackInfo var5) {
        if ((Object)this instanceof InventoryScreen && Client.get() != null && Client.get().inventoryPresetManager() != null) {
            InventoryPresetManager inventorypresetmanager = Client.get().inventoryPresetManager();
            InventoryPreset inventorypreset = inventorypresetmanager.activePreset().orElse(null);
            if (inventorypreset != null) {
                int j = InventoryPresetManager.screenToLogicalSlot(var2.id);
                if (j >= 0) {
                    InventoryPreset.Entry inventorypreset$entry = inventorypreset.slot(j);
                    if (!inventorypreset$entry.isEmpty()) {
                        InventoryPresetManager.SlotState inventorypresetmanager$slotstate = inventorypresetmanager.stateFor(j);

                        int i = switch (inventorypresetmanager$slotstate) {
                            case CORRECT -> -12400277;
                            case WRONG_SLOT -> -1787569;
                            case MISSING -> -2073503;
                            default -> 0;
                        };
                        ItemStack itemstack = inventorypreset$entry.toStack();
                        if (inventorypresetmanager$slotstate != InventoryPresetManager.SlotState.CORRECT && !itemstack.isEmpty()) {
                            var1.drawItem(itemstack, var2.x, var2.y);
                            var1.fill(var2.x, var2.y, var2.x + 16, var2.y + 16, 1695156746);
                            var1.drawStackOverlay(MinecraftClient.getInstance().textRenderer, itemstack, var2.x, var2.y);
                        }

                        if (i != 0) {
                            var1.fill(var2.x, var2.y, var2.x + 16, var2.y + 1, i);
                            var1.fill(var2.x, var2.y + 15, var2.x + 16, var2.y + 16, i);
                            var1.fill(var2.x, var2.y, var2.x + 1, var2.y + 16, i);
                            var1.fill(var2.x + 15, var2.y, var2.x + 16, var2.y + 16, i);
                        }
                    }
                }
            }
        }
    }

    @Unique
    private boolean isAuctionScreen(String var1) {
        return var1.contains("Аукцион")
            || var1.contains("Auction")
            || var1.contains("Маркет")
            || var1.contains("ꈁꀀꈂꌲꈂꀁ")
            || var1.contains("Аукционы")
            || var1.contains("Поиск:")
            || var1.contains("Аукцион")
            || var1.contains("Аукционы ")
            || var1.equals("☃️ Аукцион")
            || var1.startsWith("☃️ П:")
            || var1.startsWith("☃️ Поиск:")
            || var1.startsWith("0A2z")
            || var1.contains("Поиск: ");
    }
}
