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
    private static void renderFireOverlayHook(MatrixStack matrices, VertexConsumerProvider consumers, Sprite sprite, CallbackInfo ci) {
        if (Removals.hides("Fire overlay")) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"renderUnderwaterOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private static void zelesta$waterOverlay(MinecraftClient client, MatrixStack matrices, VertexConsumerProvider consumers, CallbackInfo ci) {
        if (Removals.hides("Water overlay")) {
            ci.cancel();
        }
    }

    @Inject(
        method = {"renderInWallOverlay"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private static void renderInWallOverlayHook(Sprite sprite, MatrixStack matrices, VertexConsumerProvider consumers, CallbackInfo ci) {
        if (Removals.hides("In-wall overlay")) {
            ci.cancel();
        }
    }
}
