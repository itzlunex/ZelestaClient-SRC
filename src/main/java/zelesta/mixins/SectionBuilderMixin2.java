package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.world.BlockRenderView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.chunk.SectionBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.other.utils.render.Unnamed_Dee;

@Environment(EnvType.CLIENT)
@Mixin({SectionBuilder.class})
public class SectionBuilderMixin2 {
    @WrapOperation(
        method = {"build"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/block/BlockRenderManager;renderBlock(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;ZLjava/util/List;)V"
        )},
        require = 0
    )
    private void zelesta$tagWindVertices(
        BlockRenderManager blockRenderManager,
        BlockState blockState,
        BlockPos blockPos,
        BlockRenderView blockView,
        MatrixStack matrices,
        VertexConsumer consumer,
        boolean var7,
        List<BlockModelPart> list,
        Operation<Void> operation
    ) {
        operation.call(new Object[]{blockRenderManager, blockState, blockPos, blockView, matrices, Unnamed_Dee.wrap(consumer, blockState, blockPos, blockView), var7, list});
    }
}
