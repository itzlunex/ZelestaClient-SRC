package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({HandledScreen.class})
public class HandledScreenMixin2 {
    @Unique
    private static final int BTN_W = 52;
    @Unique
    private static final int BTN_H = 12;
    @Unique
    private static final int BTN_OFFSET_X = 3;
    @Unique
    private static final int BTN_OFFSET_Y = -15;

    @Inject(
        method = {"renderMain"},
        at = {@At("TAIL")}
    )
    private void zelesta$renderDropAllButton(DrawContext context, int var2, int var3, float var4, CallbackInfo ci) {
        if ((Object)this instanceof InventoryScreen) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) {
                HandledScreenAccessor handledScreenAccessor = (HandledScreenAccessor)(Object)this;
                int i = handledScreenAccessor.getScreenX() + 3;
                int j = handledScreenAccessor.getScreenY() + -15;
                boolean flag = var2 >= i && var2 <= i + 52 && var3 >= j && var3 <= j + 12;
                int k = flag ? -3394765 : -7855582;
                context.fill(i, j, i + 52, j + 12, k);
                String s = "Drop all";
                int width = client.textRenderer.getWidth(s);
                int i1 = i + (52 - width) / 2;
                int j1 = j + 1 + 1;
                context.drawText(client.textRenderer, s, i1, j1, -1, false);
            }
        }
    }
}
