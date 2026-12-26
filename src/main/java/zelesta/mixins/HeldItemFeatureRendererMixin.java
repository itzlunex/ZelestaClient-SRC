package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.ArmedEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.features.module.impl.render.ItemChams;
import zelesta.topka.other.utils.render.ShaderEspModelRenderer;

@Environment(EnvType.CLIENT)
@Mixin({HeldItemFeatureRenderer.class})
public class HeldItemFeatureRendererMixin {
    @WrapOperation(
        method = {"renderItem"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/item/ItemRenderState;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;III)V"
        )}
    )
    private void zelesta$patternHeldItem(
        ItemRenderState itemRenderState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var4, int var5, int var6, Operation<Void> operation, @Local(argsOnly = true) ArmedEntityRenderState armedEntityRenderState
    ) {
        operation.call(new Object[]{itemRenderState, matrices, orderedRenderCommandQueue, var4, var5, var6});
        if (ItemChams.get().isThirdPersonTarget(armedEntityRenderState)) {
            operation.call(new Object[]{itemRenderState, matrices, ShaderEspModelRenderer.patternQueue(orderedRenderCommandQueue), var4, var5, 0});
        }
    }
}
