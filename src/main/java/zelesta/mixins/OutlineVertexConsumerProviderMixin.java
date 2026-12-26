package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.VertexConsumers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zelesta.topka.other.utils.render.ShaderEspArmorRenderer;

@Environment(EnvType.CLIENT)
@Mixin({OutlineVertexConsumerProvider.class})
public class OutlineVertexConsumerProviderMixin {
    @Shadow
    private int OUTLINE_COLOR;

    @Inject(
        method = {"getBuffer"},
        at = {@At("RETURN")},
        cancellable = true,
        require = 1
    )
    private void zelesta$addModelPattern(RenderLayer renderLayer, CallbackInfoReturnable<VertexConsumer> cir) {
        if (!renderLayer.isOutline()) {
            VertexConsumer consumer = ShaderEspArmorRenderer.consumerFor(renderLayer, this.OUTLINE_COLOR);
            if (consumer != null) {
                cir.setReturnValue(VertexConsumers.union((VertexConsumer)cir.getReturnValue(), consumer));
            }
        }
    }

    @Inject(
        method = {"draw"},
        at = {@At("TAIL")},
        require = 1
    )
    private void zelesta$flushModelPattern(CallbackInfo ci) {
        ShaderEspArmorRenderer.flush();
    }
}
