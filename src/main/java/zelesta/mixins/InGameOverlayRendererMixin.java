package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.module.impl.render.Removals;

@Environment(EnvType.CLIENT)
@Mixin({InGameOverlayRenderer.class})
public class InGameOverlayRendererMixin {
    @Inject(
        method = {"renderFireOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private static void renderFireOverlayHook(MatrixStack var0, VertexConsumerProvider var1, Sprite var2, CallbackInfo var3) {
        if (Removals.hides("Fire overlay")) {
            var3.cancel();
        }
    }

    @Inject(
        method = {"renderUnderwaterOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private static void zelesta$waterOverlay(MinecraftClient var0, MatrixStack var1, VertexConsumerProvider var2, CallbackInfo var3) {
        if (Removals.hides("Water overlay")) {
            var3.cancel();
        }
    }

    @Inject(
        method = {"renderInWallOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private static void renderInWallOverlayHook(Sprite var0, MatrixStack var1, VertexConsumerProvider var2, CallbackInfo var3) {
        if (Removals.hides("In-wall overlay")) {
            var3.cancel();
        }
    }
}
