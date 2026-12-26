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
    private void zelesta$itemScaleHead(DrawContext context, Slot slot, int var3, int var4, CallbackInfo ci) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.items.getValue()) {
            boolean flag = slot == this.focusedSlot && slot.hasStack();
            float orDefault = this.zelesta$slotScale.getOrDefault(slot, 1.0F);
            float f1 = flag ? 1.25F : 1.0F;
            orDefault = MathHelper.lerp(MathHelper.clamp(animations.itemSpeed(), 0.0F, 1.0F), orDefault, f1);
            this.zelesta$slotScale.put(slot, orDefault);
            context.getMatrices().pushMatrix();
            context.getMatrices().translate((float)(slot.x + 8), (float)(slot.y + 8));
            context.getMatrices().scale(orDefault, orDefault);
            context.getMatrices().translate((float)(-(slot.x + 8)), (float)(-(slot.y + 8)));
        }
    }

    @Inject(
        method = {"drawSlot"},
        at = {@At("TAIL")},
        require = 0
    )
    private void zelesta$itemScaleTail(DrawContext context, Slot slot, int var3, int var4, CallbackInfo ci) {
        Animations animations = Client.get() != null ? Client.get().moduleManager().get(Animations.class) : null;
        if (animations != null && animations.isEnabled() && animations.items.getValue()) {
            context.getMatrices().popMatrix();
        }
    }

    @Inject(
        method = {"drawSlot"},
        at = {@At("TAIL")}
    )
    private void onDrawPresetSlot(DrawContext context, Slot slot, int var3, int var4, CallbackInfo ci) {
        if ((Object)this instanceof InventoryScreen && Client.get() != null && Client.get().inventoryPresetManager() != null) {
            InventoryPresetManager inventoryPresetManager = Client.get().inventoryPresetManager();
            InventoryPreset activePreset = inventoryPresetManager.activePreset().orElse(null);
            if (activePreset != null) {
                int sourceSlot = InventoryPresetManager.screenToLogicalSlot(slot.id);
                if (sourceSlot >= 0) {
                    InventoryPreset.Entry entry = activePreset.slot(sourceSlot);
                    if (!entry.isEmpty()) {
                        InventoryPresetManager.SlotState slotState = inventoryPresetManager.stateFor(sourceSlot);

                        int i = switch (slotState) {
                            case CORRECT -> -12400277;
                            case WRONG_SLOT -> -1787569;
                            case MISSING -> -2073503;
                            default -> 0;
                        };
                        ItemStack stack = entry.toStack();
                        if (slotState != InventoryPresetManager.SlotState.CORRECT && !stack.isEmpty()) {
                            context.drawItem(stack, slot.x, slot.y);
                            context.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 1695156746);
                            context.drawStackOverlay(MinecraftClient.getInstance().textRenderer, stack, slot.x, slot.y);
                        }

                        if (i != 0) {
                            context.fill(slot.x, slot.y, slot.x + 16, slot.y + 1, i);
                            context.fill(slot.x, slot.y + 15, slot.x + 16, slot.y + 16, i);
                            context.fill(slot.x, slot.y, slot.x + 1, slot.y + 16, i);
                            context.fill(slot.x + 15, slot.y, slot.x + 16, slot.y + 16, i);
                        }
                    }
                }
            }
        }
    }

    @Unique
    private boolean isAuctionScreen(String text) {
        return text.contains("Аукцион")
            || text.contains("Auction")
            || text.contains("Маркет")
            || text.contains("ꈁꀀꈂꌲꈂꀁ")
            || text.contains("Аукционы")
            || text.contains("Поиск:")
            || text.contains("Аукцион")
            || text.contains("Аукционы ")
            || text.equals("☃️ Аукцион")
            || text.startsWith("☃️ П:")
            || text.startsWith("☃️ Поиск:")
            || text.startsWith("0A2z")
            || text.contains("Поиск: ");
    }
}
