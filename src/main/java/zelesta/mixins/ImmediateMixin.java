package zelesta.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DestFactor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.other.utils.render.ShaderEspModelRenderer;

@Environment(EnvType.CLIENT)
@Mixin({Immediate.class})
public class ImmediateMixin {
    @ModifyExpressionValue(
        method = {"draw(Lnet/minecraft/client/render/RenderLayer;Lnet/minecraft/client/render/BufferBuilder;)V"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/RenderLayer;isTranslucent()Z"
        )},
        require = 1
    )
    private boolean zelesta$sortOnlyWhenOrderMatters(boolean var1, RenderLayer var2, BufferBuilder var3) {
        if (!var1) {
            return false;
        } else {
            RenderPipeline renderpipeline = var2.getRenderPipeline();
            BlendFunction blendfunction = (BlendFunction)renderpipeline.getBlendFunction().orElse(null);
            return blendfunction == null
                || renderpipeline.isWriteDepth()
                || blendfunction.destColor() != DestFactor.ONE
                || blendfunction.destAlpha() != DestFactor.ONE;
        }
    }

    @Inject(
        method = {"getBuffer"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$handPattern(RenderLayer var1, CallbackInfoReturnable<VertexConsumer> var2) {
        VertexConsumer vertexconsumer = ShaderEspModelRenderer.substitute((VertexConsumerProvider)(Object)this, var1);
        if (vertexconsumer != null) {
            var2.setReturnValue(vertexconsumer);
        }
    }
}
