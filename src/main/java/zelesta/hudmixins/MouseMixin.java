package zelesta.hudmixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.hud.hud.ClickCounter;

@Environment(EnvType.CLIENT)
@Mixin({Mouse.class})
public abstract class MouseMixin {
    @Inject(
        method = {"onMouseButton"},
        at = {@At("HEAD")}
    )
    private void minee$countClick(long var1, MouseInput mouseInput, int var4, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (var4 == 1 && var1 == client.getWindow().getHandle() && client.currentScreen == null) {
            ClickCounter.mousePressed(mouseInput.button());
        }
    }
}
