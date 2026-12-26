package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BlockRenderLayerGroup;
import net.minecraft.client.render.SectionRenderState;
import net.minecraft.client.gl.GpuSampler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.other.utils.render.WindParamsBinder;

@Environment(EnvType.CLIENT)
@Mixin({SectionRenderState.class})
public class SectionRenderStateMixin {
    @Inject(
        method = {"renderSection"},
        at = {@At("HEAD")},
        require = 0
    )
    private void zelesta$windFrame(BlockRenderLayerGroup blockRenderLayerGroup, GpuSampler gpuSampler, CallbackInfo ci) {
        if (blockRenderLayerGroup == BlockRenderLayerGroup.OPAQUE) {
            WindParamsBinder.beginFrame();
        }
    }

    @WrapOperation(
        method = {"renderSection"},
        at = {@At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V"
        )},
        require = 0
    )
    private void zelesta$windPipeline(RenderPass renderPass, RenderPipeline renderPipeline, Operation<Void> operation) {
        RenderPipeline renderPipeline2 = WindParamsBinder.substitute(renderPipeline);
        operation.call(new Object[]{renderPass, renderPipeline2});
        if (renderPipeline2 != renderPipeline) {
            WindParamsBinder.bind(renderPass);
        }
    }
}
