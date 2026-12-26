package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.impl.client.indigo.renderer.render.AbstractTerrainRenderContext;
import net.fabricmc.fabric.impl.client.indigo.renderer.render.BlockRenderInfo;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.VertexConsumer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.other.utils.render.Unnamed_Dee;

@Environment(EnvType.CLIENT)
@Mixin(
    value = {AbstractTerrainRenderContext.class},
    remap = false
)
public abstract class AbstractTerrainRenderContextMixin {
    @Shadow
    @Final
    protected BlockRenderInfo blockInfo;

    @WrapOperation(
        method = {"bufferQuad"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/fabricmc/fabric/impl/client/indigo/renderer/render/AbstractTerrainRenderContext;getVertexConsumer(Lnet/minecraft/client/render/BlockRenderLayer;)Lnet/minecraft/client/render/VertexConsumer;",
            remap = true
        )},
        require = 0
    )
    private VertexConsumer zelesta$tagWindVertices(AbstractTerrainRenderContext var1, BlockRenderLayer var2, Operation<VertexConsumer> var3) {
        VertexConsumer vertexconsumer = (VertexConsumer)var3.call(new Object[]{var1, var2});
        BlockRenderInfo blockrenderinfo = this.blockInfo;
        return blockrenderinfo != null && blockrenderinfo.blockState != null && blockrenderinfo.blockPos != null && blockrenderinfo.blockView != null
            ? Unnamed_Dee.wrap(vertexconsumer, blockrenderinfo.blockState, blockrenderinfo.blockPos, blockrenderinfo.blockView, var2)
            : vertexconsumer;
    }
}
