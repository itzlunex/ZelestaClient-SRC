package zelesta.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.model.Model;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import net.minecraft.client.render.command.ModelCommandRenderer.CrumblingOverlayCommand;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import zelesta.topka.features.module.impl.render.cars.CarRenderer;

@Environment(EnvType.CLIENT)
@Mixin({CapeFeatureRenderer.class})
public abstract class CapeFeatureRendererMixin2 {
    @Shadow
    @Final
    private BipedEntityModel<PlayerEntityRenderState> model;

    @WrapOperation(
        method = {"render"},
        at = {@At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"
        )}
    )
    private void zelesta$cars_cape(
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        Model<?> model,
        Object object,
        MatrixStack matrices,
        RenderLayer renderLayer,
        int var6,
        int var7,
        int var8,
        @Nullable CrumblingOverlayCommand crumblingOverlayCommand,
        Operation<Void> operation
    ) {
        if (!(object instanceof PlayerEntityRenderState playerEntityRenderState) || !CarRenderer.inClosedCabin(playerEntityRenderState)) {
            operation.call(new Object[]{orderedRenderCommandQueue, model, object, matrices, renderLayer, var6, var7, var8, crumblingOverlayCommand});
        }
    }
}
