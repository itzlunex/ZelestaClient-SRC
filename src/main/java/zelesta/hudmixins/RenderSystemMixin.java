package zelesta.hudmixins;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.tracy.TracyFrameCapturer;
import net.minecraft.client.util.Window;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.utils.render.FrameEndHook;

@Environment(EnvType.CLIENT)
@Mixin({RenderSystem.class})
public abstract class RenderSystemMixin {
    @Inject(
        method = {"flipFrame"},
        at = {@At("HEAD")}
    )
    private static void minee$bindWindow(Window window, @Nullable TracyFrameCapturer tracyFrameCapturer, CallbackInfo ci) {
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Inject(
        method = {"flipFrame"},
        at = {@At("TAIL")}
    )
    private static void minee$endFrame(Window window, @Nullable TracyFrameCapturer tracyFrameCapturer, CallbackInfo ci) {
        FrameEndHook.end();
    }
}
