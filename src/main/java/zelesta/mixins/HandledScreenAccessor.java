package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(EnvType.CLIENT)
@Mixin({HandledScreen.class})
public interface HandledScreenAccessor {
    @Accessor("x")
    int getScreenX();

    @Accessor("y")
    int getScreenY();

    @Accessor("backgroundWidth")
    int getBackgroundWidth();

    @Accessor("backgroundHeight")
    int getBackgroundHeight();

    @Accessor("focusedSlot")
    Slot getFocusedSlot();

    @Accessor("handler")
    ScreenHandler getHandler();

    @Invoker("onMouseClick")
    void invokeOnMouseClick(Slot slot, int var2, int var3, SlotActionType slotActionType);
}
