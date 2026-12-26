package zelesta.mixins;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Arm;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.feature.PlayerHeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zelesta.topka.features.cosmetic.CosmeticFeatureRenderer;
import zelesta.topka.features.cosmetic.melee.MeleeRenderer;

@Environment(EnvType.CLIENT)
@Mixin({PlayerHeldItemFeatureRenderer.class})
public abstract class PlayerHeldItemFeatureRendererMixin {
    @Inject(
        method = {"renderItem"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void zelesta$renderMeleeSkin(
        PlayerEntityRenderState playerEntityRenderState, ItemRenderState itemRenderState, ItemStack stackInHand, Arm arm, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int var7, CallbackInfo ci
    ) {
        AbstractClientPlayerEntity player = CosmeticFeatureRenderer.cosmeticOwner(playerEntityRenderState);
        if (MeleeRenderer.rendersThirdPerson(stackInHand)
            && player != null
            && ((FeatureRenderer)(Object)this).getContextModel() instanceof PlayerEntityModel playerEntityModel
            && MeleeRenderer.renderThirdPerson(player, playerEntityModel, playerEntityRenderState, arm, matrices, orderedRenderCommandQueue, var7)) {
            ci.cancel();
        }
    }
}
