package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.feature.CapeFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.cosmetic.CosmeticFeatureRenderer;

@Environment(EnvType.CLIENT)
@Mixin({CapeFeatureRenderer.class})
public abstract class CapeFeatureRendererMixin {
    @Inject(
        method = {"render"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$renderCosmeticCape(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var3, PlayerEntityRenderState playerEntityRenderState, float var5, float var6, CallbackInfo ci) {
        PlayerEntityModel contextModel = (PlayerEntityModel)((FeatureRenderer)(Object)this).getContextModel();
        if (CosmeticFeatureRenderer.renderCape(matrices, orderedRenderCommandQueue, var3, playerEntityRenderState, contextModel)) {
            ci.cancel();
        }
    }
}
