package zelesta.mixins;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.mojang.blaze3d.systems.RenderPass;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GlCommandEncoder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.other.utils.render.Batch2D;

@Environment(EnvType.CLIENT)
@Mixin({GlCommandEncoder.class})
public abstract class GlCommandEncoderMixin {
    @Inject(
        method = {"createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/OptionalInt;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/OptionalDouble;)Lcom/mojang/blaze3d/systems/RenderPass;"},
        at = {@At("HEAD")},
        require = 1
    )
    private void zelesta$drawQueuedLayersBeforePass(CallbackInfoReturnable<RenderPass> var1) {
        Batch2D.flushRuns();
    }

    @WrapWithCondition(
        method = {"closePass"},
        at = {@At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/opengl/GlStateManager;_glBindFramebuffer(II)V"
        )},
        require = 1
    )
    private boolean zelesta$keepTargetBound(int var1, int var2) {
        return false;
    }

    @Inject(
        method = {"copyTextureToTexture", "copyTextureToBuffer(Lcom/mojang/blaze3d/textures/GpuTexture;Lcom/mojang/blaze3d/buffers/GpuBuffer;JLjava/lang/Runnable;IIIII)V", "clearColorTexture", "clearColorAndDepthTextures(Lcom/mojang/blaze3d/textures/GpuTexture;ILcom/mojang/blaze3d/textures/GpuTexture;D)V", "clearColorAndDepthTextures(Lcom/mojang/blaze3d/textures/GpuTexture;ILcom/mojang/blaze3d/textures/GpuTexture;DIIII)V", "presentTexture"},
        at = {@At("HEAD")},
        require = 6
    )
    private void zelesta$drawQueuedLayers(CallbackInfo var1) {
        Batch2D.flushRuns();
    }
}
