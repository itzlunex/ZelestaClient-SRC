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
    private void zelesta$windFrame(BlockRenderLayerGroup var1, GpuSampler var2, CallbackInfo var3) {
        if (var1 == BlockRenderLayerGroup.OPAQUE) {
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
    private void zelesta$windPipeline(RenderPass var1, RenderPipeline var2, Operation<Void> var3) {
        RenderPipeline renderpipeline = WindParamsBinder.substitute(var2);
        var3.call(new Object[]{var1, renderpipeline});
        if (renderpipeline != var2) {
            WindParamsBinder.bind(var1);
        }
    }
}
