package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.ShulkerPreview;

@Environment(EnvType.CLIENT)
@Mixin({HandledScreen.class})
public abstract class HandledScreenMixin3<T extends ScreenHandler> extends Screen {
    @Shadow
    @Nullable
    protected Slot focusedSlot;

    protected HandledScreenMixin3(Text var1) {
        super(var1);
    }

    @Inject(
        method = {"renderMain"},
        at = {@At("TAIL")}
    )
    private void zelesta$renderShulkerPreview(DrawContext var1, int var2, int var3, float var4, CallbackInfo var5) {
        ShulkerPreview shulkerpreview = ShulkerPreview.get();
        if (shulkerpreview != null && this.client != null) {
            shulkerpreview.renderHover(var1, this.focusedSlot, var2, var3);
        }
    }
}
