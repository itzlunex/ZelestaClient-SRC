package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.player.MouseTweaks;

@Environment(EnvType.CLIENT)
@Mixin({HandledScreen.class})
public class HandledScreenMixin4 {
    @Inject(
        method = {"onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V"},
        at = {@At("HEAD")}
    )
    private void zelesta$onSlotClick(Slot slot, int var2, int var3, SlotActionType slotActionType, CallbackInfo ci) {
        MouseTweaks.onSlotClick(var2, var3, slotActionType);
    }
}
